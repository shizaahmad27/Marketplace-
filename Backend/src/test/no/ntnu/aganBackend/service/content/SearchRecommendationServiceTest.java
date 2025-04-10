package no.ntnu.aganBackend.service.content;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

import no.ntnu.aganBackend.model.entity.content.Category;
import no.ntnu.aganBackend.model.entity.item.Item;
import no.ntnu.aganBackend.model.entity.user.UserSearchHistory;
import no.ntnu.aganBackend.persistence.exceptions.NotFoundException;
import no.ntnu.aganBackend.persistence.exceptions.RepositoryException;
import no.ntnu.aganBackend.persistence.repository.item.ItemRepository;
import no.ntnu.aganBackend.persistence.repository.user.UserSearchHistoryRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
public class SearchRecommendationServiceTest {

  @InjectMocks
  private SearchRecommendationService service;

  @Mock
  private UserSearchHistoryRepository searchHistoryRepository;

  @Mock
  private ItemRepository itemRepository;

  @Spy
  private final Map<Integer, List<Map<String, Object>>> recommendationsCache = new ConcurrentHashMap<>();

  @Nested
  @DisplayName("saveSearchQuery(Integer, String) Tests")
  class SaveSearchQueryTests {

    @Nested
    @DisplayName("Positive Tests")
    class PositiveTests {
      @Test
      @DisplayName("Should save search query successfully")
      public void testSaveSearchQuery_Success() throws RepositoryException, NoSuchFieldException, IllegalAccessException {
        int userId = 1;
        String query = "laptop";
        UserSearchHistory history = new UserSearchHistory();
        history.setUserId(userId);
        history.setSearchQuery(query);
        history.setSearchTimestamp(LocalDateTime.now());

        when(searchHistoryRepository.saveSearchHistory(any(UserSearchHistory.class)))
                .thenReturn(100L);

        java.lang.reflect.Field cacheField = SearchRecommendationService.class.getDeclaredField("recommendationsCache");
        cacheField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Integer, List<Map<String, Object>>> cache = (Map<Integer, List<Map<String, Object>>>) cacheField.get(service);

        cache.put(userId, List.of(Map.of("dummy", "value")));

        boolean result = service.saveSearchQuery(userId, query);
        assertTrue(result);
        assertFalse(cache.containsKey(userId));
      }
    }

    @Nested
    @DisplayName("Negative Tests")
    class NegativeTests {
      @Test
      @DisplayName("Should reject null user ID")
      public void testSaveSearchQuery_NullUserId() {
        boolean result = service.saveSearchQuery(null, "query");
        assertFalse(result);
      }

      @Test
      @DisplayName("Should reject null search query")
      public void testSaveSearchQuery_NullSearchQuery() {
        boolean result = service.saveSearchQuery(1, null);
        assertFalse(result);
      }

      @Test
      @DisplayName("Should reject empty search query")
      public void testSaveSearchQuery_EmptySearchQuery() {
        boolean result = service.saveSearchQuery(1, "   ");
        assertFalse(result);
      }

      @Test
      @DisplayName("Should handle repository exceptions")
      public void testSaveSearchQuery_RepositoryException() throws RepositoryException {
        int userId = 1;
        String query = "tablet";
        when(searchHistoryRepository.saveSearchHistory(any(UserSearchHistory.class)))
                .thenThrow(new RepositoryException("Repo error"));

        boolean result = service.saveSearchQuery(userId, query);
        assertFalse(result);
      }

      @Test
      @DisplayName("Should handle unexpected exceptions")
      public void testSaveSearchQuery_UnexpectedException() throws RepositoryException {
        int userId = 1;
        String query = "phone";
        when(searchHistoryRepository.saveSearchHistory(any(UserSearchHistory.class)))
                .thenThrow(new RuntimeException("Unexpected error"));
        boolean result = service.saveSearchQuery(userId, query);
        assertFalse(result);
      }
    }
  }

  @Nested
  @DisplayName("getUserSearchHistory(Integer) Tests")
  class GetUserSearchHistoryTests {

    @Nested
    @DisplayName("Positive Tests")
    class PositiveTests {
      @Test
      @DisplayName("Should return search history successfully")
      public void testGetUserSearchHistory_Success() throws RepositoryException {
        int userId = 2;
        List<UserSearchHistory> historyList = new ArrayList<>();
        for (int i = 0; i < 3; i++) {
          UserSearchHistory h = new UserSearchHistory();
          h.setUserId(userId);
          h.setSearchQuery("query " + i);
          h.setSearchTimestamp(LocalDateTime.now().minusMinutes(i));
          historyList.add(h);
        }
        when(searchHistoryRepository.findByUserIdOrderBySearchTimestampDesc(userId))
                .thenReturn(historyList);

        List<UserSearchHistory> result = service.getUserSearchHistory(userId);
        assertEquals(3, result.size());
      }
    }

