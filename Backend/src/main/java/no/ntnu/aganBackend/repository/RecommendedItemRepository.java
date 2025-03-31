package no.ntnu.aganBackend.repository;

import java.sql.PreparedStatement;
import java.sql.Statement;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

@Repository
public class RecommendedItemRepository {
    private static final Logger logger = LoggerFactory.getLogger(RecommendedItemRepository.class);

    @Autowired
    private JdbcTemplate template;

    /**
     * Saves a recommended item to the database.
     *
     * @param userId the ID of the user
     * @param itemId the ID of the item being recommended
     * @return the generated ID of the recommendation, or null if operation failed
     */
    public Long saveRecommendation(Integer userId, Integer itemId) {
        String sql = "INSERT INTO recommended_items (user_id, item_id, recommendation_date) VALUES (?, ?, ?)";
        KeyHolder keyHolder = new GeneratedKeyHolder();

        try {
            template.update(connection -> {
                PreparedStatement ps = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
                ps.setInt(1, userId);
                ps.setInt(2, itemId);
                ps.setTimestamp(3, Timestamp.valueOf(LocalDateTime.now()));
                return ps;
            }, keyHolder);

            Number key = keyHolder.getKey();
            logger.info("Recommendation for user {} and item {} saved with ID {}!", userId, itemId, key.longValue());
            return key.longValue();
        } catch (Exception e) {
            logger.error("Error saving recommendation for user: {} and item: {}", userId, itemId, e);
            return null;
        }
    }

    /**
     * Finds all recommended items for a specific user.
     *
     * @param userId the ID of the user
     * @return list of recommended item IDs
     */
    public List<Integer> findItemIdsByUserId(Integer userId) {
        String sql = "SELECT item_id FROM recommended_items WHERE user_id = ?";
        try {
            List<Map<String, Object>> results = template.queryForList(sql, userId);
            List<Integer> itemIds = new ArrayList<>();

            for (Map<String, Object> row : results) {
                itemIds.add(((Number) row.get("item_id")).intValue());
            }

            return itemIds;
        } catch (Exception e) {
            logger.error("Could not find recommendations for user with id: {}", userId, e);
            return new ArrayList<>();
        }
    }

    /**
     * Gets detailed information about recommended items for a user.
     *
     * @param userId the ID of the user
     * @return list of maps containing recommendation details
     */
    public List<Map<String, Object>> findDetailedRecommendationsForUser(Integer userId) {
        String sql = "SELECT r.id, r.user_id, r.item_id, r.recommendation_date, i.name, i.brief_description " +
                    "FROM recommended_items r " +
                    "JOIN items i ON r.item_id = i.id " +
                    "WHERE r.user_id = ?";
        try {
            return template.queryForList(sql, userId);
        } catch (Exception e) {
            logger.error("Could not find detailed recommendations for user with id: {}", userId, e);
            return new ArrayList<>();
        }
    }

    /**
     * Checks if a recommendation already exists for a user and item.
     *
     * @param userId the ID of the user
     * @param itemId the ID of the item
     * @return true if the recommendation exists, false otherwise
     */
    public boolean existsByUserIdAndItemId(Integer userId, Integer itemId) {
        String sql = "SELECT COUNT(*) FROM recommended_items WHERE user_id = ? AND item_id = ?";
        try {
            Integer count = template.queryForObject(sql, Integer.class, userId, itemId);
            return count != null && count > 0;
        } catch (Exception e) {
            logger.error("Error checking if recommendation exists for user: {} and item: {}", userId, itemId, e);
            return false;
        }
    }
}