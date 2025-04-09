package no.ntnu.aganBackend.controller.content;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import no.ntnu.aganBackend.model.entity.user.UserSearchHistory;
import no.ntnu.aganBackend.service.content.SearchRecommendationService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "Search", description = "Endpoints for managing searches and recommendations")
@RestController
@RequestMapping("/api/search")
public class SearchController {
  private static final Logger LOGGER = LoggerFactory.getLogger(SearchController.class);

  @Autowired
  private SearchRecommendationService searchRecommendationService;

  @Operation(summary = "Record search query", description = "Saves a user's search query to their history")
  @ApiResponses(value = {
      @ApiResponse(responseCode = "200", description = "Search recorded successfully"),
      @ApiResponse(responseCode = "400", description = "Invalid request parameters"),
      @ApiResponse(responseCode = "500", description = "Failed to process search")
  })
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
      LOGGER.error("Error processing search request: {}", e.getMessage(), e);
      response.put("success", false);
      response.put("message", "An error occurred while processing your search");
      return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
    }
  }

  @Operation(summary = "Get user search history", description = "Retrieves a user's search history")
  @ApiResponses(value = {
      @ApiResponse(responseCode = "200", description = "Successfully retrieved search history"),
      @ApiResponse(responseCode = "500", description = "Failed to retrieve search history")
  })
  @GetMapping("/history/{userId}")
  public ResponseEntity<Map<String, Object>> getUserSearchHistory(@PathVariable Integer userId) {
    Map<String, Object> response = new HashMap<>();

    try {
      List<UserSearchHistory> searchHistory =
          searchRecommendationService.getUserSearchHistory(userId);

      response.put("success", true);
      response.put("searchHistory", searchHistory);
      return ResponseEntity.ok(response);
    } catch (Exception e) {
      LOGGER.error("Error retrieving search history for user {}: {}", userId, e.getMessage(), e);
      response.put("success", false);
      response.put("message", "Failed to retrieve search history");
      return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
    }
  }

  @Operation(summary = "Get user recommendations", description = "Retrieves personalized recommendations for a user")
  @ApiResponses(value = {
      @ApiResponse(responseCode = "200", description = "Successfully retrieved recommendations"),
      @ApiResponse(responseCode = "500", description = "Failed to retrieve recommendations")
  })
  @GetMapping("/recommendations/{userId}")
  public ResponseEntity<List<Map<String, Object>>> getUserRecommendations(@PathVariable Integer userId) {
    try {
      List<Map<String, Object>> recommendations =
          searchRecommendationService.getUserRecommendations(userId);

      return ResponseEntity.ok(recommendations);
    } catch (Exception e) {
      LOGGER.error("Error retrieving recommendations for user {}: {}", userId, e.getMessage(), e);
      return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(List.of());
    }
  }

  @Operation(summary = "Refresh user recommendations", description = "Clears cached recommendations for a user")
  @ApiResponses(value = {
      @ApiResponse(responseCode = "200", description = "Recommendations refreshed successfully"),
      @ApiResponse(responseCode = "500", description = "Failed to refresh recommendations")
  })
  @PostMapping("/recommendations/refresh/{userId}")
  public ResponseEntity<Map<String, Object>> refreshUserRecommendations(
      @PathVariable Integer userId) {
    Map<String, Object> response = new HashMap<>();

    try {
      searchRecommendationService.clearUserCache(userId);
      response.put("success", true);
      response.put("message", "Recommendations refreshed successfully");
      return ResponseEntity.ok(response);
    } catch (Exception e) {
      LOGGER.error("Error refreshing recommendations for user {}: {}", userId, e.getMessage(), e);
      response.put("success", false);
      response.put("message", "Failed to refresh recommendations");
      return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
    }
  }
    }