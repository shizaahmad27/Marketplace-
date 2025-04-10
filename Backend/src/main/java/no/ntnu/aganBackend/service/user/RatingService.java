package no.ntnu.aganBackend.service.user;

import no.ntnu.aganBackend.model.entity.user.Rating;
import no.ntnu.aganBackend.persistence.exceptions.RepositoryException;
import no.ntnu.aganBackend.persistence.repository.user.RatingRepository;
import no.ntnu.aganBackend.service.content.NotificationService;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.nio.file.AccessDeniedException;
import java.sql.Timestamp;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * <h3>Rating Service</h3>
 * Service class for handling user ratings.
 * <p>
 * This service provides methods to submit ratings, retrieve rating summaries,
 * and check if a user can rate a seller based on completed transactions.
 * </p>
 *
 * @see Rating
 * @see RatingRepository
 *
 */


@Service
public class RatingService {

  /**
   * Logger for logging messages
   */

  private static final org.slf4j.Logger logger = org.slf4j.LoggerFactory.getLogger(RatingService.class);

  /**
   * Rating repository for accessing rating data
   */

  @Autowired
  private final RatingRepository ratingRepository;


  /**
   * Constructs a new RatingService with the necessary dependencies.
   */

  @Autowired
  public RatingService(RatingRepository ratingRepository) {
    this.ratingRepository = ratingRepository;
  }

  /**
 * Submits a new rating or updates an existing one
 * @param rating The rating to submit
 * @return The saved rating with ID, or null if there was an error
 */
public Rating submitRating(Rating rating) {
  try {
    if (!canUserRateSeller(
        rating.getBuyer().getId(),
        rating.getSeller().getId(),
        rating.getItem().getId())) {
      logger.warn("User {} not authorized to rate seller {} for item {}",
          rating.getBuyer().getId(), rating.getSeller().getId(), rating.getItem().getId());
      return null;
    }
    rating.setRatingDate(new Timestamp(System.currentTimeMillis()));

    try {
      Optional<Rating> existingRating = ratingRepository.findByBuyerIdAndSellerIdAndItemId(
          rating.getBuyer().getId(),
          rating.getSeller().getId(),
          rating.getItem().getId());

      if (existingRating.isPresent()) {
        Rating existing = existingRating.get();
        existing.setScore(rating.getScore());
        existing.setComment(rating.getComment());
        existing.setRatingDate(rating.getRatingDate());
        return ratingRepository.save(existing);
      }
      return ratingRepository.save(rating);
    } catch (RepositoryException e) {
      logger.error("Database error while saving rating: {}", e.getMessage());
      return null;
    }
  } catch (Exception e) {
    logger.error("Unexpected error processing rating: {}", e.getMessage());
    return null;
  }
}

/**
 * Gets a summary of ratings for a seller
 * @param sellerId The seller ID
 * @return Map containing average rating and total number of ratings
 */
public Map<String, Object> getSellerRatingSummary(Long sellerId) {
  Map<String, Object> summary = new HashMap<>();
  summary.put("averageRating", 0.0);
  summary.put("totalRatings", 0);

  if (sellerId == null) {
    logger.warn("Attempted to get rating summary with null sellerId");
    return summary;
  }

  try {
    Double avgRating = ratingRepository.getAverageRatingForSeller(sellerId);
    Long totalRatings = ratingRepository.getCountOfRatingsForSeller(sellerId);

    summary.put("averageRating", avgRating != null ? avgRating : 0.0);
    summary.put("totalRatings", totalRatings != null ? totalRatings : 0);

  } catch (RepositoryException e) {
    logger.error("Database error retrieving rating summary for seller {}: {}",
        sellerId, e.getMessage());
  } catch (Exception e) {
    logger.error("Unexpected error retrieving rating summary for seller {}: {}",
        sellerId, e.getMessage());
  }

  return summary;
}

 /**
 * Gets all ratings for a seller
 * @param sellerId The seller ID
 * @return List of ratings, or empty list if an error occurs
 */
public List<Rating> getSellerRatings(Long sellerId) {
  if (sellerId == null) {
    logger.warn("Attempted to get ratings with null sellerId");
    return List.of();
  }

  try {
    return ratingRepository.findBySellerId(sellerId);
  } catch (RepositoryException e) {
    logger.error("Database error retrieving ratings for seller {}: {}", sellerId, e.getMessage());
    return List.of();
  } catch (Exception e) {
    logger.error("Unexpected error retrieving ratings for seller {}: {}", sellerId, e.getMessage());
    return List.of();
  }
}
 /**
   * Checks if a user can rate a seller based on completed transactions
   * @param buyerId The buyer ID
   * @param sellerId The seller ID
   * @param itemId The item ID
   * @return true if the user can rate, false otherwise
   */
  public boolean canUserRateSeller(Long buyerId, Long sellerId, Long itemId) {
    if (buyerId == null || sellerId == null || itemId == null) {
      logger.warn("Attempted to check rating eligibility with null parameters");
      return false;
    }

    try {
      return ratingRepository.canUserRateSeller(buyerId, sellerId, itemId);
    } catch (RepositoryException e) {
      logger.error("Database error checking if user {} can rate seller {} for item {}: {}",
          buyerId, sellerId, itemId, e.getMessage());
      return false;
    } catch (Exception e) {
      logger.error("Unexpected error checking if user {} can rate seller {} for item {}: {}",
          buyerId, sellerId, itemId, e.getMessage());
      return false;
    }
  }

  /**
   * Checks if a user has already rated a seller for a specific item
   *
   * @param buyerId the ID of the buyer
   * @param sellerId the ID of the seller
   * @param itemId the ID of the item
   * @return true if the user has rated the seller, false otherwise
   */
  public boolean hasUserRatedSeller(Long buyerId, Long sellerId, Long itemId) {
    if (buyerId == null || sellerId == null || itemId == null) {
      logger.warn("Attempted to check existing rating with null parameters");
      return false;
    }

    try {
      return ratingRepository.findByBuyerIdAndSellerIdAndItemId(
          buyerId, sellerId, itemId).isPresent();
    } catch (RepositoryException e) {
      logger.error("Database error checking if user {} has rated seller {} for item {}: {}",
          buyerId, sellerId, itemId, e.getMessage());
      return false;
    } catch (Exception e) {
      logger.error("Unexpected error checking if user {} has rated seller {} for item {}: {}",
          buyerId, sellerId, itemId, e.getMessage());
      return false;
    }
  }
}