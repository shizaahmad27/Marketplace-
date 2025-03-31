package no.ntnu.aganBackend.repository;

import java.sql.PreparedStatement;
import java.sql.Statement;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import no.ntnu.aganBackend.model.UserSearchHistory;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

@Repository
public class UserSearchHistoryRepository {
    private static final Logger logger = LoggerFactory.getLogger(UserSearchHistoryRepository.class);

    @Autowired
    private JdbcTemplate template;

    /**
     * Saves a user search query to the database.
     *
     * @param userSearchHistory the search history entity to be saved
     * @return the generated ID of the saved search history, or null if operation failed
     */
    public Long saveSearchHistory(UserSearchHistory userSearchHistory) {
        String sql = "INSERT INTO user_search_history (user_id, search_query, search_timestamp) VALUES (?, ?, ?)";
        KeyHolder keyHolder = new GeneratedKeyHolder();

        try {
            template.update(connection -> {
                PreparedStatement ps = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
                ps.setInt(1, userSearchHistory.getUserId());
                ps.setString(2, userSearchHistory.getSearchQuery());
                ps.setTimestamp(3, Timestamp.valueOf(userSearchHistory.getSearchTimestamp()));
                return ps;
            }, keyHolder);

            Number key = keyHolder.getKey();
            logger.info("Search history for user {} saved with ID {}!", userSearchHistory.getUserId(), key.longValue());
            return key.longValue();
        } catch (Exception e) {
            logger.error("Error saving search history for user: {}", userSearchHistory.getUserId(), e);
            return null;
        }
    }

    /**
     * Finds all search history for a specific user.
     *
     * @param userId the ID of the user
     * @return list of search history entries
     */
    public List<UserSearchHistory> findByUserId(Integer userId) {
        String sql = "SELECT * FROM user_search_history WHERE user_id = ?";
        try {
            List<Map<String, Object>> results = template.queryForList(sql, userId);
            return convertToUserSearchHistoryList(results);
        } catch (Exception e) {
            logger.error("Could not find search history for user with id: {}", userId, e);
            return new ArrayList<>();
        }
    }

    /**
     * Finds all search history for a specific user ordered by timestamp descending.
     *
     * @param userId the ID of the user
     * @return list of search history entries in descending order by timestamp
     */
    public List<UserSearchHistory> findByUserIdOrderBySearchTimestampDesc(Integer userId) {
        String sql = "SELECT * FROM user_search_history WHERE user_id = ? ORDER BY search_timestamp DESC";
        try {
            List<Map<String, Object>> results = template.queryForList(sql, userId);
            return convertToUserSearchHistoryList(results);
        } catch (Exception e) {
            logger.error("Could not find ordered search history for user with id: {}", userId, e);
            return new ArrayList<>();
        }
    }

    /**
     * Converts database results to UserSearchHistory objects.
     *
     * @param results the database query results
     * @return list of UserSearchHistory objects
     */
    private List<UserSearchHistory> convertToUserSearchHistoryList(List<Map<String, Object>> results) {
        List<UserSearchHistory> searchHistoryList = new ArrayList<>();

        for (Map<String, Object> row : results) {
            UserSearchHistory searchHistory = new UserSearchHistory();
            searchHistory.setId(((Number) row.get("id")).intValue());
            searchHistory.setUserId(((Number) row.get("user_id")).intValue());
            searchHistory.setSearchQuery((String) row.get("search_query"));
            searchHistory.setSearchTimestamp(((Timestamp) row.get("search_timestamp")).toLocalDateTime());
            searchHistoryList.add(searchHistory);
        }

        return searchHistoryList;
    }
}