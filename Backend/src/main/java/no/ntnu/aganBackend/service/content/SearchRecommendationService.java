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
import no.ntnu.aganBackend.persistence.exceptions.RepositoryException;
import no.ntnu.aganBackend.persistence.repository.item.ItemRepository;
import no.ntnu.aganBackend.persistence.repository.user.UserSearchHistoryRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * <h3>Search Recommendation Service</h3>
 *
 * <p>This service tracks user search queries, processes them to identify patterns and interests,
 * and generates tailored item recommendations based on search history. It also provides
 * item-to-item recommendations by analyzing item properties and finding similar listings.</p>
 *
 * Responsibility: Manages user search history, generates personalized recommendations,
 * provides item suggestions, and handles caching of recommendation results for performance.
 *
 * @see no.ntnu.aganBackend.model.entity.user.UserSearchHistory
 * @see no.ntnu.aganBackend.model.entity.item.Item
 * @see no.ntnu.aganBackend.persistence.repository.user.UserSearchHistoryRepository
 * @see no.ntnu.aganBackend.persistence.repository.item.ItemRepository
 */
@Service
public class SearchRecommendationService {

  /**
   * Logger for tracking service operations, recommendations generation, and errors.
   */
  private static final Logger logger = LoggerFactory.getLogger(SearchRecommendationService.class);

  /**
   * Maximum number of search history entries to consider when generating recommendations.
   * Limits the processing to recent and relevant searches.
   */
  private static final int MAX_SEARCH_HISTORY = 10;

  /**
   * Repository for accessing and managing user search history data.
   */
  @Autowired
  private UserSearchHistoryRepository searchHistoryRepository;

  /**
   * Repository for accessing and querying item data for recommendations.
   */
  @Autowired
  private ItemRepository itemRepository;

  /**
   * Cache of generated recommendations by user ID.
   * Improves performance by avoiding regenerating recommendations on every request.
   */
  private final Map<Integer, List<Map<String, Object>>> recommendationsCache =
      new ConcurrentHashMap<>();
  /**
   * Saves a user's search query.
   *
   * @param userId the ID of the user
   * @param searchQuery the search query string
   * @return true if operation succeeded, false otherwise
   */
  public boolean saveSearchQuery(Integer userId, String searchQuery) {
      if (userId == null || searchQuery == null || searchQuery.trim().isEmpty()) {
          logger.error("Cannot save search query: userId or searchQuery is null or empty");
          return false;
      }

      try {
          UserSearchHistory searchHistory = new UserSearchHistory();
          searchHistory.setUserId(userId);
          searchHistory.setSearchQuery(searchQuery);
          searchHistory.setSearchTimestamp(LocalDateTime.now());

          Long savedId = searchHistoryRepository.saveSearchHistory(searchHistory);

          if (savedId != null) {
              logger.info("Successfully saved search query '{}' for user {}", searchQuery, userId);
              recommendationsCache.remove(userId);
              return true;
          }
          return false;
      } catch (RepositoryException e) {
          logger.error("Repository error saving search for user {}: {}", userId, e.getMessage());
          return false;
      } catch (Exception e) {
          logger.error("Unexpected error processing search for user {}: {}", userId, e.getMessage(), e);
          return false;
      }
  }


