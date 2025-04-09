package no.ntnu.aganBackend.controller.user;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import no.ntnu.aganBackend.model.entity.user.Rating;
import no.ntnu.aganBackend.service.user.RatingService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.nio.file.AccessDeniedException;
import java.util.List;
import java.util.Map;

@Tag(name = "Ratings", description = "Endpoints for managing user ratings")
@RestController
@RequestMapping("/api/ratings")
public class RatingController {
  private static final Logger LOGGER = LoggerFactory.getLogger(RatingController.class);

  private final RatingService ratingService;

  @Autowired
  public RatingController(RatingService ratingService) {
    this.ratingService = ratingService;
  }

  @Operation(summary = "Submit a rating", description = "Submits a rating from a buyer to a seller")
  @ApiResponses(value = {
      @ApiResponse(responseCode = "200", description = "Rating submitted successfully"),
      @ApiResponse(responseCode = "400", description = "Invalid rating data"),
      @ApiResponse(responseCode = "403", description = "User not authorized to rate this seller")
  })
  @PostMapping
  public ResponseEntity<Rating> submitRating(@RequestBody Rating rating) {
    try {
      LOGGER.info("Submitting rating from buyer ID: {} to seller ID: {}",
          rating.getBuyerId(), rating.getSellerId());
      Rating savedRating = ratingService.submitRating(rating);
      LOGGER.info("Rating submitted successfully with ID: {}", savedRating.getId());
      return ResponseEntity.ok(savedRating);
    } catch (AccessDeniedException e) {
      LOGGER.warn("Access denied for rating submission: {}", e.getMessage());
      return ResponseEntity.status(HttpStatus.FORBIDDEN).body(null);
    } catch (Exception e) {
      LOGGER.error("Error submitting rating: {}", e.getMessage(), e);
      return ResponseEntity.badRequest().body(null);
    }
  }

  @Operation(summary = "Get seller rating summary", description = "Retrieves a summary of ratings for a seller")
  @ApiResponses(value = {
      @ApiResponse(responseCode = "200", description = "Successfully retrieved rating summary"),
      @ApiResponse(responseCode = "404", description = "Seller not found")
  })
  @GetMapping("/seller/{sellerId}/summary")
  public ResponseEntity<Map<String, Object>> getSellerRatingSummary(@PathVariable Long sellerId) {
    LOGGER.info("Fetching rating summary for seller ID: {}", sellerId);
    try {
      Map<String, Object> summary = ratingService.getSellerRatingSummary(sellerId);
      return ResponseEntity.ok(summary);
    } catch (Exception e) {
      LOGGER.error("Error getting seller rating summary for ID {}: {}", sellerId, e.getMessage(), e);
      return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(null);
    }
  }

  @Operation(summary = "Get seller ratings", description = "Retrieves all ratings for a seller")
  @ApiResponses(value = {
      @ApiResponse(responseCode = "200", description = "Successfully retrieved ratings"),
      @ApiResponse(responseCode = "404", description = "Seller not found")
  })
  @GetMapping("/seller/{sellerId}")
  public ResponseEntity<List<Rating>> getSellerRatings(@PathVariable Long sellerId) {
    LOGGER.info("Fetching all ratings for seller ID: {}", sellerId);
    try {
      List<Rating> ratings = ratingService.getSellerRatings(sellerId);
      return ResponseEntity.ok(ratings);
    } catch (Exception e) {
      LOGGER.error("Error getting ratings for seller ID {}: {}", sellerId, e.getMessage(), e);
      return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(null);
    }
  }

  @Operation(summary = "Check if user can rate seller", description = "Verifies if a user is eligible to rate a seller for a specific item")
  @ApiResponses(value = {
      @ApiResponse(responseCode = "200", description = "Successfully checked rating eligibility")
  })
  @GetMapping("/can-rate")
  public ResponseEntity<Boolean> canUserRateSeller(
          @RequestParam Long buyerId,
          @RequestParam Long sellerId,
          @RequestParam Long itemId) {
    LOGGER.info("Checking if buyer ID: {} can rate seller ID: {} for item ID: {}",
        buyerId, sellerId, itemId);
    try {
      Boolean canRate = ratingService.canUserRateSeller(buyerId, sellerId, itemId);
      return ResponseEntity.ok(canRate);
    } catch (Exception e) {
      LOGGER.error("Error checking if user can rate: {}", e.getMessage(), e);
      return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(false);
    }
  }

  @Operation(summary = "Check if user has rated seller", description = "Checks if a user has already rated a seller for a specific item")
  @ApiResponses(value = {
      @ApiResponse(responseCode = "200", description = "Successfully checked if rating exists")
  })
  @GetMapping("/has-rated")
  public ResponseEntity<Boolean> hasUserRatedSeller(
          @RequestParam Long buyerId,
          @RequestParam Long sellerId,
          @RequestParam Long itemId) {
    LOGGER.info("Checking if buyer ID: {} has rated seller ID: {} for item ID: {}",
        buyerId, sellerId, itemId);
    try {
      Boolean hasRated = ratingService.hasUserRatedSeller(buyerId, sellerId, itemId);
      return ResponseEntity.ok(hasRated);
    } catch (Exception e) {
      LOGGER.error("Error checking if user has rated: {}", e.getMessage(), e);
      return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(false);
    }
  }
}