package no.ntnu.aganBackend.service;

import no.ntnu.aganBackend.model.Item;
import no.ntnu.aganBackend.model.Rating;
import no.ntnu.aganBackend.model.User;
import no.ntnu.aganBackend.persistence.repository.RatingRepository;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.stereotype.Service;

import java.nio.file.AccessDeniedException;
import java.sql.Timestamp;
import java.sql.Types;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
public class RatingService {

  @Autowired
  private final RatingRepository ratingRepository;

  @Autowired
  private  JdbcTemplate jdbcTemplate;

  @Autowired
  public RatingService(RatingRepository ratingRepository) {
    this.ratingRepository = ratingRepository;
  }

  /**
   * Submits a new rating or updates an existing one
   * @param rating The rating to submit
   * @return The saved rating with ID
   */
  public Rating submitRating(Rating rating) throws AccessDeniedException {
    // Validate rating
    if (rating.getScore() < 1 || rating.getScore() > 5) {
      throw new IllegalArgumentException("Rating score must be between 1 and 5");
    }

    if (rating.getBuyer() == null || rating.getBuyer().getId() == null) {
      throw new IllegalArgumentException("Buyer information is required");
    }

    if (rating.getSeller() == null || rating.getSeller().getId() == null) {
      throw new IllegalArgumentException("Seller information is required");
    }

    if (rating.getItem() == null || rating.getItem().getId() == null) {
      throw new IllegalArgumentException("Item information is required");
    }

    // Check if user is authorized to rate this seller
    boolean canRate = canUserRateSeller(
            rating.getBuyer().getId(),
            rating.getSeller().getId(),
            rating.getItem().getId()
    );

    if (!canRate) {
      throw new AccessDeniedException("You can only rate sellers after completing a purchase from them");
    }

    // Check if a rating already exists for this transaction
    Optional<Rating> existingRating = ratingRepository.findByBuyerIdAndSellerIdAndItemId(
            rating.getBuyer().getId(),
            rating.getSeller().getId(),
            rating.getItem().getId()
    );

    if (existingRating.isPresent()) {
      // Update existing rating
      Rating existing = existingRating.get();
      existing.setScore(rating.getScore());
      existing.setComment(rating.getComment());
      rating.setRatingDate(new Timestamp(System.currentTimeMillis()));

      existing.setRatingDate(new Timestamp(System.currentTimeMillis()));
      return ratingRepository.save(existing);
    }
    rating.setRatingDate(new Timestamp(System.currentTimeMillis()));
    return ratingRepository.save(rating);
  }

  /**
   * Gets a summary of ratings for a seller
   * @param sellerId The seller ID
   * @return Map containing average rating and total number of ratings
   */
  public Map<String, Object> getSellerRatingSummary(Long sellerId) {
    Map<String, Object> summary = new HashMap<>();

    try {
      Double avgRating = ratingRepository.getAverageRatingForSeller(sellerId);
      Long totalRatings = ratingRepository.getCountOfRatingsForSeller(sellerId);

      // Handle null values from database (in case there are no ratings)
      summary.put("averageRating", avgRating != null ? avgRating : 0.0);
      summary.put("totalRatings", totalRatings != null ? totalRatings : 0);
    } catch (Exception e) {
      // If there's an error (e.g., no ratings yet), provide default values
      summary.put("averageRating", 0.0);
      summary.put("totalRatings", 0);
    }

    return summary;
  }

  /**
   * Gets all ratings for a seller
   * @param sellerId The seller ID
   * @return List of ratings
   */
  public List<Rating> getSellerRatings(Long sellerId) {
    return ratingRepository.findBySellerId(sellerId);
  }

  /**
   * Checks if a user can rate a seller based on completed transactions
   * @param buyerId The buyer ID
   * @param sellerId The seller ID
   * @param itemId The item ID
   * @return true if the user can rate, false otherwise
   */
  public boolean canUserRateSeller(Long buyerId, Long sellerId, Long itemId) {
    Boolean hasCompletedTransaction = jdbcTemplate.query(
            "SELECT COUNT(*) > 0 FROM items WHERE id = ? AND buyer_id = ? AND seller_id = ? AND status = 'SOLD'",
            new Object[]{itemId, buyerId, sellerId},
            new int[]{Types.BIGINT, Types.BIGINT, Types.BIGINT},
            rs -> {
              if (rs.next()) {
                return rs.getBoolean(1);
              }
              return false;
            }
    );

    // If no completed transaction found, user cannot rate
    if (hasCompletedTransaction == null || !hasCompletedTransaction) {
      return false;
    }


    Boolean hasAlreadyRated = jdbcTemplate.query(
        "SELECT COUNT(*) > 0 FROM ratings WHERE buyer_id = ? AND seller_id = ? AND item_id = ?",
        new Object[]{buyerId, sellerId, itemId},
        new int[]{Types.BIGINT, Types.BIGINT, Types.BIGINT},
        rs -> {
            if (rs.next()) {
                return rs.getBoolean(1);
            }
            return false;
        }
    );

    if (hasAlreadyRated != null && hasAlreadyRated) {
        return false;
    }

    return true;
  }

