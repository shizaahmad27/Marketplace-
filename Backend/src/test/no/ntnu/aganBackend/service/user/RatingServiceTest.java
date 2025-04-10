package no.ntnu.aganBackend.service.user;

import no.ntnu.aganBackend.model.entity.item.Item;
import no.ntnu.aganBackend.model.entity.user.Rating;
import no.ntnu.aganBackend.model.entity.user.User;
import no.ntnu.aganBackend.persistence.exceptions.RepositoryException;
import no.ntnu.aganBackend.persistence.repository.user.RatingRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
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
    testBuyer = new User();
    testBuyer.setId(validBuyerId);

    testSeller = new User();
    testSeller.setId(validSellerId);

    testItem = new Item();
    testItem.setId(validItemId);

    testRating = new Rating();
    testRating.setBuyer(testBuyer);
    testRating.setSeller(testSeller);
    testRating.setItem(testItem);
    testRating.setScore(validScore);
    testRating.setComment(validComment);
  }

  @Nested
  @DisplayName("Submit Rating Tests")
  class SubmitRatingTests {

    @Nested
    @DisplayName("Positive Scenarios")
    class Positive {
      @Test
      @DisplayName("Submit new rating successfully")
      void testSubmitRating_Success_NewRating() throws RepositoryException {
        when(ratingRepository.canUserRateSeller(validBuyerId, validSellerId, validItemId)).thenReturn(true);
        when(ratingRepository.findByBuyerIdAndSellerIdAndItemId(validBuyerId, validSellerId, validItemId))
            .thenReturn(Optional.empty());
        when(ratingRepository.save(any(Rating.class))).thenReturn(testRating);

        Rating result = ratingService.submitRating(testRating);

        assertNotNull(result);
        assertEquals(testRating, result);

        verify(ratingRepository).canUserRateSeller(validBuyerId, validSellerId, validItemId);
        verify(ratingRepository).findByBuyerIdAndSellerIdAndItemId(validBuyerId, validSellerId, validItemId);
        verify(ratingRepository).save(ratingCaptor.capture());

        Rating capturedRating = ratingCaptor.getValue();
        assertNotNull(capturedRating.getRatingDate());
      }

      @Test
      @DisplayName("Update existing rating successfully")
      void testSubmitRating_Success_UpdateExistingRating() throws RepositoryException {
        Rating existingRating = new Rating();
        existingRating.setBuyer(testBuyer);
        existingRating.setSeller(testSeller);
        existingRating.setItem(testItem);
        existingRating.setScore(3);
        existingRating.setComment("Old comment");
        existingRating.setRatingDate(Timestamp.valueOf(LocalDateTime.now().minusDays(1)));

        when(ratingRepository.canUserRateSeller(validBuyerId, validSellerId, validItemId)).thenReturn(true);
        when(ratingRepository.findByBuyerIdAndSellerIdAndItemId(validBuyerId, validSellerId, validItemId))
            .thenReturn(Optional.of(existingRating));
        when(ratingRepository.save(any(Rating.class))).thenReturn(existingRating);

        Rating result = ratingService.submitRating(testRating);

        assertNotNull(result);

        verify(ratingRepository).canUserRateSeller(validBuyerId, validSellerId, validItemId);
        verify(ratingRepository).findByBuyerIdAndSellerIdAndItemId(validBuyerId, validSellerId, validItemId);
        verify(ratingRepository).save(ratingCaptor.capture());

        Rating capturedRating = ratingCaptor.getValue();
        assertEquals(validScore, capturedRating.getScore());
        assertEquals(validComment, capturedRating.getComment());
        assertNotNull(capturedRating.getRatingDate());
      }
    }

    @Nested
    @DisplayName("Negative Scenarios")
    class Negative {
      @Test
      @DisplayName("User cannot rate the seller")
      void testSubmitRating_UserCannotRate() throws RepositoryException {
        when(ratingRepository.canUserRateSeller(validBuyerId, validSellerId, validItemId)).thenReturn(false);

        Rating result = ratingService.submitRating(testRating);

        assertNull(result);

        verify(ratingRepository).canUserRateSeller(validBuyerId, validSellerId, validItemId);
        verify(ratingRepository, never()).findByBuyerIdAndSellerIdAndItemId(anyLong(), anyLong(), anyLong());
        verify(ratingRepository, never()).save(any(Rating.class));
      }

      @Test
      @DisplayName("Repository exception during rating submission")
      void testSubmitRating_RepositoryException() throws RepositoryException {
        when(ratingRepository.canUserRateSeller(validBuyerId, validSellerId, validItemId)).thenReturn(true);
        when(ratingRepository.findByBuyerIdAndSellerIdAndItemId(validBuyerId, validSellerId, validItemId))
            .thenReturn(Optional.empty());
        when(ratingRepository.save(any(Rating.class))).thenThrow(new RepositoryException("Database error"));

        Rating result = ratingService.submitRating(testRating);

        assertNull(result);

        verify(ratingRepository).canUserRateSeller(validBuyerId, validSellerId, validItemId);
        verify(ratingRepository).findByBuyerIdAndSellerIdAndItemId(validBuyerId, validSellerId, validItemId);
        verify(ratingRepository).save(any(Rating.class));
      }
    }
  }

  @Nested
  @DisplayName("Get Seller Rating Summary Tests")
  class GetSellerRatingSummaryTests {

    @Nested
    @DisplayName("Positive Scenarios")
    class Positive {
      @Test
      @DisplayName("Get rating summary successfully")
      void testGetSellerRatingSummary_Success() throws RepositoryException {
        double averageRating = 4.5;
        long totalRatings = 10;

        when(ratingRepository.getAverageRatingForSeller(validSellerId)).thenReturn(averageRating);
        when(ratingRepository.getCountOfRatingsForSeller(validSellerId)).thenReturn(totalRatings);

        Map<String, Object> result = ratingService.getSellerRatingSummary(validSellerId);

        assertNotNull(result);
        assertEquals(averageRating, result.get("averageRating"));
        assertEquals(totalRatings, result.get("totalRatings"));

        verify(ratingRepository).getAverageRatingForSeller(validSellerId);
        verify(ratingRepository).getCountOfRatingsForSeller(validSellerId);
      }
    }

    @Nested
    @DisplayName("Negative Scenarios")
    class Negative {
      @Test
      @DisplayName("Null seller ID")
      void testGetSellerRatingSummary_NullSellerId() throws RepositoryException {
        Map<String, Object> result = ratingService.getSellerRatingSummary(null);

        assertNotNull(result);
        assertEquals(0.0, result.get("averageRating"));
        assertEquals(0, result.get("totalRatings"));

        verify(ratingRepository, never()).getAverageRatingForSeller(anyLong());
        verify(ratingRepository, never()).getCountOfRatingsForSeller(anyLong());
      }

      @Test
      @DisplayName("Null results from repository")
      void testGetSellerRatingSummary_NullResults() throws RepositoryException {
        when(ratingRepository.getAverageRatingForSeller(validSellerId)).thenReturn(null);
        when(ratingRepository.getCountOfRatingsForSeller(validSellerId)).thenReturn(null);

        Map<String, Object> result = ratingService.getSellerRatingSummary(validSellerId);

        assertNotNull(result);
        assertEquals(0.0, ((Number) result.get("averageRating")).doubleValue());
        assertEquals(0, ((Number) result.get("totalRatings")).intValue());

        verify(ratingRepository).getAverageRatingForSeller(validSellerId);
        verify(ratingRepository).getCountOfRatingsForSeller(validSellerId);
      }

      @Test
      @DisplayName("Repository exception")
      void testGetSellerRatingSummary_RepositoryException() throws RepositoryException {
        when(ratingRepository.getAverageRatingForSeller(validSellerId))
            .thenThrow(new RepositoryException("Database error"));

        Map<String, Object> result = ratingService.getSellerRatingSummary(validSellerId);

        assertNotNull(result);
        assertEquals(0.0, result.get("averageRating"));
        assertEquals(0, result.get("totalRatings"));

        verify(ratingRepository).getAverageRatingForSeller(validSellerId);
        verify(ratingRepository, never()).getCountOfRatingsForSeller(anyLong());
      }
    }
  }

  @Nested
  @DisplayName("Get Seller Ratings Tests")
  class GetSellerRatingsTests {

    @Nested
    @DisplayName("Positive Scenarios")
    class Positive {
      @Test
      @DisplayName("Get ratings successfully")
      void testGetSellerRatings_Success() throws RepositoryException {
        List<Rating> expectedRatings = Collections.singletonList(testRating);
        when(ratingRepository.findBySellerId(validSellerId)).thenReturn(expectedRatings);

        List<Rating> result = ratingService.getSellerRatings(validSellerId);

        assertNotNull(result);
        assertEquals(expectedRatings, result);

        verify(ratingRepository).findBySellerId(validSellerId);
      }
    }

    @Nested
    @DisplayName("Negative Scenarios")
    class Negative {
      @Test
      @DisplayName("Null seller ID")
      void testGetSellerRatings_NullSellerId() throws RepositoryException {
        List<Rating> result = ratingService.getSellerRatings(null);

        assertNotNull(result);
        assertTrue(result.isEmpty());

        verify(ratingRepository, never()).findBySellerId(anyLong());
      }

      @Test
      @DisplayName("Repository exception")
      void testGetSellerRatings_RepositoryException() throws RepositoryException {
        when(ratingRepository.findBySellerId(validSellerId))
            .thenThrow(new RepositoryException("Database error"));

        List<Rating> result = ratingService.getSellerRatings(validSellerId);

        assertNotNull(result);
        assertTrue(result.isEmpty());

        verify(ratingRepository).findBySellerId(validSellerId);
      }
    }
  }

  @Nested
  @DisplayName("Can User Rate Seller Tests")
  class CanUserRateSellerTests {

    @Nested
    @DisplayName("Positive Scenarios")
    class Positive {
      @Test
      @DisplayName("User can rate seller")
      void testCanUserRateSeller_Success_CanRate() throws RepositoryException {
        when(ratingRepository.canUserRateSeller(validBuyerId, validSellerId, validItemId)).thenReturn(true);

        boolean result = ratingService.canUserRateSeller(validBuyerId, validSellerId, validItemId);

        assertTrue(result);

        verify(ratingRepository).canUserRateSeller(validBuyerId, validSellerId, validItemId);
      }

      @Test
      @DisplayName("User cannot rate seller")
      void testCanUserRateSeller_Success_CannotRate() throws RepositoryException {
        when(ratingRepository.canUserRateSeller(validBuyerId, validSellerId, validItemId)).thenReturn(false);

        boolean result = ratingService.canUserRateSeller(validBuyerId, validSellerId, validItemId);

        assertFalse(result);

        verify(ratingRepository).canUserRateSeller(validBuyerId, validSellerId, validItemId);
      }
    }

    @Nested
    @DisplayName("Negative Scenarios")
    class Negative {
      @Test
      @DisplayName("Null parameters")
      void testCanUserRateSeller_NullParameters() throws RepositoryException {
        assertFalse(ratingService.canUserRateSeller(null, validSellerId, validItemId));
        assertFalse(ratingService.canUserRateSeller(validBuyerId, null, validItemId));
        assertFalse(ratingService.canUserRateSeller(validBuyerId, validSellerId, null));

        verify(ratingRepository, never()).canUserRateSeller(anyLong(), anyLong(), anyLong());
      }

      @Test
      @DisplayName("Repository exception")
      void testCanUserRateSeller_RepositoryException() throws RepositoryException {
        when(ratingRepository.canUserRateSeller(validBuyerId, validSellerId, validItemId))
            .thenThrow(new RepositoryException("Database error"));

        boolean result = ratingService.canUserRateSeller(validBuyerId, validSellerId, validItemId);

        assertFalse(result);

        verify(ratingRepository).canUserRateSeller(validBuyerId, validSellerId, validItemId);
      }
    }
  }

  @Nested
  @DisplayName("Has User Rated Seller Tests")
  class HasUserRatedSellerTests {

    @Nested
    @DisplayName("Positive Scenarios")
    class Positive {
      @Test
      @DisplayName("User has rated seller")
      void testHasUserRatedSeller_Success_HasRated() throws RepositoryException {
        when(ratingRepository.findByBuyerIdAndSellerIdAndItemId(validBuyerId, validSellerId, validItemId))
            .thenReturn(Optional.of(testRating));

        boolean result = ratingService.hasUserRatedSeller(validBuyerId, validSellerId, validItemId);

        assertTrue(result);

        verify(ratingRepository).findByBuyerIdAndSellerIdAndItemId(validBuyerId, validSellerId, validItemId);
      }

      @Test
      @DisplayName("User has not rated seller")
      void testHasUserRatedSeller_Success_HasNotRated() throws RepositoryException {
        when(ratingRepository.findByBuyerIdAndSellerIdAndItemId(validBuyerId, validSellerId, validItemId))
            .thenReturn(Optional.empty());

        boolean result = ratingService.hasUserRatedSeller(validBuyerId, validSellerId, validItemId);

        assertFalse(result);

        verify(ratingRepository).findByBuyerIdAndSellerIdAndItemId(validBuyerId, validSellerId, validItemId);
      }
    }

    @Nested
    @DisplayName("Negative Scenarios")
    class Negative {
      @Test
      @DisplayName("Null parameters")
      void testHasUserRatedSeller_NullParameters() throws RepositoryException {
        assertFalse(ratingService.hasUserRatedSeller(null, validSellerId, validItemId));
        assertFalse(ratingService.hasUserRatedSeller(validBuyerId, null, validItemId));
        assertFalse(ratingService.hasUserRatedSeller(validBuyerId, validSellerId, null));

        verify(ratingRepository, never()).findByBuyerIdAndSellerIdAndItemId(anyLong(), anyLong(), anyLong());
      }

      @Test
      @DisplayName("Repository exception")
      void testHasUserRatedSeller_RepositoryException() throws RepositoryException {
        when(ratingRepository.findByBuyerIdAndSellerIdAndItemId(validBuyerId, validSellerId, validItemId))
            .thenThrow(new RepositoryException("Database error"));

        boolean result = ratingService.hasUserRatedSeller(validBuyerId, validSellerId, validItemId);

        assertFalse(result);

        verify(ratingRepository).findByBuyerIdAndSellerIdAndItemId(validBuyerId, validSellerId, validItemId);
      }
    }
  }
}