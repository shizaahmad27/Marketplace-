package no.ntnu.aganBackend.persistence.repository.user;

import no.ntnu.aganBackend.model.entity.item.Item;
import no.ntnu.aganBackend.model.entity.user.Rating;
import no.ntnu.aganBackend.model.entity.user.User;
import no.ntnu.aganBackend.persistence.exceptions.RepositoryException;
import no.ntnu.aganBackend.persistence.repository.util.RepositoryLogger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import java.sql.*;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
/**
 * <h3>Rating Repository</h3>
 * Repository for handling rating operations in the database.
 * <p>
 * This class manages database operations related to user ratings including
 * saving, retrieving, and analyzing rating data. It provides methods to fetch ratings by seller,
 * buyer, or specific transaction, as well as calculating statistics like average ratings
 * and rating distributions.
 */
@Repository
public class RatingRepository {

    /**
     * JDBC template for database operations.
     * Used to execute SQL queries and update statements for rating management.
     */

  @Autowired
  private JdbcTemplate jdbcTemplate;


  /**
   * Maps database rows to Rating objects.
   * This allows for reuse across different query methods and follows
   * Spring JDBC best practices.
   */
  private final RowMapper<Rating> ratingRowMapper = (rs, rowNum) -> {
    Rating rating = new Rating();
    rating.setId(rs.getLong("id"));
    rating.setScore(rs.getInt("score"));
    rating.setComment(rs.getString("comment"));

    Timestamp ratingDate = rs.getTimestamp("rating_date");
    if (ratingDate != null) {
      rating.setRatingDate(Timestamp.valueOf(ratingDate.toLocalDateTime()));
    }

    User buyer = new User();
    buyer.setId(rs.getLong("buyer_id"));

    // If you joined with the users table, you can get more buyer info
    try {
      if (hasColumn(rs)) {
        buyer.setUsername(rs.getString("buyer_username"));
      }
    } catch (SQLException e) {
      // Ignore if column doesn't exist
    }
    rating.setBuyer(buyer);

    User seller = new User();
    seller.setId(rs.getLong("seller_id"));
    rating.setSeller(seller);

    Item item = new Item();
    item.setId(rs.getLong("item_id"));
    rating.setItem(item);

    return rating;
  };

  /**
   * Helper method to check if a ResultSet has a specific column
   */
  private boolean hasColumn(ResultSet rs) throws SQLException {
    ResultSetMetaData metaData = rs.getMetaData();
    int columns = metaData.getColumnCount();
    for (int i = 1; i <= columns; i++) {
      if ("buyer_username".equals(metaData.getColumnName(i))) {
        return true;
      }
    }
    return false;
  }

