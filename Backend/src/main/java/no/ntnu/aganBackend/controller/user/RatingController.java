package no.ntnu.aganBackend.controller.user;

import no.ntnu.aganBackend.model.entity.user.Rating;
import no.ntnu.aganBackend.service.user.RatingService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.nio.file.AccessDeniedException;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/ratings")
public class RatingController {
  private final RatingService ratingService;

  @Autowired
  public RatingController(RatingService ratingService) {
    this.ratingService = ratingService;
  }

  @PostMapping
  public ResponseEntity<Rating> submitRating(@RequestBody Rating rating) throws AccessDeniedException {
    return ResponseEntity.ok(ratingService.submitRating(rating));
  }

  @GetMapping("/seller/{sellerId}/summary")
  public ResponseEntity<Map<String, Object>> getSellerRatingSummary(@PathVariable Long sellerId) {
    return ResponseEntity.ok(ratingService.getSellerRatingSummary(sellerId));
  }

  @GetMapping("/seller/{sellerId}")
  public ResponseEntity<List<Rating>> getSellerRatings(@PathVariable Long sellerId) {
    return ResponseEntity.ok(ratingService.getSellerRatings(sellerId));
  }

  @GetMapping("/can-rate")
  public ResponseEntity<Boolean> canUserRateSeller(
          @RequestParam Long buyerId,
          @RequestParam Long sellerId,
          @RequestParam Long itemId) {
    return ResponseEntity.ok(ratingService.canUserRateSeller(buyerId, sellerId, itemId));
  }

  @GetMapping("/has-rated")
  public ResponseEntity<Boolean> hasUserRatedSeller(
          @RequestParam Long buyerId,
          @RequestParam Long sellerId,
          @RequestParam Long itemId) {
      return ResponseEntity.ok(ratingService.hasUserRatedSeller(buyerId, sellerId, itemId));
  }

}