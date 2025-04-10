package no.ntnu.aganBackend.persistence.repository.content.image;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import java.lang.reflect.Field;
import java.sql.ResultSet;
import java.util.Collections;
import java.util.LinkedList;
import java.util.List;

import no.ntnu.aganBackend.model.entity.content.Image;
import no.ntnu.aganBackend.model.entity.item.Item;
import no.ntnu.aganBackend.persistence.exceptions.NotFoundException;
import no.ntnu.aganBackend.persistence.repository.item.ItemRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.PreparedStatementCreator;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;

@ExtendWith(MockitoExtension.class)
public class ImageRepositoryTest {

  @Mock
  private JdbcTemplate template;  // Spring’s JdbcTemplate

  @Mock
  private ItemRepository itemRepository;

  @InjectMocks
  private ImageRepository imageRepository;

  @Nested
  @DisplayName("Query Operations")
  class QueryOperations {

    @Test
    @DisplayName("findAll: should return all images with non-null item IDs")
    public void testFindAll() {
      List<Image> images = new LinkedList<>();
      Image image = new Image();
      image.setId(1L);
      images.add(image);

      when(template.query(eq("SELECT * FROM images WHERE item_id is not null"), any(RowMapper.class)))
              .thenReturn(images);

      List<Image> result = imageRepository.findAll();
      assertEquals(images, result);
    }

    @Test
    @DisplayName("findAllByItemId: should return images for a given item ID")
    public void testFindAllByItemId() {
      Long itemId = 10L;
      List<Image> images = new LinkedList<>();
      Image image = new Image();
      image.setId(2L);
      images.add(image);

      when(template.query(eq("SELECT * FROM images WHERE item_id = ?"), any(RowMapper.class), eq(itemId)))
              .thenReturn(images);

      List<Image> result = imageRepository.findAllByItemId(itemId);
      assertEquals(images, result);
    }

    @Test
    @DisplayName("findPrimaryImageByItemId: should return null when no primary image is found")
    public void testFindPrimaryImageByItemId_NoResults() {
      Long itemId = 10L;
      List<Image> images = new LinkedList<>();

      when(template.query(eq("SELECT * FROM images WHERE item_id = ? AND is_primary = true LIMIT 1"),
              any(RowMapper.class), eq(itemId)))
              .thenReturn(images);

      Image result = imageRepository.findPrimaryImageByItemId(itemId);
      assertNull(result);
    }

    @Test
    @DisplayName("findPrimaryImageByItemId: should return the primary image if it exists")
    public void testFindPrimaryImageByItemId_Found() {
      Long itemId = 10L;
      LinkedList<Image> images = new LinkedList<>();
      Image image = new Image();
      image.setId(3L);
      images.add(image);

      when(template.query(eq("SELECT * FROM images WHERE item_id = ? AND is_primary = true LIMIT 1"),
              any(RowMapper.class), eq(itemId)))
              .thenReturn(images);

      Image result = imageRepository.findPrimaryImageByItemId(itemId);
      assertEquals(image, result);
    }

    @Test
    @DisplayName("findFirstImageByItemId: should return null when no image is found")
    public void testFindFirstImageByItemId_NoResults() {
      Long itemId = 20L;
      List<Image> images = new LinkedList<>();

      when(template.query(eq("SELECT * FROM images WHERE item_id = ? LIMIT 1"), any(RowMapper.class), eq(itemId)))
              .thenReturn(images);

      Image result = imageRepository.findFirstImageByItemId(itemId);
      assertNull(result);
    }

    @Test
    @DisplayName("findFirstImageByItemId: should return the first image if found")
    public void testFindFirstImageByItemId_Found() {
      Long itemId = 20L;
      LinkedList<Image> images = new LinkedList<>();
      Image image = new Image();
      image.setId(4L);
      images.add(image);

      when(template.query(eq("SELECT * FROM images WHERE item_id = ? LIMIT 1"), any(RowMapper.class), eq(itemId)))
              .thenReturn(images);

      Image result = imageRepository.findFirstImageByItemId(itemId);
      assertEquals(image, result);
    }