  /**
   * Gets a specific rating by ID
   * @param ratingId The rating ID
   * @return Optional containing the rating, or empty if not found
   */
  public Optional<Rating> getRatingById(Long ratingId) {
    try {
      Rating rating = jdbcTemplate.queryForObject(
              "SELECT * FROM ratings WHERE id = ?",
              new Object[]{ratingId},
              new int[]{Types.BIGINT},
              (rs, rowNum) -> {
                Rating r = new Rating();
                r.setId(rs.getLong("id"));
                r.setScore(rs.getInt("score"));
                r.setComment(rs.getString("comment"));

                Timestamp ratingDate = rs.getTimestamp("rating_date");
                if (ratingDate != null) {
                  r.setRatingDate(new Timestamp(System.currentTimeMillis()));  // Instead of LocalDateTime.now()
                }

                User buyer = new User();
                buyer.setId(rs.getLong("buyer_id"));
                r.setBuyer(buyer);

                User seller = new User();
                seller.setId(rs.getLong("seller_id"));
                r.setSeller(seller);

                Item item = new Item();
                item.setId(rs.getLong("item_id"));
                r.setItem(item);

                return r;
              }
      );
      return Optional.ofNullable(rating);
    } catch (EmptyResultDataAccessException e) {
      return Optional.empty();
    }
  }

  /**
   * Gets the detailed statistics of ratings for a seller
   * @param sellerId The seller ID
   * @return Map containing distribution of ratings (count of 1-star, 2-star, etc.)
   */
  public Map<Integer, Integer> getSellerRatingDistribution(Long sellerId) {
    Map<Integer, Integer> distribution = new HashMap<>();

    // Initialize with zero counts for all rating scores (1-5)
    for (int i = 1; i <= 5; i++) {
      distribution.put(i, 0);
    }

    // Query to get count of each rating score
    List<Map<String, Object>> results = jdbcTemplate.queryForList(
            "SELECT score, COUNT(*) as count FROM ratings WHERE seller_id = ? GROUP BY score ORDER BY score",
            sellerId
    );

    // Populate the distribution map with actual counts
    for (Map<String, Object> row : results) {
      Integer score = ((Number) row.get("score")).intValue();
      Integer count = ((Number) row.get("count")).intValue();
      distribution.put(score, count);
    }

    return distribution;
  }

  /**
   * Deletes a rating (administrative function)
   * @param ratingId The rating ID to delete
   * @return true if deleted, false if not found
   */
  public boolean deleteRating(Long ratingId) {
    int rowsAffected = jdbcTemplate.update("DELETE FROM ratings WHERE id = ?", ratingId);
    return rowsAffected > 0;
  }

  /**
   * Gets ratings left by a specific buyer
   * @param buyerId The buyer ID
   * @return List of ratings
   */
  public List<Rating> getRatingsByBuyer(Long buyerId) {
    return jdbcTemplate.query(
            "SELECT * FROM ratings WHERE buyer_id = ? ORDER BY rating_date DESC",
            new Object[]{buyerId},
            new int[]{Types.BIGINT},
            (rs, rowNum) -> {
              Rating r = new Rating();
              r.setId(rs.getLong("id"));
              r.setScore(rs.getInt("score"));
              r.setComment(rs.getString("comment"));

              Timestamp ratingDate = rs.getTimestamp("rating_date");
              if (ratingDate != null) {
                r.setRatingDate(new Timestamp(System.currentTimeMillis()));

              }

              User buyer = new User();
              buyer.setId(rs.getLong("buyer_id"));
              r.setBuyer(buyer);

              User seller = new User();
              seller.setId(rs.getLong("seller_id"));
              r.setSeller(seller);

              Item item = new Item();
              item.setId(rs.getLong("item_id"));
              r.setItem(item);

              return r;
            }
    );
  }
}