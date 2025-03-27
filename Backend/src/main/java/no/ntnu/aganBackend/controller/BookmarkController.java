package no.ntnu.aganBackend.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import no.ntnu.aganBackend.model.Bookmark;
import no.ntnu.aganBackend.service.BookmarkService;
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

@RestController
@RequestMapping("/api/bookmarks")
@Tag(name = "Bookmark", description = "Bookmark management APIs")
public class BookmarkController {

  private static final Logger LOGGER = LoggerFactory.getLogger(BookmarkController.class);

  @Autowired
  private BookmarkService bookmarkService;

  @Operation(summary = "Create a new bookmark", description = "Creates a bookmark for the specified item")
  @ApiResponses(value = {
          @ApiResponse(responseCode = "201", description = "Bookmark created successfully",
                  content = @Content(schema = @Schema(implementation = Long.class))),
          @ApiResponse(responseCode = "400", description = "Invalid input"),
          @ApiResponse(responseCode = "401", description = "Unauthorized")
  })
  @PostMapping
  public ResponseEntity<Long> createBookmark(@RequestBody Map<String, Long> payload) {
    Long userId = payload.get("userId");
    Long itemId = payload.get("itemId");

    if (userId == null || itemId == null) {
      return ResponseEntity.badRequest().build();
    }

    LOGGER.info("Creating bookmark for user ID {} and item ID {}", userId, itemId);
    Long bookmarkId = bookmarkService.createBookmark(userId, itemId);
    return ResponseEntity.status(HttpStatus.CREATED).body(bookmarkId);
  }

  @Operation(summary = "Delete a bookmark", description = "Deletes a bookmark by its ID")
  @ApiResponses(value = {
          @ApiResponse(responseCode = "204", description = "Bookmark deleted successfully"),
          @ApiResponse(responseCode = "404", description = "Bookmark not found"),
          @ApiResponse(responseCode = "401", description = "Unauthorized")
  })
  @DeleteMapping("/{bookmarkId}")
  public ResponseEntity<Void> deleteBookmark(@PathVariable Long bookmarkId) {
    LOGGER.info("Deleting bookmark with ID {}", bookmarkId);
    boolean deleted = bookmarkService.deleteBookmark(bookmarkId);

    if (deleted) {
      return ResponseEntity.noContent().build();
    } else {
      return ResponseEntity.notFound().build();
    }
  }

  @Operation(summary = "Get bookmarks by user ID", description = "Retrieves all bookmarks for a specific user")
  @ApiResponses(value = {
          @ApiResponse(responseCode = "200", description = "Bookmarks retrieved successfully",
                  content = @Content(schema = @Schema(implementation = Bookmark.class))),
          @ApiResponse(responseCode = "401", description = "Unauthorized")
  })
  @GetMapping("/user/{userId}")
  public ResponseEntity<List<Bookmark>> getBookmarksByUserId(@PathVariable Long userId) {
    LOGGER.info("Fetching bookmarks for user ID {}", userId);
    List<Bookmark> bookmarks = bookmarkService.getBookmarksByUserId(userId);
    return ResponseEntity.ok(bookmarks);
  }

  @Operation(summary = "Get current user's bookmarks", description = "Retrieves all bookmarks for the authenticated user")
  @ApiResponses(value = {
          @ApiResponse(responseCode = "200", description = "Bookmarks retrieved successfully",
                  content = @Content(schema = @Schema(implementation = Bookmark.class))),
          @ApiResponse(responseCode = "401", description = "Unauthorized")
  })
  @GetMapping("/me")
  public ResponseEntity<List<Bookmark>> getCurrentUserBookmarks() {
    Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
    String email = authentication.getName();

    LOGGER.info("Fetching bookmarks for authenticated user with email {}", email);
    List<Bookmark> bookmarks = bookmarkService.getBookmarksByUserEmail(email);
    return ResponseEntity.ok(bookmarks);
  }

  @Operation(summary = "Check if user has bookmarked an item", description = "Checks if a user has bookmarked a specific item")
  @ApiResponses(value = {
          @ApiResponse(responseCode = "200", description = "Check completed",
                  content = @Content(schema = @Schema(implementation = Boolean.class))),
          @ApiResponse(responseCode = "401", description = "Unauthorized")
  })
  @GetMapping("/check")
  public ResponseEntity<Boolean> checkBookmarkStatus(
          @RequestParam Long userId,
          @RequestParam Long itemId) {
    LOGGER.info("Checking if user ID {} has bookmarked item ID {}", userId, itemId);
    boolean hasBookmarked = bookmarkService.hasUserBookmarkedItem(userId, itemId);
    return ResponseEntity.ok(hasBookmarked);
  }
}