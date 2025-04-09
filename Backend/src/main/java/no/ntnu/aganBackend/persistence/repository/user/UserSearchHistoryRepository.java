package no.ntnu.aganBackend.persistence.repository.user;

import java.sql.PreparedStatement;
import java.sql.Statement;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import no.ntnu.aganBackend.model.entity.user.UserSearchHistory;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;
import no.ntnu.aganBackend.persistence.exceptions.RepositoryException;
import no.ntnu.aganBackend.persistence.repository.util.RepositoryLogger;
/**
 * <h3>User Search History Repository</h3>
 * Repository class for managing user search history in the database.
 * <p>
 * This class provides methods to save and retrieve user search history
 * entries through JDBC operations.
 * </p>
 *
 * @see JdbcTemplate
 */


@Repository
public class UserSearchHistoryRepository {

    /**
     * Logger for logging messages
     */
    @Autowired
    private JdbcTemplate template;

    /**
     * Saves a user search query to the database.
     *
     * @param userSearchHistory the search history entity to be saved
     * @return the generated ID of the saved search history
     * @throws IllegalArgumentException if userSearchHistory is null
     * @throws RepositoryException if a database error occurs
     */
    public Long saveSearchHistory(UserSearchHistory userSearchHistory) throws RepositoryException {
        if (userSearchHistory == null) {
            RepositoryLogger.logInvalidParameter("Search history cannot be null");
            throw new IllegalArgumentException("Search history cannot be null");
        }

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
            return key.longValue();
        } catch (Exception e) {
            RepositoryLogger.logOperationError("save search history",
                    userSearchHistory.getUserId().longValue(), e.getMessage());
            throw new RepositoryException("Error saving search history: " + e.getMessage());
        }
    }


   /**
 * Finds all search history for a specific user ordered by timestamp descending.
 *
 * @param userId the ID of the user
 * @return list of search history entries in descending order by timestamp
 * @throws IllegalArgumentException if userId is null
 * @throws RepositoryException if a database error occurs
 */
    public List<UserSearchHistory> findByUserIdOrderBySearchTimestampDesc(Integer userId) throws RepositoryException {
        if (userId == null) {
            RepositoryLogger.logInvalidParameter("User ID cannot be null");
            throw new IllegalArgumentException("User ID cannot be null");
        }

        String sql = "SELECT * FROM user_search_history WHERE user_id = ? ORDER BY search_timestamp DESC";

        try {
            List<Map<String, Object>> results = template.queryForList(sql, userId);
          return convertToUserSearchHistoryList(results);
        } catch (Exception e) {
            RepositoryLogger.logOperationError("find search history", userId.longValue(), e.getMessage());
            throw new RepositoryException("Error retrieving search history: " + e.getMessage());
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

        if (results == null) {
            return searchHistoryList;
        }

        for (Map<String, Object> row : results) {
            try {
                UserSearchHistory searchHistory = new UserSearchHistory();

                Object idObj = row.get("id");
                if (idObj != null) {
                    searchHistory.setId(((Number) idObj).intValue());
                }

                Object userIdObj = row.get("user_id");
                if (userIdObj != null) {
                    searchHistory.setUserId(((Number) userIdObj).intValue());
                }

                searchHistory.setSearchQuery((String) row.get("search_query"));

                Object timestampObj = row.get("search_timestamp");
                if (timestampObj != null) {
                    searchHistory.setSearchTimestamp(((Timestamp) timestampObj).toLocalDateTime());
                }

                searchHistoryList.add(searchHistory);
            } catch (Exception e) {
                RepositoryLogger.logOperationError("convert search history",
                        null, "Error mapping database row: " + e.getMessage());

            }
        }

        return searchHistoryList;
    }
}