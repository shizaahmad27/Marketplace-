package no.ntnu.aganBackend.service.content;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import java.io.IOException;
import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;

import no.ntnu.aganBackend.model.entity.content.Image;
import no.ntnu.aganBackend.persistence.exceptions.NotFoundException;
import no.ntnu.aganBackend.persistence.exceptions.RepositoryException;
import no.ntnu.aganBackend.persistence.repository.content.image.ImageRepository;
import no.ntnu.aganBackend.persistence.repository.item.ItemRepository;
import no.ntnu.aganBackend.persistence.repository.user.UserRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.multipart.MultipartFile;

@ExtendWith(MockitoExtension.class)
@DisplayName("Image Service Tests")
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

  @Nested
  @DisplayName("getAllImages() Tests")
  class GetAllImagesTests {
    @Test
    @DisplayName("Should return all images when successful")
    public void testGetAllImages() {
      List<Image> images = new ArrayList<>();
      images.add(new Image());
      when(imageRepository.findAll()).thenReturn(images);
      List<Image> result = imageService.getAllImages();
      assertEquals(images, result);
    }
  }

  @Nested
  @DisplayName("getAllImagesByItemId() Tests")
  class GetAllImagesByItemIdTests {
    @Test
    @DisplayName("Should return all images for specific item ID")
    public void testGetAllImagesByItemId() {
      Long itemId = 1L;
      List<Image> images = new ArrayList<>();
      images.add(new Image());
      when(imageRepository.findAllByItemId(itemId)).thenReturn(images);
      List<Image> result = imageService.getAllImagesByItemId(itemId);
      assertEquals(images, result);
    }
  }

  @Nested
  @DisplayName("getPrimaryImageForItem() Tests")
  class GetPrimaryImageForItemTests {
    @Nested
    @DisplayName("Positive Tests")
    class PositiveTests {
      @Test
      @DisplayName("Should return primary image when it exists")
      public void testGetPrimaryImageForItem_PrimaryExists() {
        Long itemId = 1L;
        Image primary = new Image();
        primary.setId(100L);
        when(imageRepository.findPrimaryImageByItemId(itemId)).thenReturn(primary);
        Image result = imageService.getPrimaryImageForItem(itemId);
        assertEquals(primary, result);
      }

      @Test
      @DisplayName("Should return first available image when no primary exists")
      public void testGetPrimaryImageForItem_NoPrimaryButImagesExist() {
        Long itemId = 1L;
        when(imageRepository.findPrimaryImageByItemId(itemId)).thenReturn(null);
        LinkedList<Image> images = new LinkedList<>();
        Image image = new Image();
        image.setId(101L);
        images.add(image);
        when(imageRepository.findAllByItemId(itemId)).thenReturn(images);
        Image result = imageService.getPrimaryImageForItem(itemId);
        assertEquals(image, result);
      }
    }

    @Nested
    @DisplayName("Negative Tests")
    class NegativeTests {
      @Test
      @DisplayName("Should return null when no images exist for item")
      public void testGetPrimaryImageForItem_NoImages() {
        Long itemId = 1L;
        when(imageRepository.findPrimaryImageByItemId(itemId)).thenReturn(null);
        when(imageRepository.findAllByItemId(itemId)).thenReturn(new LinkedList<>());
        Image result = imageService.getPrimaryImageForItem(itemId);
        assertNull(result);
      }
    }
  }

  @Nested
  @DisplayName("setImageAsPrimary() Tests")
  class SetImageAsPrimaryTests {
    @Test
    @DisplayName("Should set image as primary when successful")
    public void testSetImageAsPrimary() {
      Long imageId = 1L;
      Long itemId = 2L;
      when(imageRepository.setImageAsPrimary(imageId, itemId)).thenReturn(true);
      boolean result = imageService.setImageAsPrimary(imageId, itemId);
      assertTrue(result);
    }
  }

  @Nested
  @DisplayName("saveImage() Tests")
  class SaveImageTests {
    @Nested
    @DisplayName("Positive Tests")
    class PositiveTests {
      @Test
      @DisplayName("Should save image successfully when valid data provided")
      public void testSaveImage_Success() throws IOException, NotFoundException {
        Long itemId = 1L;
        when(multipartFile.getSize()).thenReturn(5L * 1024 * 1024);
        String filename = "image.jpg";
        String contentType = "image/jpeg";
        byte[] data = new byte[]{1, 2, 3};

        when(multipartFile.getOriginalFilename()).thenReturn(filename);
        when(multipartFile.getContentType()).thenReturn(contentType);
        when(multipartFile.getBytes()).thenReturn(data);

        no.ntnu.aganBackend.model.entity.item.Item dummyItem = new no.ntnu.aganBackend.model.entity.item.Item();
        dummyItem.setId(itemId);
        when(itemRepository.getItemById(itemId)).thenReturn(dummyItem);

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
    }

    @Nested
    @DisplayName("Negative Tests")
    class NegativeTests {
      @Test
      @DisplayName("Should reject files larger than size limit")
      public void testSaveImage_FileTooLarge() throws IOException {
        when(multipartFile.getSize()).thenReturn(11L * 1024 * 1024);
        Image result = imageService.saveImage(multipartFile, 1L, true);
        assertNull(result);
      }

      @Test
      @DisplayName("Should handle IO exceptions when reading file")
      public void testSaveImage_Exception() throws IOException {
        Long itemId = 1L;
        when(multipartFile.getSize()).thenReturn(5L * 1024 * 1024);
        when(multipartFile.getOriginalFilename()).thenReturn("image.jpg");
        when(multipartFile.getContentType()).thenReturn("image/jpeg");
        when(multipartFile.getBytes()).thenThrow(new IOException("File read error"));

        Image result = imageService.saveImage(multipartFile, itemId, false);
        assertNull(result);
      }
    }
  }

  @Nested
  @DisplayName("updateUserProfilePicture() Tests")
  class UpdateUserProfilePictureTests {
    @Nested
    @DisplayName("Positive Tests")
    class PositiveTests {
      @Test
      @DisplayName("Should update profile picture successfully")
      public void testUpdateUserProfilePicture_Success() throws IOException, RepositoryException {
        Long userId = 1L;
        byte[] imageData = new byte[]{4, 5, 6};
        String contentType = "image/png";

        when(multipartFile.getBytes()).thenReturn(imageData);
        when(multipartFile.getContentType()).thenReturn(contentType);
        when(userRepository.updateProfilePictureData(userId, imageData, contentType)).thenReturn(true);

        boolean result = imageService.updateUserProfilePicture(multipartFile, userId);
        assertTrue(result);
      }
    }

    @Nested
    @DisplayName("Negative Tests")
    class NegativeTests {
      @Test
      @DisplayName("Should handle IO exceptions when reading file")
      public void testUpdateUserProfilePicture_IOException() throws IOException {
        Long userId = 1L;
        when(multipartFile.getBytes()).thenThrow(new IOException("Read error"));

        boolean result = imageService.updateUserProfilePicture(multipartFile, userId);
        assertFalse(result);
      }

      @Test
      @DisplayName("Should handle repository exceptions")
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
      @DisplayName("Should handle unexpected exceptions")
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
    }
  }

  @Nested
  @DisplayName("deleteImage() Tests")
  class DeleteImageTests {
    @Nested
    @DisplayName("Positive Tests")
    class PositiveTests {
      @Test
      @DisplayName("Should delete image successfully")
      public void testDeleteImage_Success() {
        Long imageId = 1L;
        when(imageRepository.deleteItemImageById(imageId)).thenReturn(10L);
        boolean result = imageService.deleteImage(imageId);
        assertTrue(result);
      }
    }

    @Nested
    @DisplayName("Negative Tests")
    class NegativeTests {
      @Test
      @DisplayName("Should handle deletion failure")
      public void testDeleteImage_Failure() {
        Long imageId = 1L;
        when(imageRepository.deleteItemImageById(imageId)).thenReturn(null);
        boolean result = imageService.deleteImage(imageId);
        assertFalse(result);
      }
    }
  }
}