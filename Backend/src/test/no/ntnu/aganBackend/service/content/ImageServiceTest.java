package no.ntnu.aganBackend.service.content;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import java.io.IOException;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedList;
import java.util.List;

import no.ntnu.aganBackend.model.entity.content.Image;
import no.ntnu.aganBackend.persistence.exceptions.NotFoundException;
import no.ntnu.aganBackend.persistence.exceptions.RepositoryException;
import no.ntnu.aganBackend.persistence.repository.content.image.ImageRepository;
import no.ntnu.aganBackend.persistence.repository.item.ItemRepository;
import no.ntnu.aganBackend.persistence.repository.user.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.multipart.MultipartFile;

@ExtendWith(MockitoExtension.class)
public class ImageServiceTest {

  @InjectMocks
  private ImageService imageService;

  @Mock
  private ImageRepository imageRepository;

  @Mock
  private ItemRepository itemRepository;

  @Mock
  private UserRepository userRepository;

  @Mock
  private MultipartFile multipartFile;

  // --------------------
  // getAllImages()
  // --------------------
  @Test
  public void testGetAllImages() {
    List<Image> images = new ArrayList<>();
    images.add(new Image());
    when(imageRepository.findAll()).thenReturn(images);
    List<Image> result = imageService.getAllImages();
    assertEquals(images, result);
  }

  // --------------------
  // getAllImagesByItemId(Long)
  // --------------------
  @Test
  public void testGetAllImagesByItemId() {
    Long itemId = 1L;
    List<Image> images = new ArrayList<>();
    images.add(new Image());
    when(imageRepository.findAllByItemId(itemId)).thenReturn(images);
    List<Image> result = imageService.getAllImagesByItemId(itemId);
    assertEquals(images, result);
  }

  // --------------------
  // getPrimaryImageForItem(Long)
  // --------------------
  @Test
  public void testGetPrimaryImageForItem_PrimaryExists() {
    Long itemId = 1L;
    Image primary = new Image();
    primary.setId(100L);
    when(imageRepository.findPrimaryImageByItemId(itemId)).thenReturn(primary);
    Image result = imageService.getPrimaryImageForItem(itemId);
    assertEquals(primary, result);
  }

  @Test
  public void testGetPrimaryImageForItem_NoPrimaryButImagesExist() {
    Long itemId = 1L;
    when(imageRepository.findPrimaryImageByItemId(itemId)).thenReturn(null);
    // Use a LinkedList so that getFirst() returns the first element.
    LinkedList<Image> images = new LinkedList<>();
    Image image = new Image();
    image.setId(101L);
    images.add(image);
    when(imageRepository.findAllByItemId(itemId)).thenReturn(images);
    Image result = imageService.getPrimaryImageForItem(itemId);
    assertEquals(image, result);
  }

  @Test
  public void testGetPrimaryImageForItem_NoImages() {
    Long itemId = 1L;
    when(imageRepository.findPrimaryImageByItemId(itemId)).thenReturn(null);
    when(imageRepository.findAllByItemId(itemId)).thenReturn(new LinkedList<>());
    Image result = imageService.getPrimaryImageForItem(itemId);
    assertNull(result);
  }

  // --------------------
  // setImageAsPrimary(Long, Long)
  // --------------------
  @Test
  public void testSetImageAsPrimary() {
    Long imageId = 1L;
    Long itemId = 2L;
    when(imageRepository.setImageAsPrimary(imageId, itemId)).thenReturn(true);
    boolean result = imageService.setImageAsPrimary(imageId, itemId);
    assertTrue(result);
  }

  // --------------------
  // saveImage(MultipartFile, Long, boolean)
  // --------------------
  @Test
  public void testSaveImage_FileTooLarge() throws IOException {
    // Simulate file size greater than 10MB.
    when(multipartFile.getSize()).thenReturn(11L * 1024 * 1024);
    Image result = imageService.saveImage(multipartFile, 1L, true);
    assertNull(result);
  }

