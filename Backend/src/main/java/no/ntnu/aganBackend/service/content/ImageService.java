package no.ntnu.aganBackend.service.content;

import java.io.IOException;
import java.util.List;
import no.ntnu.aganBackend.model.entity.content.Image;
import no.ntnu.aganBackend.persistence.repository.content.image.ImageRepository;
import no.ntnu.aganBackend.persistence.repository.item.ItemRepository;
import no.ntnu.aganBackend.persistence.repository.content.image.ProfileImageRepository;
import no.ntnu.aganBackend.persistence.repository.user.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

/**
 * The type Item image service.
 */
@Service
public class ImageService {
  private static final Logger logger = LoggerFactory.getLogger(ImageService.class);

  @Autowired
  private ImageRepository imageRepository;

  @Autowired
  private ItemRepository itemRepository;

  @Autowired
  private UserRepository userRepository;

  @Autowired
  private ProfileImageRepository profileImageRepository;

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
   * Save image without specifying primary status (defaults to false)
   *
   * @param file the item image
   * @param itemId the item id
   * @return the saved image or null if saving failed
   */
  public Image saveImage(MultipartFile file, Long itemId) throws IOException {
    // If this is the first image for the item, make it primary by default
    List<Image> existingImages = getAllImagesByItemId(itemId);
    boolean shouldBePrimary = existingImages.isEmpty();

    return saveImage(file, itemId, shouldBePrimary);
  }

  /**
   * Save profile image boolean.
   *
   * @param image   the image
   * @param userId the user id
   * @return the boolean
   */
  public boolean addUserProfilePicture(MultipartFile image, Long userId) throws Exception {
    if (image.isEmpty()) {
      logger.error("Failed to add profile picture: image is empty");
      return false;
    }

    try {
      byte[] imageData = image.getBytes();
      String contentType = image.getContentType();

      // Use the UserRepository to update the user's profile picture
      return userRepository.updateProfilePictureData(userId, imageData, contentType);
    } catch (Exception e) {
      logger.error("Failed to process profile picture: {}", e.getMessage());
      throw e;
    }
  }

  public Image findImageById(Long imageId) {
    logger.info("Finding image with ID: " + imageId);
    return imageRepository.findById(imageId);
  }

  /**
   * Save images boolean.
   *
   * @param itemImages the item images
   * @return the boolean
   */
  public Boolean saveImages(List<MultipartFile> itemImages, Long itemId) {
    logger.info("Saving multiple images");
    try {
      boolean isFirstImage = getAllImagesByItemId(itemId).isEmpty();

      for (int i = 0; i < itemImages.size(); i++) {
        MultipartFile itemImage = itemImages.get(i);
        // Make the first image in the list primary if there are no existing images
        boolean isPrimary = isFirstImage && i == 0;

        if (saveImage(itemImage, itemId, isPrimary) == null) {
          return false;
        }
      }
      return true;
    } catch (Exception e) {
      logger.error("Error saving images", e);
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
