package no.ntnu.aganBackend.persistence.repository.user;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import no.ntnu.aganBackend.model.entity.item.Item;
import no.ntnu.aganBackend.model.entity.user.Rating;
import no.ntnu.aganBackend.model.entity.user.User;
import no.ntnu.aganBackend.persistence.exceptions.RepositoryException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;

import java.lang.reflect.Field;
import java.sql.*;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.*;

@ExtendWith(MockitoExtension.class)
public class RatingRepositoryTest {

  @InjectMocks
  private RatingRepository repository;

  @Mock
  private org.springframework.jdbc.core.JdbcTemplate jdbcTemplate;

  // =======================================================
  // Tests for save(Rating rating)
  // =======================================================

  @Test
  public void testSave_CreateNewRating_Success() throws Exception {
    // Prepare a new Rating (id is null)
    Rating rating = new Rating();
    rating.setScore(4);
    rating.setComment("Good");
    rating.setRatingDate(Timestamp.valueOf(LocalDateTime.now()));
    User buyer = new User();
    buyer.setId(1L);
    rating.setBuyer(buyer);
    User seller = new User();
    seller.setId(2L);
    rating.setSeller(seller);
    Item item = new Item();
    item.setId(10L);
    rating.setItem(item);

    // Simulate jdbcTemplate.update for insert
    doAnswer(invocation -> {
      KeyHolder keyHolder = invocation.getArgument(1);
      Map<String, Object> keyMap = new HashMap<>();
      keyMap.put("GENERATED_KEY", 100L);
      ((GeneratedKeyHolder) keyHolder).getKeyList().add(keyMap);
      return 1;
    }).when(jdbcTemplate).update(any(), any(KeyHolder.class));

    Rating saved = repository.save(rating);
    assertNotNull(saved.getId());
    assertEquals(100L, saved.getId());
  }

  @Test
  public void testSave_UpdateExistingRating_Success() throws Exception {
    // Prepare an existing Rating (id is not null)
    Rating rating = new Rating();
    rating.setId(50L);
    rating.setScore(3);
    rating.setComment("Average");
    rating.setRatingDate(Timestamp.valueOf(LocalDateTime.now()));
    User buyer = new User();
    buyer.setId(1L);
    rating.setBuyer(buyer);
    User seller = new User();
    seller.setId(2L);
    rating.setSeller(seller);
    Item item = new Item();
    item.setId(10L);
    rating.setItem(item);

    // Simulate successful update (rowsAffected > 0)
    when(jdbcTemplate.update(eq("UPDATE ratings SET score = ?, comment = ?, rating_date = ? WHERE id = ?"),
            eq(rating.getScore()), eq(rating.getComment()), eq(rating.getRatingDate()), eq(rating.getId())))
            .thenReturn(1);

    Rating updated = repository.save(rating);
    assertEquals(50L, updated.getId());
  }

