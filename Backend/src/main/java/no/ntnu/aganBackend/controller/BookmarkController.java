package no.ntnu.aganBackend.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import no.ntnu.aganBackend.model.Bookmark;
import no.ntnu.aganBackend.persistence.dto.BookmarkDTO;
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
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/bookmarks")
@Tag(name = "Bookmark", description = "Bookmark management APIs")
public class BookmarkController {

  private static final Logger LOGGER = LoggerFactory.getLogger(BookmarkController.class);

  @Autowired
  private BookmarkService bookmarkService;

  @Operation(summary = "Create a new bookmark", description = "Creates a bookmark for the specified item")
  @PostMapping("/bookmarkItem")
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
  @GetMapping("/user/{userId}")
  public ResponseEntity<List<BookmarkDTO>> getBookmarksByUserId(@PathVariable Long userId) {
      LOGGER.info("Fetching bookmarks for user ID {}", userId);
      List<Bookmark> bookmarks = bookmarkService.getBookmarksByUserId(userId);
      List<BookmarkDTO> bookmarkDTOs = bookmarks.stream()
          .map(BookmarkDTO::fromBookmark)
          .collect(Collectors.toList());
      return ResponseEntity.ok(bookmarkDTOs);
  }

  @Operation(summary = "Get current user's bookmarks", description = "Retrieves all bookmarks for the authenticated user")
  @GetMapping("/user")
  public ResponseEntity<List<BookmarkDTO>> getCurrentUserBookmarks() {
      Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
      String email = authentication.getName();

      LOGGER.info("Fetching bookmarks for authenticated user with email {}", email);
      List<Bookmark> bookmarks = bookmarkService.getBookmarksByUserEmail(email);
      List<BookmarkDTO> bookmarkDTOs = bookmarks.stream()
          .map(BookmarkDTO::fromBookmark)
          .collect(Collectors.toList());
      return ResponseEntity.ok(bookmarkDTOs);
  }

  @Operation(summary = "Check if user has bookmarked an item", description = "Checks if a user has bookmarked a specific item")
  @GetMapping("/checkBookmarkStatus")
  public boolean checkBookmarkStatus(@RequestParam Long itemId, @RequestParam Long userId) {
      return bookmarkService.hasUserBookmarkedItem(userId, itemId);
  }

}