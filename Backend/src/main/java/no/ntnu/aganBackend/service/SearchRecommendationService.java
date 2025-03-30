package no.ntnu.aganBackend.service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

import no.ntnu.aganBackend.model.UserSearchHistory;
import no.ntnu.aganBackend.repository.ItemRepository;
import no.ntnu.aganBackend.repository.RecommendedItemRepository;
import no.ntnu.aganBackend.repository.UserSearchHistoryRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class SearchRecommendationService {
    private static final Logger logger = LoggerFactory.getLogger(SearchRecommendationService.class);

    @Autowired
    private UserSearchHistoryRepository searchHistoryRepository;

    @Autowired
    private RecommendedItemRepository recommendedItemRepository;

    @Autowired
    private ItemRepository itemRepository;

    /**
     * Saves a user's search query and generates recommendations based on it.
     *
     * @param userId the ID of the user
     * @param searchQuery the search query string
     * @return true if operation succeeded, false otherwise
     */
    public boolean saveSearchQueryAndGenerateRecommendations(Integer userId, String searchQuery) {
        try {
            // Create and save search history
            UserSearchHistory searchHistory = new UserSearchHistory();
            searchHistory.setUserId(userId);
            searchHistory.setSearchQuery(searchQuery);
            searchHistory.setSearchTimestamp(LocalDateTime.now());

            Long savedId = searchHistoryRepository.saveSearchHistory(searchHistory);

            if (savedId != null) {
                // Generate recommendations based on the search
                generateRecommendations(userId, searchQuery);
                return true;
            }
            return false;
        } catch (Exception e) {
            logger.error("Error processing search for user {}: {}", userId, e.getMessage(), e);
            return false;
        }
    }

    /**
     * Generates item recommendations based on a search query.
     *
     * @param userId the ID of the user
     * @param searchQuery the search query to match against items
     */
    private void generateRecommendations(Integer userId, String searchQuery) {
        try {
            // Find items matching the search query
            List<Map<String, Object>> matchingItems = itemRepository.findItemsByDescriptionMatch(searchQuery);

            // Add each matching item to recommendations if not already there
            for (Map<String, Object> item : matchingItems) {
                Integer itemId = ((Number) item.get("id")).intValue();

                if (!recommendedItemRepository.existsByUserIdAndItemId(userId, itemId)) {
                    recommendedItemRepository.saveRecommendation(userId, itemId);
                }
            }
        } catch (Exception e) {
            logger.error("Error generating recommendations for user {}: {}", userId, e.getMessage(), e);
        }
    }

    /**
     * Gets a user's search history.
     *
     * @param userId the ID of the user
     * @return list of search history entries
     */
    public List<UserSearchHistory> getUserSearchHistory(Integer userId) {
        return searchHistoryRepository.findByUserIdOrderBySearchTimestampDesc(userId);
    }

    /**
     * Gets a user's recommended items.
     *
     * @param userId the ID of the user
     * @return list of maps containing recommendation details
     */
    public List<Map<String, Object>> getUserRecommendations(Integer userId) {
        return recommendedItemRepository.findDetailedRecommendationsForUser(userId);
    }
}