  @Test
  public void testSave_InvalidParameter_NullRating() {
    IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> repository.save(null));
    assertEquals("Rating cannot be null", ex.getMessage());
  }

  @Test
  public void testSave_InvalidParameter_MissingBuyer() {
    Rating rating = new Rating();
    rating.setScore(5);
    rating.setComment("Excellent");
    // buyer is missing
    User seller = new User();
    seller.setId(2L);
    rating.setSeller(seller);
    Item item = new Item();
    item.setId(10L);
    rating.setItem(item);

    IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> repository.save(rating));
    assertEquals("Rating must have valid buyer, seller and item", ex.getMessage());
  }

  @Test
  public void testSave_Exception_DuringCreate() {
    // Simulate exception during creation (when rating.getId() is null)
    Rating rating = new Rating();
    rating.setScore(4);
    rating.setComment("Ok");
    rating.setRatingDate(Timestamp.valueOf(LocalDateTime.now()));
    User buyer = new User();
    buyer.setId(1L);
    rating.setBuyer(buyer);
    User seller = new User();
    seller.setId(2L);
    rating.setSeller(seller);
    Item item = new Item();
    item.setId(10L);
    rating.setItem(item);

    when(jdbcTemplate.update(any(), any(KeyHolder.class))).thenThrow(new RuntimeException("Insert failed"));
    RepositoryException ex = assertThrows(RepositoryException.class, () -> repository.save(rating));
    assertTrue(ex.getMessage().contains("Insert failed"));
  }

  @Test
  public void testSave_Exception_DuringUpdate() {
    // Simulate exception during update (rating.getId() is not null)
    Rating rating = new Rating();
    rating.setId(50L);
    rating.setScore(3);
    rating.setComment("Average");
    rating.setRatingDate(Timestamp.valueOf(LocalDateTime.now()));
    User buyer = new User();
    buyer.setId(1L);
    rating.setBuyer(buyer);
    User seller = new User();
    seller.setId(2L);
    rating.setSeller(seller);
    Item item = new Item();
    item.setId(10L);
    rating.setItem(item);

    when(jdbcTemplate.update(eq("UPDATE ratings SET score = ?, comment = ?, rating_date = ? WHERE id = ?"),
            eq(rating.getScore()), eq(rating.getComment()), eq(rating.getRatingDate()), eq(rating.getId())))
            .thenThrow(new RuntimeException("Update failed"));
    RepositoryException ex = assertThrows(RepositoryException.class, () -> repository.save(rating));
    assertTrue(ex.getMessage().contains("Update failed"));
  }

  // =======================================================
  // Test createPreparedStatementForInsert indirectly via createNewRating
  // =======================================================

  @Test
  public void testCreatePreparedStatementForInsert() throws Exception {
    Rating rating = new Rating();
    rating.setScore(5);
    rating.setComment("Nice");
    Timestamp ts = Timestamp.valueOf(LocalDateTime.now());
    rating.setRatingDate(ts);
    User buyer = new User();
    buyer.setId(1L);
    rating.setBuyer(buyer);
    User seller = new User();
    seller.setId(2L);
    rating.setSeller(seller);
    Item item = new Item();
    item.setId(10L);
    rating.setItem(item);

    Connection mockConnection = mock(Connection.class);
    PreparedStatement psMock = mock(PreparedStatement.class);
    when(mockConnection.prepareStatement(anyString(), anyInt())).thenReturn(psMock);

    // Access the private method createPreparedStatementForInsert
    java.lang.reflect.Method method = RatingRepository.class.getDeclaredMethod("createPreparedStatementForInsert", Connection.class, Rating.class);
    method.setAccessible(true);
    PreparedStatement ps = (PreparedStatement) method.invoke(repository, mockConnection, rating);
    assertNotNull(ps);
    verify(mockConnection).prepareStatement(eq("INSERT INTO ratings (score, comment, rating_date, buyer_id, seller_id, item_id) VALUES (?, ?, ?, ?, ?, ?)"), eq(Statement.RETURN_GENERATED_KEYS));
    verify(ps).setInt(eq(1), eq(rating.getScore()));
    verify(ps).setString(eq(2), eq(rating.getComment()));
    verify(ps).setTimestamp(eq(3), eq(rating.getRatingDate()));
    verify(ps).setLong(eq(4), eq(rating.getBuyer().getId()));
    verify(ps).setLong(eq(5), eq(rating.getSeller().getId()));
    verify(ps).setLong(eq(6), eq(rating.getItem().getId()));
  }

  // =======================================================
  // Test updateExistingRating indirectly via save()
  // =======================================================

  @Test
  public void testUpdateExistingRating_NotFound() throws RepositoryException {
    Rating rating = new Rating();
    rating.setId(55L);
    rating.setScore(2);
    rating.setComment("Bad");
    rating.setRatingDate(Timestamp.valueOf(LocalDateTime.now()));
    User buyer = new User();
    buyer.setId(1L);
    rating.setBuyer(buyer);
    User seller = new User();
    seller.setId(2L);
    rating.setSeller(seller);
    Item item = new Item();
    item.setId(20L);
    rating.setItem(item);

    // Simulate update returning 0 rows
    when(jdbcTemplate.update(eq("UPDATE ratings SET score = ?, comment = ?, rating_date = ? WHERE id = ?"),
            eq(rating.getScore()), eq(rating.getComment()), eq(rating.getRatingDate()), eq(rating.getId())))
            .thenReturn(0);

    Rating updated = repository.save(rating);
    assertEquals(55L, updated.getId());
  }

  // =======================================================
  // Test ratingRowMapper (private field) via reflection
  // =======================================================


  @Test
  public void testRatingRowMapper_WithoutBuyerUsername() throws Exception {
    Field field = RatingRepository.class.getDeclaredField("ratingRowMapper");
    field.setAccessible(true);
    @SuppressWarnings("unchecked")
    RowMapper<Rating> mapper = (RowMapper<Rating>) field.get(repository);

    ResultSet rs = mock(ResultSet.class);
    ResultSetMetaData meta = mock(ResultSetMetaData.class);
    when(rs.getMetaData()).thenReturn(meta);
    // Simulate meta data without buyer_username column
    when(meta.getColumnCount()).thenReturn(1);
    when(meta.getColumnName(anyInt())).thenReturn("id");

    when(rs.getLong("id")).thenReturn(11L);
    when(rs.getInt("score")).thenReturn(5);
    when(rs.getString("comment")).thenReturn("Excellent");
    Timestamp ts = Timestamp.valueOf(LocalDateTime.now());
    when(rs.getTimestamp("rating_date")).thenReturn(ts);
    when(rs.getLong("buyer_id")).thenReturn(3L);
    // buyer_username is not available; so getString("buyer_username") will not be called.
    when(rs.getLong("seller_id")).thenReturn(4L);
    when(rs.getLong("item_id")).thenReturn(30L);

    Rating rating = mapper.mapRow(rs, 0);
    assertEquals(11L, rating.getId());
    assertEquals(5, rating.getScore());
    assertEquals("Excellent", rating.getComment());
    assertEquals(ts, rating.getRatingDate());
    assertEquals(3L, rating.getBuyer().getId());
    assertNull(rating.getBuyer().getUsername());
    assertEquals(4L, rating.getSeller().getId());
    assertEquals(30L, rating.getItem().getId());
  }

  // =======================================================
  // Test findBySellerId
  // =======================================================

  @Test
  public void testFindBySellerId_Success() throws Exception {
    Long sellerId = 2L;
    List<Rating> ratings = new ArrayList<>();
    Rating r = new Rating();
    r.setId(100L);
    ratings.add(r);
    when(jdbcTemplate.query(eq("SELECT r.*, u.username as buyer_username FROM ratings r " +
                    "JOIN users u ON r.buyer_id = u.id " +
                    "WHERE r.seller_id = ? ORDER BY r.rating_date DESC"),
            any(RowMapper.class), eq(sellerId))).thenReturn(ratings);
    List<Rating> result = repository.findBySellerId(sellerId);
    assertEquals(ratings, result);
  }

  @Test
  public void testFindBySellerId_NullSellerId() {
    IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> repository.findBySellerId(null));
    assertEquals("Seller ID cannot be null", ex.getMessage());
  }

  @Test
  public void testFindBySellerId_Exception() {
    Long sellerId = 2L;
    when(jdbcTemplate.query(eq("SELECT r.*, u.username as buyer_username FROM ratings r " +
                    "JOIN users u ON r.buyer_id = u.id " +
                    "WHERE r.seller_id = ? ORDER BY r.rating_date DESC"),
            any(RowMapper.class), eq(sellerId))).thenThrow(new RuntimeException("Query failed"));
    RepositoryException ex = assertThrows(RepositoryException.class, () -> repository.findBySellerId(sellerId));
    assertTrue(ex.getMessage().contains("Query failed"));
  }

  // =======================================================
  // Test getAverageRatingForSeller
  // =======================================================

  @Test
  public void testGetAverageRatingForSeller_Success() throws Exception {
    Long sellerId = 2L;
    when(jdbcTemplate.queryForObject(eq("SELECT AVG(score) FROM ratings WHERE seller_id = ?"),
            eq(Double.class), eq(sellerId))).thenReturn(4.5);
    Double avg = repository.getAverageRatingForSeller(sellerId);
    assertEquals(4.5, avg);
  }

  @Test
  public void testGetAverageRatingForSeller_NullSellerId() {
    IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> repository.getAverageRatingForSeller(null));
    assertEquals("Seller ID cannot be null", ex.getMessage());
  }

  @Test
  public void testGetAverageRatingForSeller_Exception() {
    Long sellerId = 2L;
    when(jdbcTemplate.queryForObject(eq("SELECT AVG(score) FROM ratings WHERE seller_id = ?"),
            eq(Double.class), eq(sellerId))).thenThrow(new RuntimeException("Avg error"));
    RepositoryException ex = assertThrows(RepositoryException.class, () -> repository.getAverageRatingForSeller(sellerId));
    assertTrue(ex.getMessage().contains("Avg error"));
  }

  // =======================================================
  // Test getCountOfRatingsForSeller
  // =======================================================

  @Test
  public void testGetCountOfRatingsForSeller_Success() throws Exception {
    Long sellerId = 2L;
    when(jdbcTemplate.queryForObject(eq("SELECT COUNT(*) FROM ratings WHERE seller_id = ?"),
            eq(Long.class), eq(sellerId))).thenReturn(10L);
    Long count = repository.getCountOfRatingsForSeller(sellerId);
    assertEquals(10L, count);
  }

  @Test
  public void testGetCountOfRatingsForSeller_NullSellerId() {
    IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> repository.getCountOfRatingsForSeller(null));
    assertEquals("Seller ID cannot be null", ex.getMessage());
  }

  @Test
  public void testGetCountOfRatingsForSeller_Exception() {
    Long sellerId = 2L;
    when(jdbcTemplate.queryForObject(eq("SELECT COUNT(*) FROM ratings WHERE seller_id = ?"),
            eq(Long.class), eq(sellerId))).thenThrow(new RuntimeException("Count error"));
    RepositoryException ex = assertThrows(RepositoryException.class, () -> repository.getCountOfRatingsForSeller(sellerId));
    assertTrue(ex.getMessage().contains("Count error"));
  }

  // =======================================================
  // Test findByBuyerIdAndSellerIdAndItemId
  // =======================================================

  @Test
  public void testFindByBuyerIdAndSellerIdAndItemId_Success() throws Exception {
    Long buyerId = 1L;
    Long sellerId = 2L;
    Long itemId = 10L;
    Rating rating = new Rating();
    rating.setId(100L);
    when(jdbcTemplate.queryForObject(eq("SELECT * FROM ratings WHERE buyer_id = ? AND seller_id = ? AND item_id = ?"),
            any(RowMapper.class), eq(buyerId), eq(sellerId), eq(itemId)))
            .thenReturn(rating);
    Optional<Rating> result = repository.findByBuyerIdAndSellerIdAndItemId(buyerId, sellerId, itemId);
    assertTrue(result.isPresent());
    assertEquals(100L, result.get().getId());
  }

  @Test
  public void testFindByBuyerIdAndSellerIdAndItemId_NullParameter() {
    IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> repository.findByBuyerIdAndSellerIdAndItemId(null, 2L, 10L));
    assertEquals("Buyer ID, Seller ID, and Item ID must not be null", ex.getMessage());
  }

  @Test
  public void testFindByBuyerIdAndSellerIdAndItemId_EmptyResult() throws RepositoryException {
    Long buyerId = 1L;
    Long sellerId = 2L;
    Long itemId = 10L;
    when(jdbcTemplate.queryForObject(eq("SELECT * FROM ratings WHERE buyer_id = ? AND seller_id = ? AND item_id = ?"),
            any(RowMapper.class), eq(buyerId), eq(sellerId), eq(itemId)))
            .thenThrow(new EmptyResultDataAccessException(1));
    Optional<Rating> result = repository.findByBuyerIdAndSellerIdAndItemId(buyerId, sellerId, itemId);
    assertFalse(result.isPresent());
  }

  @Test
  public void testFindByBuyerIdAndSellerIdAndItemId_Exception() {
    Long buyerId = 1L;
    Long sellerId = 2L;
    Long itemId = 10L;
    when(jdbcTemplate.queryForObject(eq("SELECT * FROM ratings WHERE buyer_id = ? AND seller_id = ? AND item_id = ?"),
            any(RowMapper.class), eq(buyerId), eq(sellerId), eq(itemId)))
            .thenThrow(new RuntimeException("Query error"));
    RepositoryException ex = assertThrows(RepositoryException.class, () -> repository.findByBuyerIdAndSellerIdAndItemId(buyerId, sellerId, itemId));
    assertTrue(ex.getMessage().contains("Query error"));
  }

  // =======================================================
  // Test getRatingsByBuyer
  // =======================================================

  @Test
  public void testGetRatingsByBuyer_Success() throws Exception {
    Long buyerId = 1L;
    List<Rating> ratings = new ArrayList<>();
    Rating r = new Rating();
    r.setId(200L);
    ratings.add(r);
    when(jdbcTemplate.query(eq("SELECT * FROM ratings WHERE buyer_id = ? ORDER BY rating_date DESC"),
            any(RowMapper.class), eq(buyerId))).thenReturn(ratings);
    List<Rating> result = repository.getRatingsByBuyer(buyerId);
    assertEquals(ratings, result);
  }

  @Test
  public void testGetRatingsByBuyer_NullBuyerId() {
    IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> repository.getRatingsByBuyer(null));
    assertEquals("Buyer ID cannot be null", ex.getMessage());
  }

  @Test
  public void testGetRatingsByBuyer_Exception() {
    Long buyerId = 1L;
    when(jdbcTemplate.query(eq("SELECT * FROM ratings WHERE buyer_id = ? ORDER BY rating_date DESC"),
            any(RowMapper.class), eq(buyerId))).thenThrow(new RuntimeException("Query error"));
    RepositoryException ex = assertThrows(RepositoryException.class, () -> repository.getRatingsByBuyer(buyerId));
    assertTrue(ex.getMessage().contains("Query error"));
  }

  // =======================================================
  // Test getRatingById
  // =======================================================

  @Test
  public void testGetRatingById_Success() throws Exception {
    Long ratingId = 300L;
    Rating rating = new Rating();
    rating.setId(ratingId);
    when(jdbcTemplate.queryForObject(eq("SELECT * FROM ratings WHERE id = ?"),
            any(RowMapper.class), eq(ratingId))).thenReturn(rating);
    Optional<Rating> result = repository.getRatingById(ratingId);
    assertTrue(result.isPresent());
    assertEquals(ratingId, result.get().getId());
  }

  @Test
  public void testGetRatingById_NullRatingId() {
    IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> repository.getRatingById(null));
    assertEquals("Rating ID cannot be null", ex.getMessage());
  }

  @Test
  public void testGetRatingById_EmptyResult() throws RepositoryException {
    Long ratingId = 300L;
    when(jdbcTemplate.queryForObject(eq("SELECT * FROM ratings WHERE id = ?"),
            any(RowMapper.class), eq(ratingId))).thenThrow(new EmptyResultDataAccessException(1));
    Optional<Rating> result = repository.getRatingById(ratingId);
    assertFalse(result.isPresent());
  }

  @Test
  public void testGetRatingById_Exception() {
    Long ratingId = 300L;
    when(jdbcTemplate.queryForObject(eq("SELECT * FROM ratings WHERE id = ?"),
            any(RowMapper.class), eq(ratingId))).thenThrow(new RuntimeException("Query error"));
    RepositoryException ex = assertThrows(RepositoryException.class, () -> repository.getRatingById(ratingId));
    assertTrue(ex.getMessage().contains("Query error"));
  }

  // =======================================================
  // Test getSellerRatingDistribution
  // =======================================================

  @Test
  public void testGetSellerRatingDistribution_Success() throws Exception {
    Long sellerId = 2L;
    Map<Integer, Integer> expected = new HashMap<>();
    for (int i = 1; i <= 5; i++) {
      expected.put(i, 0);
    }
    // Simulate result: for example, score 3 appears 5 times.
    List<Map<String, Object>> list = new ArrayList<>();
    Map<String, Object> row = new HashMap<>();
    row.put("score", 3);
    row.put("count", 5);
    list.add(row);
    when(jdbcTemplate.queryForList(eq("SELECT score, COUNT(*) as count FROM ratings WHERE seller_id = ? GROUP BY score ORDER BY score"),
            eq(sellerId))).thenReturn(list);
    Map<Integer, Integer> distribution = repository.getSellerRatingDistribution(sellerId);
    assertEquals(5, distribution.get(3));
    for (int i = 1; i <= 5; i++) {
      if (i != 3) {
        assertEquals(0, distribution.get(i));
      }
    }
  }

  @Test
  public void testGetSellerRatingDistribution_NullSellerId() {
    IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> repository.getSellerRatingDistribution(null));
    assertEquals("Seller ID cannot be null", ex.getMessage());
  }

  @Test
  public void testGetSellerRatingDistribution_Exception() {
    Long sellerId = 2L;
    when(jdbcTemplate.queryForList(eq("SELECT score, COUNT(*) as count FROM ratings WHERE seller_id = ? GROUP BY score ORDER BY score"),
            eq(sellerId))).thenThrow(new RuntimeException("Distribution error"));
    RepositoryException ex = assertThrows(RepositoryException.class, () -> repository.getSellerRatingDistribution(sellerId));
    assertTrue(ex.getMessage().contains("Distribution error"));
  }

  // =======================================================
  // Test canUserRateSeller
  // =======================================================

  @Test
  public void testCanUserRateSeller_SuccessTrue() throws Exception {
    Long buyerId = 1L;
    Long sellerId = 2L;
    Long itemId = 10L;
    when(jdbcTemplate.queryForObject(eq("SELECT COUNT(*) > 0 FROM items WHERE id = ? AND buyer_id = ? AND seller_id = ? AND status = 'SOLD'"),
            eq(Boolean.class), eq(itemId), eq(buyerId), eq(sellerId))).thenReturn(true);
    boolean canRate = repository.canUserRateSeller(buyerId, sellerId, itemId);
    assertTrue(canRate);
  }

  @Test
  public void testCanUserRateSeller_SuccessFalse() throws Exception {
    Long buyerId = 1L;
    Long sellerId = 2L;
    Long itemId = 10L;
    when(jdbcTemplate.queryForObject(eq("SELECT COUNT(*) > 0 FROM items WHERE id = ? AND buyer_id = ? AND seller_id = ? AND status = 'SOLD'"),
            eq(Boolean.class), eq(itemId), eq(buyerId), eq(sellerId))).thenReturn(false);
    boolean canRate = repository.canUserRateSeller(buyerId, sellerId, itemId);
    assertFalse(canRate);
  }

  @Test
  public void testCanUserRateSeller_NullParameter() {
    IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> repository.canUserRateSeller(null, 2L, 10L));
    assertEquals("Buyer ID, Seller ID, and Item ID must not be null", ex.getMessage());
  }

  @Test
  public void testCanUserRateSeller_Exception() {
    Long buyerId = 1L;
    Long sellerId = 2L;
    Long itemId = 10L;
    when(jdbcTemplate.queryForObject(eq("SELECT COUNT(*) > 0 FROM items WHERE id = ? AND buyer_id = ? AND seller_id = ? AND status = 'SOLD'"),
            eq(Boolean.class), eq(itemId), eq(buyerId), eq(sellerId))).thenThrow(new RuntimeException("Check error"));
    RepositoryException ex = assertThrows(RepositoryException.class, () -> repository.canUserRateSeller(buyerId, sellerId, itemId));
    assertTrue(ex.getMessage().contains("Check error"));
  }
}
