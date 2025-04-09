package no.ntnu.aganBackend.controller.content;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.List;
import lombok.extern.slf4j.Slf4j;
import no.ntnu.aganBackend.model.entity.content.Image;
import no.ntnu.aganBackend.service.content.ImageService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@Tag(name = "ItemImages", description = "Endpoints for managing images and items")
@RestController
@Slf4j
@RequestMapping("/api/images")
public class ImageController {
  @Autowired
  private ImageService imageService;

  private Logger logger = LoggerFactory.getLogger(ImageController.class);

  @Operation(summary = "Retrieve all images", description = "Gets a list of all images")
  @GetMapping()
  public ResponseEntity<List<Image>> getAllImages() {
    logger.info("Getting all images");
    List<Image> images = imageService.getAllImages();
    return ResponseEntity.ok(images);
  }

  @Operation(summary = "Add new image", description = "Adds a new image to the database")
  @PostMapping("/add")
  public ResponseEntity<Image> addImage(@RequestParam("image") MultipartFile image,
                                        @RequestParam("item") String itemId,
                                        @RequestParam(value = "primary", defaultValue = "false") boolean isPrimary) {
    Long id = Long.parseLong(itemId);
    logger.info("Adding image to item {}, primary: {}", id, isPrimary);
    try {
      Image savedImage = imageService.saveImage(image, id, isPrimary);
      if (savedImage != null) {
        return ResponseEntity.ok().body(savedImage);
      } else {
        return ResponseEntity.badRequest().body(null);
      }
    } catch (Exception e) {
      logger.error("Failed to add image", e);
      return ResponseEntity.badRequest().body(null);
    }
  }

  @Operation(summary = "Get all images for an item", description = "Gets all images for a specific item")
  @GetMapping("/item/{itemId}")
  public ResponseEntity<List<Image>> getImagesByItemId(@PathVariable Long itemId) {
    logger.info("Getting all images for item {}", itemId);
    List<Image> images = imageService.getAllImagesByItemId(itemId);
    return ResponseEntity.ok(images);
  }

  @Operation(summary = "Get primary image for an item", description = "Gets the primary image for an item")
  @GetMapping("/item/{itemId}/primary")
  public ResponseEntity<Image> getPrimaryImageForItem(@PathVariable Long itemId) {
    logger.info("Getting primary image for item {}", itemId);
    Image primaryImage = imageService.getPrimaryImageForItem(itemId);
    if (primaryImage != null) {
      logger.info("Found primary image {} for item {}", primaryImage.getId(), itemId);
      return ResponseEntity.ok(primaryImage);
    }
    logger.info("No primary image found for item {}, returning 404", itemId);
    return ResponseEntity.notFound().build();
  }

  @Operation(summary = "Set image as primary", description = "Sets an image as the primary one for an item")
  @PutMapping("/{imageId}/primary")
  public ResponseEntity<Void> setImageAsPrimary(@PathVariable Long imageId, @RequestParam Long itemId) {
    logger.info("Setting image {} as primary for item {}", imageId, itemId);
    boolean success = imageService.setImageAsPrimary(imageId, itemId);
    if (success) {
      return ResponseEntity.ok().build();
    }
    return ResponseEntity.badRequest().build();
  }

  @Operation(summary = "Delete an image", description = "Deletes an image by id")
  @DeleteMapping("/{imageId}")
  public ResponseEntity<Void> deleteImage(@PathVariable Long imageId) {
    logger.info("Deleting image {}", imageId);
    boolean success = imageService.deleteImage(imageId);
    if (success) {
      return ResponseEntity.ok().build();
    }
    return ResponseEntity.notFound().build();
  }

  @PostMapping("/profile")
  public ResponseEntity<String> addProfileImage(@RequestParam("image") MultipartFile image,
                                                @RequestParam("user") String userId) {
    Long id = Long.parseLong(userId);
    logger.info("Adding profile image to user {}", id);
    try {
      boolean success = imageService.updateUserProfilePicture(image, id);
      if (success) {
        logger.info("Profile image added for user ID: {}", id);
        return ResponseEntity.ok().body("Profile picture updated successfully");
      }
      return ResponseEntity.badRequest().body("Failed to update profile picture");
    } catch (Exception e) {
      logger.error("Failed to add profile image", e);
      return ResponseEntity.badRequest().body("Error: " + e.getMessage());
    }
  }
}