    @Test
    @DisplayName("findById: should return null when the image is not found")
    public void testFindById_NoResult() {
      Long imageId = 5L;
      List<Image> images = new LinkedList<>();

      when(template.query(eq("SELECT * FROM images WHERE id = ?"), any(RowMapper.class), eq(imageId)))
              .thenReturn(images);

      Image result = imageRepository.findById(imageId);
      assertNull(result);
    }

    @Test
    @DisplayName("findById: should return the image when it is found")
    public void testFindById_Found() {
      Long imageId = 5L;
      LinkedList<Image> images = new LinkedList<>();
      Image image = new Image();
      image.setId(imageId);
      images.add(image);

      when(template.query(eq("SELECT * FROM images WHERE id = ?"), any(RowMapper.class), eq(imageId)))
              .thenReturn(images);

      Image result = imageRepository.findById(imageId);
      assertEquals(image, result);
    }
  }

  @Nested
  @DisplayName("Save Operations")
  class SaveOperations {

    @Test
    @DisplayName("Save: should successfully save a non-primary image and return the generated ID")
    public void testSave_NonPrimarySuccess() {
      Image image = new Image();
      image.setFilename("test.png");
      image.setFileType("png");
      image.setSize(123L);
      image.setData(new byte[]{1, 2, 3});
      image.setPrimary(false);

      Item dummyItem = mock(Item.class);
      when(dummyItem.getId()).thenReturn(100L);
      image.setItem(dummyItem);

      ArgumentCaptor<PreparedStatementCreator> pscCaptor =
              ArgumentCaptor.forClass(PreparedStatementCreator.class);

      doAnswer(invocation -> {
        KeyHolder keyHolder = invocation.getArgument(1);
        ((GeneratedKeyHolder) keyHolder)
                .getKeyList().add(Collections.singletonMap("GENERATED_KEY", 10L));
        return 1;
      }).when(template).update(pscCaptor.capture(), any(KeyHolder.class));

      Long id = imageRepository.save(image);
      assertEquals(10L, id);
    }

    @Test
    @DisplayName("Save: should successfully save a primary image, clear other primary flags, and return the generated ID")
    public void testSave_PrimarySuccess() {
      Image image = new Image();
      image.setFilename("primary.png");
      image.setFileType("png");
      image.setSize(456L);
      image.setData(new byte[]{4, 5, 6});
      image.setPrimary(true);

      Item dummyItem = mock(Item.class);
      when(dummyItem.getId()).thenReturn(200L);
      image.setItem(dummyItem);

      ArgumentCaptor<PreparedStatementCreator> pscCaptor =
              ArgumentCaptor.forClass(PreparedStatementCreator.class);

      doAnswer(invocation -> {
        KeyHolder keyHolder = invocation.getArgument(1);
        ((GeneratedKeyHolder) keyHolder)
                .getKeyList().add(Collections.singletonMap("GENERATED_KEY", 20L));
        return 1;
      }).when(template).update(pscCaptor.capture(), any(KeyHolder.class));

      when(template.update("UPDATE images SET is_primary = false WHERE id != ? AND item_id = ?",
              20L, 200L)).thenReturn(1);

      Long id = imageRepository.save(image);
      assertEquals(20L, id);
    }

    @Test
    @DisplayName("Save: should return null when saving the image fails with an exception")
    public void testSave_Exception() {
      Image image = new Image();
      image.setFilename("fail.png");
      image.setFileType("png");
      image.setSize(789L);
      image.setData(new byte[]{7, 8, 9});
      image.setPrimary(false);

      Item dummyItem = mock(Item.class);
      when(dummyItem.getId()).thenReturn(300L);
      image.setItem(dummyItem);

      when(template.update(any(PreparedStatementCreator.class), any(KeyHolder.class)))
              .thenThrow(new RuntimeException("Save failed"));

      Long id = imageRepository.save(image);
      assertNull(id);
    }
  }