  /**
 * Saves or updates a rating in the database.
 *
 * @param rating the rating entity to save or update
 * @return the saved rating with updated ID (for new ratings)
 * @throws IllegalArgumentException if rating or required fields are null
 * @throws RepositoryException if a database error occurs
 */
public Rating save(Rating rating) throws RepositoryException {
    validateParameter(rating);
    try {
        if (rating.getId() == null) {
            return createNewRating(rating);
        } else {
            return updateExistingRating(rating);
        }
    } catch (Exception e) {
        handleSaveException(rating, e);
        throw new RepositoryException("Error saving rating: " + e.getMessage());
    }
}

/**
 * Creates a new rating in the database.
 *
 * @param rating the rating entity to create
 * @return the rating with the generated ID
 */
private Rating createNewRating(Rating rating) {
    KeyHolder keyHolder = new GeneratedKeyHolder();
    jdbcTemplate.update(connection -> createPreparedStatementForInsert(connection, rating), keyHolder);

    Number key = keyHolder.getKey();
    if (key != null) {
        rating.setId(key.longValue());
        RepositoryLogger.logEntityCreation("Rating", rating.getId(), "for item " + rating.getItem().getId());
    }
    return rating;
}

/**
 * Creates a PreparedStatement for inserting a new rating.
 *
 * @param connection the database connection
 * @param rating the rating to insert
 * @return the prepared statement
 * @throws SQLException if a database error occurs
 */
private PreparedStatement createPreparedStatementForInsert(Connection connection, Rating rating)
        throws SQLException {
    PreparedStatement ps = connection.prepareStatement(
            "INSERT INTO ratings (score, comment, rating_date, buyer_id, seller_id, item_id) " +
                    "VALUES (?, ?, ?, ?, ?, ?)",
            Statement.RETURN_GENERATED_KEYS
    );
    ps.setInt(1, rating.getScore());
    ps.setString(2, rating.getComment());
    ps.setTimestamp(3, rating.getRatingDate());
    ps.setLong(4, rating.getBuyer().getId());
    ps.setLong(5, rating.getSeller().getId());
    ps.setLong(6, rating.getItem().getId());
    return ps;
}

/**
 * Updates an existing rating in the database.
 *
 * @param rating the rating to update
 * @return the updated rating
 */
private Rating updateExistingRating(Rating rating) {
    int rowsAffected = jdbcTemplate.update(
            "UPDATE ratings SET score = ?, comment = ?, rating_date = ? WHERE id = ?",
            rating.getScore(), rating.getComment(), rating.getRatingDate(), rating.getId()
    );

    if (rowsAffected > 0) {
        RepositoryLogger.logOperation("update rating",
            "Rating with ID " + rating.getId() + " updated successfully");
    } else {
        RepositoryLogger.logEntityNotFound("Rating", rating.getId());
    }
    return rating;
}

/**
 * Handles exceptions during save operations.
 *
 * @param rating the rating being saved
 * @param e the exception that occurred
 */
private void handleSaveException(Rating rating, Exception e) {
    String operation = rating.getId() == null ? "create" : "update";
    RepositoryLogger.logOperationError(operation + " rating", rating.getId(), e.getMessage());
}
  private static void validateParameter(Rating rating) {
    if (rating == null) {
        RepositoryLogger.logInvalidParameter("Rating cannot be null");
        throw new IllegalArgumentException("Rating cannot be null");
    }

    if (rating.getBuyer() == null || rating.getBuyer().getId() == null ||
        rating.getSeller() == null || rating.getSeller().getId() == null ||
        rating.getItem() == null || rating.getItem().getId() == null) {
        RepositoryLogger.logInvalidParameter("Rating must have valid buyer, seller and item");
        throw new IllegalArgumentException("Rating must have valid buyer, seller and item");
    }
  }

 /**
   * Finds all ratings for a specific seller.
   *
   * @param sellerId the ID of the seller
   * @return a list of ratings for the seller
   * @throws IllegalArgumentException if sellerId is null
   * @throws RepositoryException if a database error occurs
   */
  public List<Rating> findBySellerId(Long sellerId) throws RepositoryException {
      if (sellerId == null) {
          RepositoryLogger.logInvalidParameter("Seller ID cannot be null");
          throw new IllegalArgumentException("Seller ID cannot be null");
      }

     try {
       return jdbcTemplate.query(
               "SELECT r.*, u.username as buyer_username FROM ratings r " +
                       "JOIN users u ON r.buyer_id = u.id " +
                       "WHERE r.seller_id = ? ORDER BY r.rating_date DESC",
               ratingRowMapper,
               sellerId
       );
      } catch (Exception e) {
          RepositoryLogger.logOperationError("find ratings for seller", sellerId, e.getMessage());
          throw new RepositoryException("Error finding ratings for seller: " + e.getMessage());
      }
  }