  /**
   * Gets a user's search history.
   *
   * @param userId the ID of the user
   * @return list of search history entries, empty list if error occurs
   */
  public List<UserSearchHistory> getUserSearchHistory(Integer userId) {
    if (userId == null) {
      logger.error("Cannot get search history: userId is null");
      return new ArrayList<>();
    }

    try {
      List<UserSearchHistory> history = searchHistoryRepository.findByUserIdOrderBySearchTimestampDesc(userId);
      logger.info("Retrieved {} search history entries for user {}", history.size(), userId);
      return history;
    } catch (RepositoryException e) {
      logger.error("Repository error retrieving search history for user {}: {}", userId, e.getMessage());
      return new ArrayList<>();
    } catch (Exception e) {
      logger.error("Unexpected error retrieving search history for user {}: {}", userId, e.getMessage(), e);
      return new ArrayList<>();
    }
  }

/**
 * Gets a user's recommended items, generating them on-demand.
 *
 * @param userId the ID of the user
 * @return list of maps containing recommendation details, empty list if error occurs
 */
public List<Map<String, Object>> getUserRecommendations(Integer userId) {
    if (userId == null) {
        logger.error("Cannot get recommendations: userId is null");
        return new ArrayList<>();
    }

    try {
        if (recommendationsCache.containsKey(userId)) {
            logger.debug("Returning cached recommendations for user {}", userId);
            return recommendationsCache.get(userId);
        }

        List<Map<String, Object>> recommendations = generateRecommendations(userId);
        recommendationsCache.put(userId, recommendations);
        return recommendations;
    } catch (Exception e) {
        logger.error("Error retrieving recommendations for user {}: {}", userId, e.getMessage(), e);
        return new ArrayList<>();
    }
}
/**
 * Generates item suggestions based on a specific item's properties.
 *
 * @param itemId the ID of the item
 * @return list of suggested items as maps, empty list if error occurs
 */
public List<Map<String, Object>> generateSuggestionsByItem(Long itemId) {
    if (itemId == null) {
        logger.error("Cannot generate suggestions: itemId is null");
        return new ArrayList<>();
    }

    try {
        Item item = itemRepository.getItemById(itemId);
        if (item == null) {
            logger.warn("Cannot generate suggestions: no item found with id {}", itemId);
            return new ArrayList<>();
        }

        List<Map<String, Object>> suggestions = gatherSuggestionsFromItem(item);
        suggestions = removeDuplicateSuggestions(suggestions);
        enrichSuggestions(suggestions);
        suggestions = postProcessSuggestions(suggestions, itemId);

        return suggestions;
    } catch (Exception e) {
        logger.error("Error generating suggestions for item {}: {}", itemId, e.getMessage(), e);
        return new ArrayList<>();
    }
}

/**
 * Gathers suggestions based on various properties of an item.
 *
 * @param item the item to generate suggestions from
 * @return list of suggested items
 */
private List<Map<String, Object>> gatherSuggestionsFromItem(Item item) {
    List<Map<String, Object>> suggestions = new ArrayList<>();

    if (item.getName() != null) {
        suggestions.addAll(recommendBasedOnString(item.getName()));
    }
    if (item.getBriefDescription() != null) {
        suggestions.addAll(recommendBasedOnString(item.getBriefDescription()));
    }
    if (item.getFullDescription() != null) {
        suggestions.addAll(recommendBasedOnString(item.getFullDescription()));
    }
    if (item.getCategory() != null && item.getCategory().getName() != null) {
        suggestions.addAll(recommendBasedOnString(item.getCategory().getName()));
    }

    return suggestions;
}

/**
 * Removes duplicate suggestions based on item ID.
 *
 * @param suggestions the list of suggestions
 * @return filtered list with duplicates removed
 */
private List<Map<String, Object>> removeDuplicateSuggestions(List<Map<String, Object>> suggestions) {
    Set<Long> uniqueItemIds = new HashSet<>();
    return suggestions.stream()
        .filter(itemMap -> {
            Object idObj = itemMap.get("id");
            if (idObj instanceof Number) {
                return uniqueItemIds.add(((Number) idObj).longValue());
            }
            return false;
        })
        .collect(Collectors.toList());
}

/**
 * Enriches suggestion items with full item data and timestamp.
 *
 * @param suggestions the list of suggestions to enrich
 */
private void enrichSuggestions(List<Map<String, Object>> suggestions) {
    for (Map<String, Object> suggestion : suggestions) {
        try {
            Long suggestionId = ((Number) suggestion.get("id")).longValue();
            Item suggestionItem = itemRepository.getItemById(suggestionId);
            if (suggestionItem != null) {
                suggestion.put("item", suggestionItem);
                suggestion.put("recommendation_date", LocalDateTime.now());
            }
        } catch (Exception e) {
            logger.warn("Error enriching suggestion: {}", e.getMessage());
        }
    }
}

/**
 * Post-processes suggestions by removing the original item and limiting results.
 *
 * @param suggestions the list of suggestions to process
 * @param originalItemId the ID of the original item to exclude
 * @return filtered and limited list of suggestions
 */
private List<Map<String, Object>> postProcessSuggestions(
    List<Map<String, Object>> suggestions, Long originalItemId) {

    suggestions.removeIf(suggestion -> {
        Number id = (Number) suggestion.get("id");
        return id != null && id.longValue() == originalItemId;
    });

    if (suggestions.size() > 5) {
        suggestions = suggestions.subList(0, 5);
    }

    return suggestions;
}
/**
 * Finds items matching a string in name, description or category.
 *
 * @param string the string to match against
 * @return list of matching items
 */
private List<Map<String, Object>> recommendBasedOnString(String string) {
    if (string == null || string.trim().isEmpty()) {
        return new ArrayList<>();
    }

    try {
        List<Map<String, Object>> items = new ArrayList<>();
        items.addAll(itemRepository.findItemsByDescriptionMatch(string));
        items.addAll(itemRepository.findItemsByNameMatch(string));
        items.addAll(itemRepository.findItemsByCategoryMatch(string));
        return items;
    } catch (Exception e) {
        logger.warn("Error finding recommendations based on string '{}': {}",
                string, e.getMessage());
        return new ArrayList<>();
    }
}

