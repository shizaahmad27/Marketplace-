package no.ntnu.aganBackend.service;


import java.io.IOException;
import java.util.List;
import no.ntnu.aganBackend.model.Image;
import no.ntnu.aganBackend.persistence.repository.ImageRepository;
import no.ntnu.aganBackend.persistence.repository.ItemRepository;
import no.ntnu.aganBackend.persistence.repository.ProfileImageRepository;
import no.ntnu.aganBackend.persistence.repository.UserRepository;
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
  private static final Logger logger = LoggerFactory.getLogger(ItemService.class);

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
   * Save image boolean.
   *
   * @param file the item image
   * @return the boolean
   */
  public Image saveImage(MultipartFile file, Long itemId) throws IOException {
    Image image = new Image();
    logger.info("Saving image...");
    // Ikke større en 10MB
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

      image.setId(imageRepository.save(image));
      return image;
    } catch (Exception e) {
      logger.error("Error saving image", e);
      return null;
    }
  }

  /**
   * Save profile image boolean.
   *
   * @param file   the image
   * @param userId the user id
   * @return the boolean
   */
public Image addProfilePicture(MultipartFile file, Long userId) {
    logger.info("Saving profile image...");
    try {
        Image image = new Image();
        image.setFilename(file.getOriginalFilename());
        image.setFileType(file.getContentType());
        image.setSize(file.getSize());
        image.setData(file.getBytes());

        Long imageId = profileImageRepository.updateProfilePicture(image);
        logger.info("Image saved with ID: " + imageId);

        if (imageId != null) {
            logger.info("Updating user {} profile picture with ID: {}", userId, imageId);
            userRepository.updateProfilePicture(userId, imageId);
            image.setId(imageId);
            return image;
        }
        return null;
    } catch (Exception e) {
        logger.error("Error saving profile image", e);
        return null;
    }
}

  public Image findImageById(Long imageId) {
    logger.info("Finding image with ID: " + imageId);
    return profileImageRepository.findById(imageId);
  }

  /**
   * Save images boolean.
   *
   * @param itemImages the item images
   * @return the boolean
   */
  public Boolean saveImages(List<MultipartFile> itemImages, Long itemId) {
    logger.info("Saving images");
    try {
      for (MultipartFile itemImage : itemImages) {
        if (saveImage(itemImage, itemId) != null) {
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
