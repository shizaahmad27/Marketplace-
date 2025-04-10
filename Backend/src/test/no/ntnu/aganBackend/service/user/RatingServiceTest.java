package no.ntnu.aganBackend.service.user;

import no.ntnu.aganBackend.model.entity.item.Item;
import no.ntnu.aganBackend.model.entity.user.Rating;
import no.ntnu.aganBackend.model.entity.user.User;
import no.ntnu.aganBackend.persistence.exceptions.RepositoryException;
import no.ntnu.aganBackend.persistence.repository.user.RatingRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class RatingServiceTest {

  @Mock
  private RatingRepository ratingRepository;

  @InjectMocks
  private RatingService ratingService;

  @Captor
  private ArgumentCaptor<Rating> ratingCaptor;

  private Rating testRating;
  private User testBuyer;
  private User testSeller;
  private Item testItem;

  private final Long validBuyerId = 1L;
  private final Long validSellerId = 2L;
  private final Long validItemId = 3L;
  private final int validScore = 5;
  private final String validComment = "Great seller!";

  @BeforeEach
  void setUp() {
    // Set up test buyer
    testBuyer = new User();
    testBuyer.setId(validBuyerId);

    // Set up test seller
    testSeller = new User();
    testSeller.setId(validSellerId);

    // Set up test item
    testItem = new Item();
    testItem.setId(validItemId);

    // Set up test rating
    testRating = new Rating();
    testRating.setBuyer(testBuyer);
    testRating.setSeller(testSeller);
    testRating.setItem(testItem);
    testRating.setScore(validScore);
    testRating.setComment(validComment);
  }

  @Test
  void testSubmitRating_Success_NewRating() throws RepositoryException {
    // Arrange
    when(ratingRepository.canUserRateSeller(validBuyerId, validSellerId, validItemId)).thenReturn(true);
    when(ratingRepository.findByBuyerIdAndSellerIdAndItemId(validBuyerId, validSellerId, validItemId))
        .thenReturn(Optional.empty());
    when(ratingRepository.save(any(Rating.class))).thenReturn(testRating);

    // Act
    Rating result = ratingService.submitRating(testRating);

    // Assert
    assertNotNull(result);
    assertEquals(testRating, result);

    // Verify repository calls
    verify(ratingRepository).canUserRateSeller(validBuyerId, validSellerId, validItemId);
    verify(ratingRepository).findByBuyerIdAndSellerIdAndItemId(validBuyerId, validSellerId, validItemId);
    verify(ratingRepository).save(ratingCaptor.capture());

    // Verify rating timestamp was set
    Rating capturedRating = ratingCaptor.getValue();
    assertNotNull(capturedRating.getRatingDate());
  }

  @Test
  void testSubmitRating_Success_UpdateExistingRating() throws RepositoryException {
    // Arrange
    Rating existingRating = new Rating();
    existingRating.setBuyer(testBuyer);
    existingRating.setSeller(testSeller);
    existingRating.setItem(testItem);
    existingRating.setScore(3); // Different score than the new one
    existingRating.setComment("Old comment");
    existingRating.setRatingDate(Timestamp.valueOf(LocalDateTime.now().minusDays(1)));

    when(ratingRepository.canUserRateSeller(validBuyerId, validSellerId, validItemId)).thenReturn(true);
    when(ratingRepository.findByBuyerIdAndSellerIdAndItemId(validBuyerId, validSellerId, validItemId))
        .thenReturn(Optional.of(existingRating));
    when(ratingRepository.save(any(Rating.class))).thenReturn(existingRating);

    // Act
    Rating result = ratingService.submitRating(testRating);

    // Assert
    assertNotNull(result);

    // Verify repository calls
    verify(ratingRepository).canUserRateSeller(validBuyerId, validSellerId, validItemId);
    verify(ratingRepository).findByBuyerIdAndSellerIdAndItemId(validBuyerId, validSellerId, validItemId);
    verify(ratingRepository).save(ratingCaptor.capture());

    // Verify the existing rating was updated with new values
    Rating capturedRating = ratingCaptor.getValue();
    assertEquals(validScore, capturedRating.getScore());
    assertEquals(validComment, capturedRating.getComment());
    assertNotNull(capturedRating.getRatingDate());
  }

  @Test
  void testSubmitRating_UserCannotRate() throws RepositoryException {
    // Arrange
    when(ratingRepository.canUserRateSeller(validBuyerId, validSellerId, validItemId)).thenReturn(false);

    // Act
    Rating result = ratingService.submitRating(testRating);

    // Assert
    assertNull(result);

    // Verify repository calls
    verify(ratingRepository).canUserRateSeller(validBuyerId, validSellerId, validItemId);
    verify(ratingRepository, never()).findByBuyerIdAndSellerIdAndItemId(anyLong(), anyLong(), anyLong());
    verify(ratingRepository, never()).save(any(Rating.class));
  }

  @Test
  void testSubmitRating_RepositoryException() throws RepositoryException {
    // Arrange
    when(ratingRepository.canUserRateSeller(validBuyerId, validSellerId, validItemId)).thenReturn(true);
    when(ratingRepository.findByBuyerIdAndSellerIdAndItemId(validBuyerId, validSellerId, validItemId))
        .thenReturn(Optional.empty());
    when(ratingRepository.save(any(Rating.class))).thenThrow(new RepositoryException("Database error"));

    // Act
    Rating result = ratingService.submitRating(testRating);

    // Assert
    assertNull(result);

    // Verify repository calls
    verify(ratingRepository).canUserRateSeller(validBuyerId, validSellerId, validItemId);
    verify(ratingRepository).findByBuyerIdAndSellerIdAndItemId(validBuyerId, validSellerId, validItemId);
    verify(ratingRepository).save(any(Rating.class));
  }

  @Test
  void testGetSellerRatingSummary_Success() throws RepositoryException {
    // Arrange
    double averageRating = 4.5;
    long totalRatings = 10;

    when(ratingRepository.getAverageRatingForSeller(validSellerId)).thenReturn(averageRating);
    when(ratingRepository.getCountOfRatingsForSeller(validSellerId)).thenReturn(totalRatings);

    // Act
    Map<String, Object> result = ratingService.getSellerRatingSummary(validSellerId);

    // Assert
    assertNotNull(result);
    assertEquals(averageRating, result.get("averageRating"));
    assertEquals(totalRatings, result.get("totalRatings"));

    // Verify repository calls
    verify(ratingRepository).getAverageRatingForSeller(validSellerId);
    verify(ratingRepository).getCountOfRatingsForSeller(validSellerId);
  }

  @Test
  void testGetSellerRatingSummary_NullSellerId() throws RepositoryException {
    // Act
    Map<String, Object> result = ratingService.getSellerRatingSummary(null);

    // Assert
    assertNotNull(result);
    assertEquals(0.0, result.get("averageRating"));
    assertEquals(0, result.get("totalRatings"));

    // Verify repository calls
    verify(ratingRepository, never()).getAverageRatingForSeller(anyLong());
    verify(ratingRepository, never()).getCountOfRatingsForSeller(anyLong());
  }

  @Test
  public void testGetSellerRatingSummary_NullResults() throws RepositoryException {
    // Arrange
    when(ratingRepository.getAverageRatingForSeller(validSellerId)).thenReturn(null);
    when(ratingRepository.getCountOfRatingsForSeller(validSellerId)).thenReturn(null);

    // Act
    Map<String, Object> result = ratingService.getSellerRatingSummary(validSellerId);

    // Assert using numeric conversion:
    assertNotNull(result);
    assertEquals(0.0, ((Number) result.get("averageRating")).doubleValue());
    assertEquals(0, ((Number) result.get("totalRatings")).intValue());

    // Alternatively, if you want to check for Long:
    // assertEquals(Long.valueOf(0), result.get("totalRatings"));

    // Verify repository calls
    verify(ratingRepository).getAverageRatingForSeller(validSellerId);
    verify(ratingRepository).getCountOfRatingsForSeller(validSellerId);
  }


  @Test
  void testGetSellerRatingSummary_RepositoryException() throws RepositoryException {
    // Arrange
    when(ratingRepository.getAverageRatingForSeller(validSellerId))
        .thenThrow(new RepositoryException("Database error"));

    // Act
    Map<String, Object> result = ratingService.getSellerRatingSummary(validSellerId);

    // Assert
    assertNotNull(result);
    assertEquals(0.0, result.get("averageRating"));
    assertEquals(0, result.get("totalRatings"));

    // Verify repository calls
    verify(ratingRepository).getAverageRatingForSeller(validSellerId);
    verify(ratingRepository, never()).getCountOfRatingsForSeller(anyLong());
  }

  @Test
  void testGetSellerRatings_Success() throws RepositoryException {
    // Arrange
    List<Rating> expectedRatings = Collections.singletonList(testRating);
    when(ratingRepository.findBySellerId(validSellerId)).thenReturn(expectedRatings);

    // Act
    List<Rating> result = ratingService.getSellerRatings(validSellerId);

    // Assert
    assertNotNull(result);
    assertEquals(expectedRatings, result);

    // Verify repository calls
    verify(ratingRepository).findBySellerId(validSellerId);
  }

  @Test
  void testGetSellerRatings_NullSellerId() throws RepositoryException {
    // Act
    List<Rating> result = ratingService.getSellerRatings(null);

    // Assert
    assertNotNull(result);
    assertTrue(result.isEmpty());

    // Verify repository calls
    verify(ratingRepository, never()).findBySellerId(anyLong());
  }

  @Test
  void testGetSellerRatings_RepositoryException() throws RepositoryException {
    // Arrange
    when(ratingRepository.findBySellerId(validSellerId))
        .thenThrow(new RepositoryException("Database error"));

    // Act
    List<Rating> result = ratingService.getSellerRatings(validSellerId);

    // Assert
    assertNotNull(result);
    assertTrue(result.isEmpty());

    // Verify repository calls
    verify(ratingRepository).findBySellerId(validSellerId);
  }

  @Test
  void testCanUserRateSeller_Success_CanRate() throws RepositoryException {
    // Arrange
    when(ratingRepository.canUserRateSeller(validBuyerId, validSellerId, validItemId)).thenReturn(true);

    // Act
    boolean result = ratingService.canUserRateSeller(validBuyerId, validSellerId, validItemId);

    // Assert
    assertTrue(result);

    // Verify repository calls
    verify(ratingRepository).canUserRateSeller(validBuyerId, validSellerId, validItemId);
  }

  @Test
  void testCanUserRateSeller_Success_CannotRate() throws RepositoryException {
    // Arrange
    when(ratingRepository.canUserRateSeller(validBuyerId, validSellerId, validItemId)).thenReturn(false);

    // Act
    boolean result = ratingService.canUserRateSeller(validBuyerId, validSellerId, validItemId);

    // Assert
    assertFalse(result);

    // Verify repository calls
    verify(ratingRepository).canUserRateSeller(validBuyerId, validSellerId, validItemId);
  }

  @Test
  void testCanUserRateSeller_NullParameters() throws RepositoryException {
    // Act & Assert for each null parameter case
    assertFalse(ratingService.canUserRateSeller(null, validSellerId, validItemId));
    assertFalse(ratingService.canUserRateSeller(validBuyerId, null, validItemId));
    assertFalse(ratingService.canUserRateSeller(validBuyerId, validSellerId, null));

    // Verify repository calls
    verify(ratingRepository, never()).canUserRateSeller(anyLong(), anyLong(), anyLong());
  }

  @Test
  void testCanUserRateSeller_RepositoryException() throws RepositoryException {
    // Arrange
    when(ratingRepository.canUserRateSeller(validBuyerId, validSellerId, validItemId))
        .thenThrow(new RepositoryException("Database error"));

    // Act
    boolean result = ratingService.canUserRateSeller(validBuyerId, validSellerId, validItemId);

    // Assert
    assertFalse(result);

    // Verify repository calls
    verify(ratingRepository).canUserRateSeller(validBuyerId, validSellerId, validItemId);
  }

  @Test
  void testHasUserRatedSeller_Success_HasRated() throws RepositoryException {
    // Arrange
    when(ratingRepository.findByBuyerIdAndSellerIdAndItemId(validBuyerId, validSellerId, validItemId))
        .thenReturn(Optional.of(testRating));

    // Act
    boolean result = ratingService.hasUserRatedSeller(validBuyerId, validSellerId, validItemId);

    // Assert
    assertTrue(result);

    // Verify repository calls
    verify(ratingRepository).findByBuyerIdAndSellerIdAndItemId(validBuyerId, validSellerId, validItemId);
  }

  @Test
  void testHasUserRatedSeller_Success_HasNotRated() throws RepositoryException {
    // Arrange
    when(ratingRepository.findByBuyerIdAndSellerIdAndItemId(validBuyerId, validSellerId, validItemId))
        .thenReturn(Optional.empty());

    // Act
    boolean result = ratingService.hasUserRatedSeller(validBuyerId, validSellerId, validItemId);

    // Assert
    assertFalse(result);

    // Verify repository calls
    verify(ratingRepository).findByBuyerIdAndSellerIdAndItemId(validBuyerId, validSellerId, validItemId);
  }

  @Test
  void testHasUserRatedSeller_NullParameters() throws RepositoryException {
    // Act & Assert for each null parameter case
    assertFalse(ratingService.hasUserRatedSeller(null, validSellerId, validItemId));
    assertFalse(ratingService.hasUserRatedSeller(validBuyerId, null, validItemId));
    assertFalse(ratingService.hasUserRatedSeller(validBuyerId, validSellerId, null));

    // Verify repository calls
    verify(ratingRepository, never()).findByBuyerIdAndSellerIdAndItemId(anyLong(), anyLong(), anyLong());
  }

  @Test
  void testHasUserRatedSeller_RepositoryException() throws RepositoryException {
    // Arrange
    when(ratingRepository.findByBuyerIdAndSellerIdAndItemId(validBuyerId, validSellerId, validItemId))
        .thenThrow(new RepositoryException("Database error"));

    // Act
    boolean result = ratingService.hasUserRatedSeller(validBuyerId, validSellerId, validItemId);

    // Assert
    assertFalse(result);

    // Verify repository calls
    verify(ratingRepository).findByBuyerIdAndSellerIdAndItemId(validBuyerId, validSellerId, validItemId);
  }
}