 /**
  * Generates item recommendations based on user's search history.
  *
  * @param userId the ID of the user
  * @return list of recommended items as maps
  */
 private List<Map<String, Object>> generateRecommendations(Integer userId) {
     if (userId == null) {
         logger.error("Cannot generate recommendations: userId is null");
         return new ArrayList<>();
     }

     try {
         List<UserSearchHistory> searchHistory = retrieveUserSearchHistory(userId);
         if (searchHistory.isEmpty()) {
             return new ArrayList<>();
         }

         Set<Long> recommendedItemIds = new HashSet<>();
         List<Map<String, Object>> recommendations = new ArrayList<>();

         for (UserSearchHistory history : searchHistory) {
             String searchQuery = history.getSearchQuery();
             if (searchQuery == null || searchQuery.trim().isEmpty()) {
                 continue;
             }

             List<Map<String, Object>> matchingItems = findMatchingItems(searchQuery);

             for (Map<String, Object> item : matchingItems) {
                 processMatchingItem(item, searchQuery, recommendedItemIds, recommendations);
             }
         }

         logger.info("Generated {} recommendations for user {}", recommendations.size(), userId);
         return recommendations;
     } catch (Exception e) {
         logger.error("Unexpected error generating recommendations for user {}: {}", userId, e.getMessage(), e);
         return new ArrayList<>();
     }
 }

 /**
  * Retrieves a user's search history for recommendation generation.
  *
  * @param userId the ID of the user
  * @return list of search history entries, empty list if error occurs
  */
 private List<UserSearchHistory> retrieveUserSearchHistory(Integer userId) {
     try {
         List<UserSearchHistory> searchHistory = searchHistoryRepository
             .findByUserIdOrderBySearchTimestampDesc(userId)
             .stream()
             .limit(MAX_SEARCH_HISTORY)
             .toList();

         if (searchHistory.isEmpty()) {
             logger.info("No search history found for user {}, cannot generate recommendations", userId);
         }

         return searchHistory;
     } catch (RepositoryException e) {
         logger.error("Repository error retrieving search history for recommendations: {}", e.getMessage());
         return new ArrayList<>();
     }
 }

 /**
  * Finds items matching a specific search query.
  *
  * @param searchQuery the search query to match against
  * @return list of matching items
  */
 private List<Map<String, Object>> findMatchingItems(String searchQuery) {
     try {
         List<Map<String, Object>> matchingItems = new ArrayList<>();
         matchingItems.addAll(itemRepository.findItemsByDescriptionMatch(searchQuery));
         matchingItems.addAll(itemRepository.findItemsByNameMatch(searchQuery));
         matchingItems.addAll(itemRepository.findItemsByCategoryMatch(searchQuery));

         logger.debug("Found {} matching items for search query '{}'", matchingItems.size(), searchQuery);
         return matchingItems;
     } catch (Exception e) {
         logger.warn("Error finding matches for search query '{}': {}", searchQuery, e.getMessage());
         return new ArrayList<>();
     }
 }

 /**
  * Processes a matching item and adds it to recommendations if it's unique.
  *
  * @param item the item map to process
  * @param searchQuery the search query that led to this item
  * @param recommendedItemIds set of already recommended item IDs
  * @param recommendations list to add recommendations to
  */
 private void processMatchingItem(
     Map<String, Object> item,
     String searchQuery,
     Set<Long> recommendedItemIds,
     List<Map<String, Object>> recommendations) {

     try {
         Object idObj = item.get("id");
         if (idObj == null) return;

         Long itemId = ((Number) idObj).longValue();

         if (recommendedItemIds.add(itemId)) {
             Map<String, Object> recommendation = new HashMap<>(item);
             recommendation.put("based_on_search", searchQuery);
             recommendation.put("recommendation_date", LocalDateTime.now());
             recommendations.add(recommendation);
         }
     } catch (ClassCastException e) {
         logger.warn("Error processing item: invalid ID format");
     } catch (Exception e) {
         logger.warn("Error processing item: {}", e.getMessage());
     }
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