    @Nested
    @DisplayName("Negative Tests")
    class NegativeTests {
      @Test
      @DisplayName("Should handle null user ID")
      public void testGetUserSearchHistory_NullUserId() {
        List<UserSearchHistory> result = service.getUserSearchHistory(null);
        assertNotNull(result);
        assertTrue(result.isEmpty());
      }

      @Test
      @DisplayName("Should handle repository exceptions")
      public void testGetUserSearchHistory_RepositoryException() throws RepositoryException {
        int userId = 2;
        when(searchHistoryRepository.findByUserIdOrderBySearchTimestampDesc(userId))
                .thenThrow(new RepositoryException("Error"));
        List<UserSearchHistory> result = service.getUserSearchHistory(userId);
        assertTrue(result.isEmpty());
      }

      @Test
      @DisplayName("Should handle unexpected exceptions")
      public void testGetUserSearchHistory_UnexpectedException() throws RepositoryException {
        int userId = 2;
        when(searchHistoryRepository.findByUserIdOrderBySearchTimestampDesc(userId))
                .thenThrow(new RuntimeException("Unexpected"));
        List<UserSearchHistory> result = service.getUserSearchHistory(userId);
        assertTrue(result.isEmpty());
      }
    }
  }

  @Nested
  @DisplayName("getUserRecommendations(Integer) Tests")
  class GetUserRecommendationsTests {

    @Nested
    @DisplayName("Negative Tests")
    class NegativeTests {
      @Test
      @DisplayName("Should handle null user ID")
      public void testGetUserRecommendations_NullUserId() {
        List<Map<String, Object>> result = service.getUserRecommendations(null);
        assertNotNull(result);
        assertTrue(result.isEmpty());
      }

      @Test
      @DisplayName("Should handle exceptions during recommendation generation")
      public void testGetUserRecommendations_Exception() throws RepositoryException {
        int userId = 4;
        when(searchHistoryRepository.findByUserIdOrderBySearchTimestampDesc(userId))
                .thenThrow(new RuntimeException("Error generating"));
        List<Map<String, Object>> result = service.getUserRecommendations(userId);
        assertTrue(result.isEmpty());
      }
    }
  }

  @Nested
  @DisplayName("generateSuggestionsByItem(Long) Tests")
  class GenerateSuggestionsByItemTests {

    @Nested
    @DisplayName("Negative Tests")
    class NegativeTests {
      @Test
      @DisplayName("Should handle null item ID")
      public void testGenerateSuggestionsByItem_NullItemId() {
        List<Map<String, Object>> result = service.generateSuggestionsByItem(null);
        assertNotNull(result);
        assertTrue(result.isEmpty());
      }

      @Test
      @DisplayName("Should handle item not found")
      public void testGenerateSuggestionsByItem_ItemNotFound() throws NotFoundException {
        Long itemId = 100L;
        when(itemRepository.getItemById(itemId)).thenReturn(null);
        List<Map<String, Object>> result = service.generateSuggestionsByItem(itemId);
        assertNotNull(result);
        assertTrue(result.isEmpty());
      }

      @Test
      @DisplayName("Should handle unexpected exceptions")
      public void testGenerateSuggestionsByItem_Exception() throws NotFoundException {
        Long itemId = 100L;
        when(itemRepository.getItemById(itemId)).thenThrow(new RuntimeException("Item error"));
        List<Map<String, Object>> result = service.generateSuggestionsByItem(itemId);
        assertTrue(result.isEmpty());
      }
    }
  }

  @Nested
  @DisplayName("clearUserCache() Tests")
  class ClearUserCacheTests {

    @Nested
    @DisplayName("Positive Tests")
    class PositiveTests {
      @Test
      @DisplayName("Should clear user cache successfully")
      public void testClearUserCache() throws Exception {
        Integer userId = 5;
        // Access the private recommendationsCache field from the service instance.
        java.lang.reflect.Field cacheField = SearchRecommendationService.class.getDeclaredField("recommendationsCache");
        cacheField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Integer, List<Map<String, Object>>> cache = (Map<Integer, List<Map<String, Object>>>) cacheField.get(service);

        // Put an entry into the cache.
        cache.put(userId, List.of(Map.of("dummy", "value")));
        // Call the method under test.
        service.clearUserCache(userId);
        // Assert that the cache no longer contains the given key.
        assertFalse(cache.containsKey(userId));
      }
    }
  }
}