  @Test
  public void testSaveImage_Success() throws IOException, NotFoundException {
    Long itemId = 1L;
    // Set file size within limit.
    when(multipartFile.getSize()).thenReturn(5L * 1024 * 1024);
    String filename = "image.jpg";
    String contentType = "image/jpeg";
    byte[] data = new byte[]{1, 2, 3};

    when(multipartFile.getOriginalFilename()).thenReturn(filename);
    when(multipartFile.getContentType()).thenReturn(contentType);
    when(multipartFile.getBytes()).thenReturn(data);

    // Stub itemRepository.getItemById (assume an Item with id equals itemId).
    no.ntnu.aganBackend.model.entity.item.Item dummyItem = new no.ntnu.aganBackend.model.entity.item.Item();
    dummyItem.setId(itemId);
    when(itemRepository.getItemById(itemId)).thenReturn(dummyItem);

    // Stub imageRepository.save to return a new image ID.
    when(imageRepository.save(any(Image.class))).thenReturn(200L);

    Image result = imageService.saveImage(multipartFile, itemId, true);
    assertNotNull(result);
    assertEquals(200L, result.getId().longValue());
    assertEquals(filename, result.getFilename());
    assertEquals(contentType, result.getFileType());
    assertArrayEquals(data, result.getData());
    assertTrue(result.isPrimary());
    assertEquals(itemId, result.getItem().getId());
  }

  @Test
  public void testSaveImage_Exception() throws IOException {
    Long itemId = 1L;
    // File size within limit.
    when(multipartFile.getSize()).thenReturn(5L * 1024 * 1024);
    when(multipartFile.getOriginalFilename()).thenReturn("image.jpg");
    when(multipartFile.getContentType()).thenReturn("image/jpeg");
    when(multipartFile.getBytes()).thenThrow(new IOException("File read error"));

    Image result = imageService.saveImage(multipartFile, itemId, false);
    assertNull(result);
  }

  // --------------------
  // updateUserProfilePicture(MultipartFile, Long)
  // --------------------
  @Test
  public void testUpdateUserProfilePicture_Success() throws IOException, RepositoryException {
    Long userId = 1L;
    byte[] imageData = new byte[]{4, 5, 6};
    String contentType = "image/png";

    when(multipartFile.getBytes()).thenReturn(imageData);
    when(multipartFile.getContentType()).thenReturn(contentType);
    // Stub userRepository.updateProfilePictureData to return true.
    when(userRepository.updateProfilePictureData(userId, imageData, contentType)).thenReturn(true);

    boolean result = imageService.updateUserProfilePicture(multipartFile, userId);
    assertTrue(result);
  }

  @Test
  public void testUpdateUserProfilePicture_IOException() throws IOException {
    Long userId = 1L;
    when(multipartFile.getBytes()).thenThrow(new IOException("Read error"));

    boolean result = imageService.updateUserProfilePicture(multipartFile, userId);
    assertFalse(result);
  }

  @Test
  public void testUpdateUserProfilePicture_RepositoryException() throws IOException, RepositoryException {
    Long userId = 1L;
    byte[] imageData = new byte[]{7, 8, 9};
    String contentType = "image/gif";
    when(multipartFile.getBytes()).thenReturn(imageData);
    when(multipartFile.getContentType()).thenReturn(contentType);
    when(userRepository.updateProfilePictureData(userId, imageData, contentType))
            .thenThrow(new RepositoryException("Repo error"));
    boolean result = imageService.updateUserProfilePicture(multipartFile, userId);
    assertFalse(result);
  }

  @Test
  public void testUpdateUserProfilePicture_UnexpectedException() throws IOException, RepositoryException {
    Long userId = 1L;
    byte[] imageData = new byte[]{10, 11, 12};
    String contentType = "image/png";
    when(multipartFile.getBytes()).thenReturn(imageData);
    when(multipartFile.getContentType()).thenReturn(contentType);
    when(userRepository.updateProfilePictureData(userId, imageData, contentType))
            .thenThrow(new RuntimeException("Unexpected error"));
    boolean result = imageService.updateUserProfilePicture(multipartFile, userId);
    assertFalse(result);
  }

  // --------------------
  // deleteImage(Long)
  // --------------------
  @Test
  public void testDeleteImage_Success() {
    Long imageId = 1L;
    // If imageRepository.deleteItemImageById returns non-null, deletion is successful.
    when(imageRepository.deleteItemImageById(imageId)).thenReturn(10L);
    boolean result = imageService.deleteImage(imageId);
    assertTrue(result);
  }

  @Test
  public void testDeleteImage_Failure() {
    Long imageId = 1L;
    when(imageRepository.deleteItemImageById(imageId)).thenReturn(null);
    boolean result = imageService.deleteImage(imageId);
    assertFalse(result);
  }
}
