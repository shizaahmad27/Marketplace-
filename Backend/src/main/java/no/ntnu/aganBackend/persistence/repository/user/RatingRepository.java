package no.ntnu.aganBackend.persistence.repository.user;

import no.ntnu.aganBackend.model.entity.item.Item;
import no.ntnu.aganBackend.model.entity.user.Rating;
import no.ntnu.aganBackend.model.entity.user.User;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import java.sql.*;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Repository
public class RatingRepository {

  @Autowired
  private JdbcTemplate jdbcTemplate;


  public Rating save(Rating rating) {
    if (rating.getId() == null) {
      // Insert new rating
      KeyHolder keyHolder = new GeneratedKeyHolder();
      jdbcTemplate.update(connection -> {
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
      }, keyHolder);

      Number key = keyHolder.getKey();
      if (key != null) {
        rating.setId(key.longValue());
      }
    } else {
      // Update existing rating
      jdbcTemplate.update(
              "UPDATE ratings SET score = ?, comment = ?, rating_date = ? WHERE id = ?",
              rating.getScore(), rating.getComment(), rating.getRatingDate(), rating.getId()
      );
    }
    return rating;
  }

  public List<Rating> findBySellerId(Long sellerId) {
    return jdbcTemplate.query(
            "SELECT r.*, u.username as buyer_username FROM ratings r " +
                    "JOIN users u ON r.buyer_id = u.id " +
                    "WHERE r.seller_id = ? ORDER BY r.rating_date DESC",
            (rs, rowNum) -> mapRatingRow(rs),
            sellerId
    );
  }

  public Double getAverageRatingForSeller(Long sellerId) {
    return jdbcTemplate.queryForObject(
            "SELECT AVG(score) FROM ratings WHERE seller_id = ?",
            Double.class,
            sellerId
    );
  }

  public Long getCountOfRatingsForSeller(Long sellerId) {
    return jdbcTemplate.queryForObject(
            "SELECT COUNT(*) FROM ratings WHERE seller_id = ?",
            Long.class,
            sellerId
    );
  }

  public Optional<Rating> findByBuyerIdAndSellerIdAndItemId(Long buyerId, Long sellerId, Long itemId) {
    try {
      Rating rating = jdbcTemplate.queryForObject(
              "SELECT * FROM ratings WHERE buyer_id = ? AND seller_id = ? AND item_id = ?",
              (rs, rowNum) -> mapRatingRow(rs),
              buyerId, sellerId, itemId
      );
      return Optional.ofNullable(rating);
    } catch (EmptyResultDataAccessException e) {
      return Optional.empty();
    }
  }

  private Rating mapRatingRow(ResultSet rs) throws SQLException {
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
    if (rs.getMetaData().getColumnCount() > 7) {
      try {
        buyer.setUsername(rs.getString("buyer_username"));
      } catch (SQLException e) {
        // Column might not exist in some queries
      }
    }
    rating.setBuyer(buyer);

    User seller = new User();
    seller.setId(rs.getLong("seller_id"));
    rating.setSeller(seller);

    Item item = new Item();
    item.setId(rs.getLong("item_id"));
    rating.setItem(item);

    return rating;
  }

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

    for (Map<String, Object> row : results) {
      Integer score = ((Number) row.get("score")).intValue();
      Integer count = ((Number) row.get("count")).intValue();
      distribution.put(score, count);
    }

    return distribution;
  }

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

    return true;
  }
}