  /**
   * Calculates the average rating for a specific seller.
   *
   * @param sellerId the ID of the seller
   * @return the average rating or null if no ratings exist
   * @throws IllegalArgumentException if sellerId is null
   * @throws RepositoryException if a database error occurs
   */
  public Double getAverageRatingForSeller(Long sellerId) throws RepositoryException {
      if (sellerId == null) {
          RepositoryLogger.logInvalidParameter("Seller ID cannot be null");
          throw new IllegalArgumentException("Seller ID cannot be null");
      }

      try {
        return jdbcTemplate.queryForObject(
                "SELECT AVG(score) FROM ratings WHERE seller_id = ?",
                Double.class,
                sellerId
        );
      } catch (Exception e) {
          RepositoryLogger.logOperationError("calculate average rating for seller", sellerId, e.getMessage());
          throw new RepositoryException("Error calculating average rating: " + e.getMessage());
      }
  }
/**
 * Gets the total number of ratings for a specific seller.
 *
 * @param sellerId the ID of the seller
 * @return the count of ratings
 * @throws IllegalArgumentException if sellerId is null
 * @throws RepositoryException if a database error occurs
 */
public Long getCountOfRatingsForSeller(Long sellerId) throws RepositoryException {
    if (sellerId == null) {
        RepositoryLogger.logInvalidParameter("Seller ID cannot be null");
        throw new IllegalArgumentException("Seller ID cannot be null");
    }

    try {
      return jdbcTemplate.queryForObject(
              "SELECT COUNT(*) FROM ratings WHERE seller_id = ?",
              Long.class,
              sellerId
      );
    } catch (Exception e) {
        RepositoryLogger.logOperationError("count ratings for seller", sellerId, e.getMessage());
        throw new RepositoryException("Error counting ratings: " + e.getMessage());
    }
}

/**
 * Finds a rating by buyer ID, seller ID, and item ID.
 *
 * @param buyerId the ID of the buyer
 * @param sellerId the ID of the seller
 * @param itemId the ID of the item
 * @return an Optional containing the rating if found, empty otherwise
 * @throws IllegalArgumentException if any parameter is null
 * @throws RepositoryException if a database error occurs
 */
public Optional<Rating> findByBuyerIdAndSellerIdAndItemId(Long buyerId, Long sellerId, Long itemId) throws RepositoryException {
    if (buyerId == null || sellerId == null || itemId == null) {
        RepositoryLogger.logInvalidParameter("Buyer ID, Seller ID, and Item ID must not be null");
        throw new IllegalArgumentException("Buyer ID, Seller ID, and Item ID must not be null");
    }

  try {
    Rating rating = jdbcTemplate.queryForObject(
            "SELECT * FROM ratings WHERE buyer_id = ? AND seller_id = ? AND item_id = ?",
            ratingRowMapper,
            buyerId, sellerId, itemId
    );
      return Optional.ofNullable(rating);
  } catch (EmptyResultDataAccessException e) {
        RepositoryLogger.logOperation("find rating",
            "No rating found for buyer " + buyerId + ", seller " + sellerId + ", item " + itemId);
        return Optional.empty();
    } catch (Exception e) {
        RepositoryLogger.logOperationError("find rating",
            null, "Error finding rating for buyer " + buyerId + ", seller " + sellerId + ", item " + itemId + ": " + e.getMessage());
        throw new RepositoryException("Error finding rating: " + e.getMessage());
    }
}

/**
   * Gets all ratings left by a specific buyer.
   *
   * @param buyerId the ID of the buyer
   * @return a list of ratings made by the buyer
   * @throws IllegalArgumentException if buyerId is null
   * @throws RepositoryException if a database error occurs
   */
  public List<Rating> getRatingsByBuyer(Long buyerId) throws RepositoryException {
      if (buyerId == null) {
          RepositoryLogger.logInvalidParameter("Buyer ID cannot be null");
          throw new IllegalArgumentException("Buyer ID cannot be null");
      }

      try {
        return jdbcTemplate.query(
                "SELECT * FROM ratings WHERE buyer_id = ? ORDER BY rating_date DESC",
                ratingRowMapper,
                buyerId
        );
      } catch (Exception e) {
          RepositoryLogger.logOperationError("find ratings by buyer", buyerId, e.getMessage());
          throw new RepositoryException("Error finding ratings by buyer: " + e.getMessage());
      }
  }

/**
   * Gets a rating by its ID.
   *
   * @param ratingId the ID of the rating
   * @return an Optional containing the rating if found, empty otherwise
   * @throws RepositoryException if a database error occurs
   */
  public Optional<Rating> getRatingById(Long ratingId) throws RepositoryException {
      if (ratingId == null) {
          RepositoryLogger.logInvalidParameter("Rating ID cannot be null");
          throw new IllegalArgumentException("Rating ID cannot be null");
      }

      try {
          Rating rating = jdbcTemplate.queryForObject(
                  "SELECT * FROM ratings WHERE id = ?",
                  ratingRowMapper,
                  ratingId
          );
          return Optional.ofNullable(rating);
      } catch (EmptyResultDataAccessException e) {
          RepositoryLogger.logEntityNotFound("Rating", ratingId);
          return Optional.empty();
      } catch (Exception e) {
          RepositoryLogger.logOperationError("find rating by id", ratingId, e.getMessage());
          throw new RepositoryException("Error finding rating by ID: " + e.getMessage());
      }
  }


