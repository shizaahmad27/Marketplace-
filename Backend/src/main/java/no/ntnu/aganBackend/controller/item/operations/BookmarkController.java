package no.ntnu.aganBackend.controller.item.operations;

  import com.fasterxml.jackson.core.JsonProcessingException;
  import io.swagger.v3.oas.annotations.Operation;
  import io.swagger.v3.oas.annotations.responses.ApiResponse;
  import io.swagger.v3.oas.annotations.responses.ApiResponses;
  import io.swagger.v3.oas.annotations.tags.Tag;
  import no.ntnu.aganBackend.model.entity.item.Bookmark;
  import no.ntnu.aganBackend.persistence.exceptions.NotFoundException;
  import no.ntnu.aganBackend.service.item.operations.BookmarkedItemService;
  import org.slf4j.Logger;
  import org.slf4j.LoggerFactory;
  import org.springframework.beans.factory.annotation.Autowired;
  import org.springframework.http.HttpStatus;
  import org.springframework.http.ResponseEntity;
  import org.springframework.security.core.Authentication;
  import org.springframework.security.core.context.SecurityContextHolder;
  import org.springframework.web.bind.annotation.*;

  import java.util.List;
  import java.util.Map;
  import no.ntnu.aganBackend.model.entity.item.Item;

  @RestController
  @RequestMapping("/api/bookmarks")
  @Tag(name = "Bookmark", description = "Bookmark management APIs")
  public class BookmarkController {

    private static final Logger LOGGER = LoggerFactory.getLogger(BookmarkController.class);

    @Autowired
    private BookmarkedItemService bookmarkedItemService;

    @Operation(summary = "Create a new bookmark", description = "Creates a bookmark for the specified item")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "201", description = "Bookmark created successfully"),
        @ApiResponse(responseCode = "400", description = "Invalid request parameters"),
        @ApiResponse(responseCode = "404", description = "User or item not found")
    })
    @PostMapping("/bookmarkItem")
    public ResponseEntity<?> toggleBookmark(@RequestBody Map<String, Long> payload)
            throws JsonProcessingException, NotFoundException {
        Long userId = payload.get("userId");
        Long itemId = payload.get("itemId");

        if (userId == null || itemId == null) {
          return ResponseEntity.badRequest().build();
        }

        LOGGER.info("Creating bookmark for user ID {} and item ID {}", userId, itemId);
        Long bookmarkId = bookmarkedItemService.createBookmark(userId, itemId);
        return ResponseEntity.status(HttpStatus.CREATED).body(bookmarkId);
      }

    @Operation(summary = "Delete a bookmark", description = "Deletes a bookmark by its ID")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "204", description = "Bookmark deleted successfully"),
        @ApiResponse(responseCode = "404", description = "Bookmark not found")
    })
    @DeleteMapping("/{bookmarkId}")
    public ResponseEntity<Void> deleteBookmark(@PathVariable Long bookmarkId) {
      LOGGER.info("Deleting bookmark with ID {}", bookmarkId);
      boolean deleted = bookmarkedItemService.deleteBookmark(bookmarkId);

      if (deleted) {
        return ResponseEntity.noContent().build();
      } else {
        return ResponseEntity.notFound().build();
      }
    }

    @Operation(summary = "Get bookmarks by user ID", description = "Retrieves all bookmarks for a specific user")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Successfully retrieved bookmarks")
    })
    @GetMapping("/user/{userId}")
    public ResponseEntity<List<Item>> getBookmarksByUserId(@PathVariable Long userId) {
      LOGGER.info("Fetching bookmarks for user ID {}", userId);
      List<Item> bookmarks = bookmarkedItemService.getBookmarkedItemsByUserId(userId);
      LOGGER.info("Fetched {} bookmarks for user ID {}", bookmarks.size(), userId);
      return ResponseEntity.ok(bookmarks);
    }

    @Operation(summary = "Get current user's bookmarks", description = "Retrieves all bookmarks for the authenticated user")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Successfully retrieved bookmarks")
    })
    @GetMapping("/userBookmarks")
    public ResponseEntity<List<Bookmark>> getCurrentUserBookmarks() {
      Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
      String email = authentication.getName();

      LOGGER.info("Fetching bookmarks for authenticated user with email {}", email);
      List<Bookmark> bookmarks = bookmarkedItemService.getBookmarksByUserEmail(email);
      return ResponseEntity.ok(bookmarks);
    }

    @Operation(summary = "Check if user has bookmarked an item", description = "Checks if a user has bookmarked a specific item")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Successfully checked bookmark status")
    })
    @GetMapping("/checkBookmarkStatus")
    public boolean checkBookmarkStatus(@RequestParam Long itemId, @RequestParam Long userId) {
      LOGGER.info("Checking bookmark status for user ID {} and item ID {}", userId, itemId);
      return bookmarkedItemService.hasUserBookmarkedItem(userId, itemId);
    }
  }