package no.ntnu.aganBackend.controller.content;

  import io.swagger.v3.oas.annotations.Operation;
  import io.swagger.v3.oas.annotations.responses.ApiResponse;
  import io.swagger.v3.oas.annotations.responses.ApiResponses;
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
  import no.ntnu.aganBackend.model.entity.item.Item;

  @Tag(name = "Images", description = "Endpoints for managing images")
  @RestController
  @RequestMapping("/api/images")
  public class ImageController {

    private static final Logger LOGGER = LoggerFactory.getLogger(CategoryController.class);
    @Autowired
    private ImageService imageService;

    @Operation(summary = "Retrieve all images", description = "Gets a list of all images in the system")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Successfully retrieved all images")
    })
    @GetMapping()
    public ResponseEntity<List<Image>> getAllImages() {
      LOGGER.info("Getting all images");
      List<Image> images = imageService.getAllImages();
      return ResponseEntity.ok(images);
    }

    @Operation(summary = "Add new image", description = "Uploads and associates an image with an item")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Image successfully uploaded"),
        @ApiResponse(responseCode = "400", description = "Invalid request or failed to upload image")
    })
    @PostMapping("/add")
    public ResponseEntity<Image> addImage(@RequestParam("image") MultipartFile image,
                                          @RequestParam("item") String itemId,
                                          @RequestParam(value = "primary", defaultValue = "false") boolean isPrimary) {
      Long id = Long.parseLong(itemId);
      LOGGER.info("Adding image to item {}, primary: {}", id, isPrimary);
      try {
        Image savedImage = imageService.saveImage(image, id, isPrimary);
        if (savedImage != null) {
          return ResponseEntity.ok().body(savedImage);
        } else {
          return ResponseEntity.badRequest().body(null);
        }
      } catch (Exception e) {
        LOGGER.error("Failed to add image", e);
        return ResponseEntity.badRequest().body(null);
      }
    }
//    @Operation(summary = "Get the primary image for a list of items", description = "Retrieves the main image for each item in the list")
//    @ApiResponses(value = {
//        @ApiResponse(responseCode = "200", description = "Successfully retrieved primary images")
//    })
//    @PostMapping("/items/primary")
//    public ResponseEntity<List<Image>> getPrimaryImagesForItems(@RequestBody List<Item> items) {
//      LOGGER.info("Getting primary images for items {}", items);
//      List<Image> primaryImages = imageService.getPrimaryImagesForItems(items);
//      return ResponseEntity.ok(primaryImages);
//    }

    @Operation(summary = "Get all images for an item", description = "Retrieves all images associated with a specific item")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Successfully retrieved images")
    })
    @GetMapping("/item/{itemId}")
    public ResponseEntity<List<Image>> getImagesByItemId(@PathVariable Long itemId) {
      LOGGER.info("Getting all images for item {}", itemId);
      List<Image> images = imageService.getAllImagesByItemId(itemId);
      return ResponseEntity.ok(images);
    }

    @Operation(summary = "Get primary image for an item", description = "Retrieves the main image for an item")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Successfully retrieved primary image"),
        @ApiResponse(responseCode = "404", description = "No primary image found for the item")
    })
    @GetMapping("/item/{itemId}/primary")
    public ResponseEntity<Image> getPrimaryImageForItem(@PathVariable Long itemId) {
        LOGGER.info("Getting primary image for item {}", itemId);
      Image primaryImage = imageService.getPrimaryImageForItem(itemId);
      if (primaryImage != null) {
        LOGGER.info("Found primary image {} for item {}", primaryImage.getId(), itemId);
        return ResponseEntity.ok(primaryImage);
      }
      LOGGER.info("No primary image found for item {}, returning 404", itemId);
      return ResponseEntity.notFound().build();
    }

    @Operation(summary = "Set image as primary", description = "Marks an image as the primary one for an item")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Image successfully set as primary"),
        @ApiResponse(responseCode = "400", description = "Failed to set image as primary")
    })
    @PutMapping("/{imageId}/primary")
    public ResponseEntity<Void> setImageAsPrimary(@PathVariable Long imageId, @RequestParam Long itemId) {
      LOGGER.info("Setting image {} as primary for item {}", imageId, itemId);
      boolean success = imageService.setImageAsPrimary(imageId, itemId);
      if (success) {
        return ResponseEntity.ok().build();
      }
      return ResponseEntity.badRequest().build();
    }

    @Operation(summary = "Delete an image", description = "Removes an image from the system")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Image successfully deleted"),
        @ApiResponse(responseCode = "404", description = "Image not found")
    })
    @DeleteMapping("/{imageId}")
    public ResponseEntity<Void> deleteImage(@PathVariable Long imageId) {
      LOGGER.info("Deleting image {}", imageId);
      boolean success = imageService.deleteImage(imageId);
      if (success) {
        return ResponseEntity.ok().build();
      }
      return ResponseEntity.notFound().build();
    }

    @Operation(summary = "Add profile image", description = "Uploads and sets a profile image for a user")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Profile image updated successfully"),
        @ApiResponse(responseCode = "400", description = "Failed to update profile image")
    })
    @PostMapping("/profile")
    public ResponseEntity<String> addProfileImage(@RequestParam("image") MultipartFile image,
                                                  @RequestParam("user") String userId) {
      Long id = Long.parseLong(userId);
      LOGGER.info("Adding profile image to user {}", id);
      try {
        boolean success = imageService.updateUserProfilePicture(image, id);
        if (success) {
          LOGGER.info("Profile image added for user ID: {}", id);
          return ResponseEntity.ok().body("Profile picture updated successfully");
        }
        return ResponseEntity.badRequest().body("Failed to update profile picture");
      } catch (Exception e) {
        LOGGER.error("Failed to add profile image", e);
        return ResponseEntity.badRequest().body("Error: " + e.getMessage());
      }
    }
  }