  @Nested
  @DisplayName("Set Image As Primary")
  class SetImageAsPrimaryTests {

    @Test
    @DisplayName("setImageAsPrimary: should successfully update the image as primary")
    public void testSetImageAsPrimary_Success() {
      Long imageId = 10L;
      Long itemId = 100L;

      when(template.update("UPDATE images SET is_primary = false WHERE item_id = ?", itemId))
              .thenReturn(1);
      when(template.update("UPDATE images SET is_primary = true WHERE id = ? AND item_id = ?",
              imageId, itemId)).thenReturn(1);

      boolean result = imageRepository.setImageAsPrimary(imageId, itemId);
      assertTrue(result);
    }

    @Test
    @DisplayName("setImageAsPrimary: should return false when an update exception occurs")
    public void testSetImageAsPrimary_Exception() {
      Long imageId = 10L;
      Long itemId = 100L;

      when(template.update("UPDATE images SET is_primary = false WHERE item_id = ?", itemId))
              .thenThrow(new RuntimeException("Update error"));

      boolean result = imageRepository.setImageAsPrimary(imageId, itemId);
      assertFalse(result);
    }
  }

  @Nested
  @DisplayName("Delete Item Image Operations")
  class DeleteItemImageOperations {

    @Test
    @DisplayName("deleteItemImageById: should return null when the image is not found")
    public void testDeleteItemImageById_ImageNotFound() {
      Long imageId = 50L;
      when(template.query(eq("SELECT * FROM images WHERE id = ?"), any(RowMapper.class), eq(imageId)))
              .thenReturn(new LinkedList<>());

      Long result = imageRepository.deleteItemImageById(imageId);
      assertNull(result);
    }

    @Test
    @DisplayName("deleteItemImageById: should successfully delete a non-primary image and return its ID")
    public void testDeleteItemImageById_NonPrimary() {
      Long imageId = 51L;
      LinkedList<Image> list = new LinkedList<>();
      Image image = new Image();
      image.setId(imageId);
      image.setPrimary(false);
      list.add(image);

      when(template.query(eq("SELECT * FROM images WHERE id = ?"), any(RowMapper.class), eq(imageId)))
              .thenReturn(list);
      when(template.update("DELETE FROM images WHERE id = ?", imageId))
              .thenReturn(1);

      Long result = imageRepository.deleteItemImageById(imageId);
      assertEquals(imageId, result);
    }

    @Test
    @DisplayName("deleteItemImageById: should delete a primary image, set a new primary, and return its ID")
    public void testDeleteItemImageById_PrimaryWithNewImage() {
      Long imageId = 52L;
      Long itemId = 200L;
      LinkedList<Image> list = new LinkedList<>();
      Image image = new Image();
      image.setId(imageId);
      image.setPrimary(true);

      Item dummyItem = mock(Item.class);
      when(dummyItem.getId()).thenReturn(itemId);
      image.setItem(dummyItem);
      list.add(image);

      when(template.query(eq("SELECT * FROM images WHERE id = ?"), any(RowMapper.class), eq(imageId)))
              .thenReturn(list);
      when(template.update(eq("DELETE FROM images WHERE id = ?"), eq(imageId)))
              .thenReturn(1);

      LinkedList<Image> firstImageList = new LinkedList<>();
      Image newPrimary = new Image();
      newPrimary.setId(53L);
      firstImageList.add(newPrimary);
      when(template.query(eq("SELECT * FROM images WHERE item_id = ? LIMIT 1"), any(RowMapper.class), eq(itemId)))
              .thenReturn(firstImageList);
      when(template.update(eq("UPDATE images SET is_primary = false WHERE item_id = ?"), eq(itemId)))
              .thenReturn(1);
      when(template.update(eq("UPDATE images SET is_primary = true WHERE id = ? AND item_id = ?"),
              eq(newPrimary.getId()), eq(itemId))).thenReturn(1);

      Long result = imageRepository.deleteItemImageById(imageId);
      assertEquals(imageId, result);
    }