    /**
     * Gets the distribution of ratings for a specific seller.
     *
     * @param sellerId the ID of the seller
     * @return a map where keys are rating scores (1-5) and values are counts
     * @throws IllegalArgumentException if sellerId is null
     * @throws RepositoryException if a database error occurs
     */
  public Map<Integer, Integer> getSellerRatingDistribution(Long sellerId) throws RepositoryException {
      if (sellerId == null) {
          RepositoryLogger.logInvalidParameter("Seller ID cannot be null");
          throw new IllegalArgumentException("Seller ID cannot be null");
      }

      try {
          Map<Integer, Integer> distribution = new HashMap<>();

          for (int i = 1; i <= 5; i++) {
              distribution.put(i, 0);
          }

          List<Map<String, Object>> results = jdbcTemplate.queryForList(
                  "SELECT score, COUNT(*) as count FROM ratings WHERE seller_id = ? GROUP BY score ORDER BY score",
                  sellerId
          );

          for (Map<String, Object> row : results) {
              Integer score = ((Number) row.get("score")).intValue();
              Integer count = ((Number) row.get("count")).intValue();
              distribution.put(score, count);
          }

          return distribution;
      } catch (Exception e) {
          RepositoryLogger.logOperationError("get rating distribution", sellerId, e.getMessage());
          throw new RepositoryException("Error getting rating distribution: " + e.getMessage());
      }
  }


/**
   * Checks if a user can rate a seller based on a completed transaction.
   *
   * @param buyerId the ID of the buyer
   * @param sellerId the ID of the seller
   * @param itemId the ID of the item
   * @return true if the user can rate the seller, false otherwise
   * @throws IllegalArgumentException if any parameter is null
   * @throws RepositoryException if a database error occurs
   */
  public boolean canUserRateSeller(Long buyerId, Long sellerId, Long itemId) throws RepositoryException {
      if (buyerId == null || sellerId == null || itemId == null) {
          RepositoryLogger.logInvalidParameter("Buyer ID, Seller ID, and Item ID must not be null");
          throw new IllegalArgumentException("Buyer ID, Seller ID, and Item ID must not be null");
      }

      try {
          Boolean hasCompletedTransaction = jdbcTemplate.queryForObject(
                  "SELECT COUNT(*) > 0 FROM items WHERE id = ? AND buyer_id = ? AND seller_id = ? AND status = 'SOLD'",
                  Boolean.class,
                  itemId, buyerId, sellerId
          );
          return hasCompletedTransaction != null && hasCompletedTransaction;
      } catch (Exception e) {
          RepositoryLogger.logOperationError("check rating eligibility",
              null, "Error checking if user " + buyerId + " can rate seller " + sellerId + ": " + e.getMessage());
          throw new RepositoryException("Error checking rating eligibility: " + e.getMessage());
      }
  }}
