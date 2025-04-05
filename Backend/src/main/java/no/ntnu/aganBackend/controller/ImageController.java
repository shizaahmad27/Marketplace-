package no.ntnu.aganBackend.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.List;
import lombok.extern.slf4j.Slf4j;
import no.ntnu.aganBackend.model.Image;
import no.ntnu.aganBackend.service.ImageService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@Tag(name = "ItemImages", description = "Endpoints for managing images and items")
@RestController
@Slf4j
@RequestMapping("/api/images")
public class ImageController {
  @Autowired
  private ImageService imageService;

  private Logger logger = LoggerFactory.getLogger(ItemController.class);

  @Operation(summary = "Retrieve all images", description = "Gets a list of all images")
  @GetMapping()
  public ResponseEntity<List<Image>> getAllImages() {
    logger.info("Getting all images");
    List<Image> images = imageService.getAllImages();
    return ResponseEntity.ok(images);
  }

  @Operation(summary = "Add new image", description = "Adds a new image to the database")
  @PostMapping("/add")
  public ResponseEntity<Long> addImage(@RequestParam("image") MultipartFile image,
                                       @RequestParam("item") String itemId) {
    Long id = Long.parseLong(itemId);
    logger.info("Adding image to item {}", id);
    try {
      return ResponseEntity.ok().body(imageService.saveImage(image, id).getId());
    } catch (Exception e) {
      logger.error("Failed to add image", e);
      return ResponseEntity.badRequest().body(null);
    }
  }


  @PostMapping("/profile")
  public ResponseEntity<String> addProfileImage(@RequestParam("image") MultipartFile image,
                                                @RequestParam("user") String userId) {
    Long id = Long.parseLong(userId);
    logger.info("Adding profile image to user {}", id);
    try {
      imageService.addUserProfilePicture(image, id);
      if (imageService.addUserProfilePicture(image, id)) {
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
