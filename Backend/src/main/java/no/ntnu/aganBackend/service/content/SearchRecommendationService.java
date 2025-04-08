package no.ntnu.aganBackend.service.content;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;
import no.ntnu.aganBackend.model.entity.item.Item;
import no.ntnu.aganBackend.model.entity.user.UserSearchHistory;
import no.ntnu.aganBackend.persistence.repository.item.ItemRepository;
import no.ntnu.aganBackend.persistence.repository.user.UserSearchHistoryRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class SearchRecommendationService {
  private static final Logger logger = LoggerFactory.getLogger(SearchRecommendationService.class);
  private static final int MAX_SEARCH_HISTORY = 10; // Limit search history processing

  @Autowired
  private UserSearchHistoryRepository searchHistoryRepository;

  @Autowired
  private ItemRepository itemRepository;

  // Cache to store dynamically generated recommendations
  private final Map<Integer, List<Map<String, Object>>> recommendationsCache =
      new ConcurrentHashMap<>();

  /**
   * Saves a user's search query and invalidates cached recommendations.
   *
   * @param userId      the ID of the user
   * @param searchQuery the search query string
   * @return true if operation succeeded, false otherwise
   */
  public boolean saveSearchQuery(Integer userId, String searchQuery) {
    try {
      UserSearchHistory searchHistory = new UserSearchHistory();
      searchHistory.setUserId(userId);
      searchHistory.setSearchQuery(searchQuery);
      searchHistory.setSearchTimestamp(LocalDateTime.now());

      Long savedId = searchHistoryRepository.saveSearchHistory(searchHistory);

      // Invalidate cached recommendations when user makes a new search
      if (savedId != null) {
        recommendationsCache.remove(userId);
        return true;
      }
      return false;
    } catch (Exception e) {
      logger.error("Error processing search for user {}: {}", userId, e.getMessage(), e);
      return false;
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
   * Gets a user's recommended items, generating them on-demand.
   *
   * @param userId the ID of the user
   * @return list of maps containing recommendation details
   */
  public List<Map<String, Object>> getUserRecommendations(Integer userId) {
    // Check if recommendations are cached
    if (recommendationsCache.containsKey(userId)) {
      return recommendationsCache.get(userId);
    }

    // Generate new recommendations
    List<Map<String, Object>> recommendations = generateRecommendations(userId);

    // Cache the results
    recommendationsCache.put(userId, recommendations);

    return recommendations;
  }

  public List<Map<String, Object>> generateSuggestionsByItem(Long itemId) {
    try {
      Item item = itemRepository.getItemById(itemId);
      List<Map<String, Object>> suggestions = new ArrayList<>();
      suggestions.addAll(recommendBasedOnString(item.getName()));
      suggestions.addAll(recommendBasedOnString(item.getBriefDescription()));
      suggestions.addAll(recommendBasedOnString(item.getFullDescription()));
      suggestions.addAll(recommendBasedOnString(item.getCategory().getName()));

        // Remove duplicates
        Set<Long> uniqueItemIds = new HashSet<>();
        suggestions = suggestions.stream()
            .filter(itemMap -> uniqueItemIds.add(((Number) itemMap.get("id")).longValue()))
            .collect(Collectors.toList());

        // Add additional information to suggestions
        for (Map<String, Object> suggestion : suggestions) {
          Long suggestionId = ((Number) suggestion.get("id")).longValue();
          Item suggestionItem = itemRepository.getItemById(suggestionId);
          suggestion.put("item", suggestionItem);
          suggestion.put("recommendation_date", LocalDateTime.now());
        }

        // Remove the original item from suggestions
        suggestions.removeIf(suggestion -> ((Number) suggestion.get("id")).longValue() == itemId);

        // Limit the number of suggestions
        if (suggestions.size() > 5) {
          suggestions = suggestions.subList(0, 5);
        }
      return suggestions;
    } catch (Exception e) {
      logger.error("Error generating suggestions for item {}: {}", itemId, e.getMessage(), e);
      return new ArrayList<>();
    }
  }

  private List<Map<String, Object>> recommendBasedOnString(String string) {
    List<Map<String, Object>> items = new ArrayList<>();
    items.addAll(itemRepository.findItemsByDescriptionMatch(string));
    items.addAll(itemRepository.findItemsByNameMatch(string));
    items.addAll(itemRepository.findItemsByCategoryMatch(string));

    return items;
  }

  /**
   * Generates item recommendations based on user's search history.
   *
   * @param userId the ID of the user
   * @return list of recommended items as maps
   */
  private List<Map<String, Object>> generateRecommendations(Integer userId) {
    try {
      List<UserSearchHistory> searchHistory = searchHistoryRepository
          .findByUserIdOrderBySearchTimestampDesc(userId)
          .stream()
          .limit(MAX_SEARCH_HISTORY)
          .collect(Collectors.toList());

      Set<Long> recommendedItemIds = new HashSet<>();
      List<Map<String, Object>> recommendations = new ArrayList<>();

      for (UserSearchHistory history : searchHistory) {
        List<Map<String, Object>> matchingItems =
            itemRepository.findItemsByDescriptionMatch(history.getSearchQuery());

        List<Map<String, Object>> nameMatches =
            itemRepository.findItemsByNameMatch(history.getSearchQuery());
        matchingItems.addAll(nameMatches);

        List<Map<String, Object>> categoryMatches =
            itemRepository.findItemsByCategoryMatch(history.getSearchQuery());
        matchingItems.addAll(categoryMatches);

        for (Map<String, Object> item : matchingItems) {
          Long itemId = ((Number) item.get("id")).longValue();

          // Only add if not already in the recommendations
          if (recommendedItemIds.add(itemId)) {
            Map<String, Object> recommendation = new HashMap<>(item);
            recommendation.put("based_on_search", history.getSearchQuery());
            recommendation.put("recommendation_date", LocalDateTime.now());
            recommendations.add(recommendation);
          }
        }

      }

      return recommendations;
    } catch (Exception e) {
      logger.error("Error generating recommendations for user {}: {}", userId, e.getMessage(), e);
      return new ArrayList<>();
    }
  }

  /**
   * Clears cached recommendations for all users.
   */
  public void clearAllCache() {
    recommendationsCache.clear();
  }

  /**
   * Clears cached recommendations for a specific user.
   *
   * @param userId the ID of the user
   */
  public void clearUserCache(Integer userId) {
    recommendationsCache.remove(userId);
  }
}