    @Test
    @DisplayName("deleteItemImageById: should return null when deletion fails with an exception")
    public void testDeleteItemImageById_Exception() {
      Long imageId = 60L;
      LinkedList<Image> list = new LinkedList<>();
      Image image = new Image();
      image.setId(imageId);
      image.setPrimary(false);
      list.add(image);

      when(template.query(eq("SELECT * FROM images WHERE id = ?"), any(RowMapper.class), eq(imageId)))
              .thenReturn(list);
      when(template.update(eq("DELETE FROM images WHERE id = ?"), eq(imageId)))
              .thenThrow(new RuntimeException("Deletion error"));

      Long result = imageRepository.deleteItemImageById(imageId);
      assertNull(result);
    }
  }

  @Nested
  @DisplayName("Image Row Mapper")
  class ImageRowMapperTests {

    @Test
    @DisplayName("imageRowMapper: should correctly map a ResultSet row to an Image entity")
    public void testImageRowMapper() throws Exception {
      Field field = ImageRepository.class.getDeclaredField("imageRowMapper");
      field.setAccessible(true);
      @SuppressWarnings("unchecked")
      RowMapper<Image> mapper = (RowMapper<Image>) field.get(imageRepository);

      ResultSet rs = mock(ResultSet.class);
      when(rs.getLong("id")).thenReturn(10L);
      when(rs.getString("filename")).thenReturn("image.jpg");
      when(rs.getString("file_type")).thenReturn("jpg");
      when(rs.getLong("size")).thenReturn(1024L);
      byte[] data = new byte[]{1, 2, 3};
      when(rs.getBytes("data")).thenReturn(data);
      when(rs.getBoolean("is_primary")).thenReturn(true);
      when(rs.getLong("item_id")).thenReturn(50L);

      Item dummyItem = mock(Item.class);
      when(itemRepository.getItemById(50L)).thenReturn(dummyItem);

      Image image = mapper.mapRow(rs, 0);
      assertEquals(10L, image.getId());
      assertEquals("image.jpg", image.getFilename());
      assertEquals("jpg", image.getFileType());
      assertEquals(1024L, image.getSize());
      assertArrayEquals(data, image.getData());
      assertTrue(image.isPrimary());
      assertEquals(dummyItem, image.getItem());
    }

    @Test
    @DisplayName("imageRowMapper: should throw RuntimeException with NotFoundException as cause when item not found")
    public void testImageRowMapper_NotFoundException() throws Exception {
      Field field = ImageRepository.class.getDeclaredField("imageRowMapper");
      field.setAccessible(true);
      @SuppressWarnings("unchecked")
      RowMapper<Image> mapper = (RowMapper<Image>) field.get(imageRepository);

      ResultSet rs = mock(ResultSet.class);
      when(rs.getLong("id")).thenReturn(11L);
      when(rs.getString("filename")).thenReturn("img.png");
      when(rs.getString("file_type")).thenReturn("png");
      when(rs.getLong("size")).thenReturn(2048L);
      byte[] data = new byte[]{4, 5, 6};
      when(rs.getBytes("data")).thenReturn(data);
      when(rs.getBoolean("is_primary")).thenReturn(false);
      when(rs.getLong("item_id")).thenReturn(60L);

      when(itemRepository.getItemById(60L)).thenThrow(new NotFoundException("Not found"));

      RuntimeException ex = assertThrows(RuntimeException.class, () -> mapper.mapRow(rs, 0));
      assertNotNull(ex.getCause());
      assertTrue(ex.getCause() instanceof NotFoundException);
    }
  }
}
