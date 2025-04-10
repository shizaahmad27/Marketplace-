package no.ntnu.aganBackend.service.content;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;
import no.ntnu.aganBackend.model.entity.content.Image;
import no.ntnu.aganBackend.persistence.exceptions.RepositoryException;
import no.ntnu.aganBackend.persistence.repository.content.image.ImageRepository;
import no.ntnu.aganBackend.persistence.repository.item.ItemRepository;
import no.ntnu.aganBackend.persistence.repository.user.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import no.ntnu.aganBackend.model.entity.item.Item;

/**
 * <h3>Image Service</h3>
 * <p>Service class for handling image-related operations. This class provides methods to
 * save, delete, and retrieve images associated with items and users.</p>
 *
 * @see Image
 * @see ImageRepository
 * @see ItemRepository
 * @see UserRepository

 */

@Service
public class ImageService {

  /**
   * Logger for logging messages
   */

  private static final Logger logger = LoggerFactory.getLogger(ImageService.class);

  /**
   * Image repository for accessing image data
   */

  @Autowired
  private ImageRepository imageRepository;

  /**
   * Item repository for accessing item data
   */

  @Autowired
  private ItemRepository itemRepository;

  /**
   * User repository for user-related operations
   */

  @Autowired
  private UserRepository userRepository;

  /**
   * Gets all images.
   *
   * @return the all images
   */
  public List<Image> getAllImages() {
    logger.info("Fetching all images");
    return imageRepository.findAll();
  }

  /**
   * Gets all images by item id.
   *
   * @param itemId the item id
   * @return the all images by item id
   */
  public List<Image> getAllImagesByItemId(Long itemId) {
    logger.info("Fetching all images by item ID: " + itemId);
    return imageRepository.findAllByItemId(itemId);
  }

  /**
   * Gets the primary image for an item
   *
   * @param itemId the item id
   * @return the primary image, or first available image if no primary is set
   */

  // Fix 2: Update ImageService.getPrimaryImageForItem to handle no images case
  public Image getPrimaryImageForItem(Long itemId) {
    logger.info("Fetching primary image for item ID: " + itemId);
    Image primaryImage = imageRepository.findPrimaryImageByItemId(itemId);

    if (primaryImage == null) {
      // Try to get the first available image instead
      List<Image> images = imageRepository.findAllByItemId(itemId);
      if (!images.isEmpty()) {
        return images.getFirst();
      }
      // No images available
      logger.info("No images found for item ID: " + itemId);
    }

    return primaryImage;
  }

  /**
   * Gets the primary image for a list of items
   *
   * @param items the list of items
   * @return the list of primary images
   */

    public List<Image> getPrimaryImagesForItems(List<Item> items) {
      try {
        List<Long> itemIds = items.stream()
            .map(item -> item.getId())
            .collect(Collectors.toList());
        return imageRepository.findPrimaryImagesByItemIds(itemIds);
      } catch (RuntimeException e) {
        logger.error("Error fetching primary images for items: " + e.getMessage());
        return new ArrayList<>();
      }

    }
  /**
   * Set an image as the primary one for an item
   *
   * @param imageId the image id to set as primary
   * @param itemId the item id the image belongs to
   * @return true if successful, false otherwise
   */
  public boolean setImageAsPrimary(Long imageId, Long itemId) {
    logger.info("Setting image " + imageId + " as primary for item " + itemId);
    return imageRepository.setImageAsPrimary(imageId, itemId);
  }

  /**
   * Save image boolean.
   *
   * @param file the item image
   * @param itemId the item id
   * @param isPrimary whether this should be the primary image
   * @return the saved image or null if saving failed
   */
  public Image saveImage(MultipartFile file, Long itemId, boolean isPrimary) throws IOException {
    Image image = new Image();
    logger.info("Saving image...");
    // Not larger than 10MB
    if (file.getSize() > 10 * 1024 * 1024) {
      logger.error("File size too large");
      return null;
    }

    try {
      image.setItem(itemRepository.getItemById(itemId));
      image.setFilename(file.getOriginalFilename());
      image.setFileType(file.getContentType());
      image.setSize(file.getSize());
      image.setData(file.getBytes());
      image.setPrimary(isPrimary);

      Long imageId = imageRepository.save(image);
      if (imageId != null) {
        image.setId(imageId);
        return image;
      }
      return null;
    } catch (Exception e) {
      logger.error("Error saving image", e);
      return null;
    }
  }

  /**
   * Updates a user´s profile picture
   *
   * @param image   the profile image file
   * @param userId  the ID of the user
   * @return true if the profile picture was updated successfully, false otherwise
   *
   */

  public boolean updateUserProfilePicture(MultipartFile image, Long userId) {
    try {
      byte[] imageData = image.getBytes();
      String contentType = image.getContentType();

      logger.info("Updating profile picture for user ID: {}, content type: {}, size: {} bytes",
              userId, contentType, imageData.length);

      return userRepository.updateProfilePictureData(userId, imageData, contentType);
    } catch (IOException e) {
      logger.error("Failed to read profile picture data: {}", e.getMessage());
      return false;
    } catch (RepositoryException e) {
      logger.error("Repository error when updating profile picture: {}", e.getMessage());
      return false;
    } catch (Exception e) {
      logger.error("Unexpected error when updating profile picture: {}", e.getMessage());
      return false;
    }
  }




  /**
   * Delete image boolean.
   *
   * @param imageId the image id
   * @return the boolean
   */
  public boolean deleteImage(Long imageId) {
    logger.info("Deleting image with ID: " + imageId);
    return imageRepository.deleteItemImageById(imageId) != null;
  }
}
