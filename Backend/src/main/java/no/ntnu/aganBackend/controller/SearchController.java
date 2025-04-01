package no.ntnu.aganBackend.controller;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import no.ntnu.aganBackend.model.UserSearchHistory;
import no.ntnu.aganBackend.service.SearchRecommendationService;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/search")
public class SearchController {
    private static final Logger logger = LoggerFactory.getLogger(SearchController.class);

    @Autowired
    private SearchRecommendationService searchRecommendationService;

    /**
     * Handles a user's search request.
     *
     * @param userId ID of the user performing the search
     * @param searchQuery the search term
     * @return response indicating success or failure
     */
    @PostMapping("/query")
    public ResponseEntity<Map<String, Object>> searchQuery(
            @RequestParam("userId") Integer userId,
            @RequestParam("query") String searchQuery) {

        Map<String, Object> response = new HashMap<>();

        if (userId == null || searchQuery == null || searchQuery.trim().isEmpty()) {
            response.put("success", false);
            response.put("message", "User ID and search query are required");
            return ResponseEntity.badRequest().body(response);
        }

        try {
            boolean success = searchRecommendationService.saveSearchQuery(userId, searchQuery);

            if (success) {
                response.put("success", true);
                response.put("message", "Search recorded successfully");
                return ResponseEntity.ok(response);
            } else {
                response.put("success", false);
                response.put("message", "Failed to process search");
                return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
            }
        } catch (Exception e) {
            logger.error("Error processing search request: {}", e.getMessage(), e);
            response.put("success", false);
            response.put("message", "An error occurred while processing your search");
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }

    /**
     * Retrieves a user's search history.
     *
     * @param userId ID of the user
     * @return list of search history entries
     */
    @GetMapping("/history/{userId}")
    public ResponseEntity<Map<String, Object>> getUserSearchHistory(@PathVariable Integer userId) {
        Map<String, Object> response = new HashMap<>();

        try {
            List<UserSearchHistory> searchHistory = searchRecommendationService.getUserSearchHistory(userId);

            response.put("success", true);
            response.put("searchHistory", searchHistory);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            logger.error("Error retrieving search history for user {}: {}", userId, e.getMessage(), e);
            response.put("success", false);
            response.put("message", "Failed to retrieve search history");
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }

    /**
     * Retrieves a user's recommended items.
     *
     * @param userId ID of the user
     * @return list of recommended items
     */
    @GetMapping("/recommendations/{userId}")
    public ResponseEntity<Map<String, Object>> getUserRecommendations(@PathVariable Integer userId) {
        Map<String, Object> response = new HashMap<>();

        try {
            List<Map<String, Object>> recommendations = searchRecommendationService.getUserRecommendations(userId);

            response.put("success", true);
            response.put("recommendations", recommendations);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            logger.error("Error retrieving recommendations for user {}: {}", userId, e.getMessage(), e);
            response.put("success", false);
            response.put("message", "Failed to retrieve recommendations");
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }

    /**
     * Clears cached recommendations for a specific user.
     *
     * @param userId ID of the user
     * @return response indicating success or failure
     */
    @PostMapping("/recommendations/refresh/{userId}")
    public ResponseEntity<Map<String, Object>> refreshUserRecommendations(@PathVariable Integer userId) {
        Map<String, Object> response = new HashMap<>();

        try {
            searchRecommendationService.clearUserCache(userId);
            response.put("success", true);
            response.put("message", "Recommendations refreshed successfully");
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            logger.error("Error refreshing recommendations for user {}: {}", userId, e.getMessage(), e);
            response.put("success", false);
            response.put("message", "Failed to refresh recommendations");
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }
}