package no.ntnu.aganBackend.service;

import java.util.List;
import no.ntnu.aganBackend.model.ItemImage;
import no.ntnu.aganBackend.repository.ItemImageRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * The type Item image service.
 */
@Service
public class ItemImageService {
  private static final Logger logger = LoggerFactory.getLogger(ItemService.class);

  @Autowired
  private ItemImageRepository itemImageRepository;

  /**
   * Gets all images.
   *
   * @return the all images
   */
  public List<ItemImage> getAllImages() {
    logger.info("Fetching all images");
    return itemImageRepository.findAll();
  }

  /**
   * Gets all images by item id.
   *
   * @param itemId the item id
   * @return the all images by item id
   */
  public List<ItemImage> getAllImagesByItemId(Long itemId) {
    logger.info("Fetching all images by item ID: " + itemId);
    return itemImageRepository.findAllByItemId(itemId);
  }

  /**
   * Save image boolean.
   *
   * @param itemImage the item image
   * @return the boolean
   */
  public boolean saveImage(ItemImage itemImage) {
    logger.info("Saving image");
    try {
      itemImage.setId(itemImageRepository.addItemImage(itemImage));
      return itemImage.getId() != null;
    } catch (Exception e) {
      logger.error("Error saving image", e);
      return false;
    }
  }

  /**
   * Save images boolean.
   *
   * @param itemImages the item images
   * @return the boolean
   */
  public Boolean saveImages(List<ItemImage> itemImages) {
    logger.info("Saving images");
    try {
      for (ItemImage itemImage : itemImages) {
        if (!saveImage(itemImage)) {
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
    return itemImageRepository.deleteItemImageById(imageId) != null;
  }
}
