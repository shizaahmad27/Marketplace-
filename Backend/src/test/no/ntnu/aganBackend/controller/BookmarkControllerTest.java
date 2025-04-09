//package no.ntnu.aganBackend.controller;
//
//import no.ntnu.aganBackend.model.entity.item.Bookmark;
//import no.ntnu.aganBackend.model.entity.item.Item;
//import no.ntnu.aganBackend.model.entity.user.User;
//import no.ntnu.aganBackend.service.BookmarkService;
//import org.junit.jupiter.api.BeforeEach;
//import org.junit.jupiter.api.DisplayName;
//import org.junit.jupiter.api.Nested;
//import org.junit.jupiter.api.Test;
//import org.junit.jupiter.api.extension.ExtendWith;
//import org.mockito.InjectMocks;
//import org.mockito.Mock;
//import org.mockito.junit.jupiter.MockitoExtension;
//import org.springframework.http.HttpStatus;
//import org.springframework.http.ResponseEntity;
//import org.springframework.security.core.Authentication;
//import org.springframework.security.core.context.SecurityContext;
//import org.springframework.security.core.context.SecurityContextHolder;
//
//import java.util.Arrays;
//import java.util.HashMap;
//import java.util.List;
//import java.util.Map;
//
//import static org.junit.jupiter.api.Assertions.*;
//import static org.mockito.Mockito.*;
//
//@ExtendWith(MockitoExtension.class)
//class BookmarkControllerTest {
//
//    @Mock
//    private BookmarkService bookmarkService;
//
//    @Mock
//    private SecurityContext securityContext;
//
//    @Mock
//    private Authentication authentication;
//
//    @InjectMocks
//    private BookmarkController bookmarkController;
//
//    private final Long USER_ID = 1L;
//    private final Long ITEM_ID = 2L;
//    private final Long BOOKMARK_ID = 3L;
//    private final String USER_EMAIL = "user@example.com";
//    private Bookmark testBookmark;
//    private User testUser;
//    private Item testItem;
//    private List<Bookmark> bookmarks;
//
//    @BeforeEach
//    void setUp() {
//        testUser = new User();
//        testUser.setId(USER_ID);
//        testUser.setEmail(USER_EMAIL);
//
//        testItem = new Item();
//        testItem.setId(ITEM_ID);
//
//        testBookmark = new Bookmark();
//        testBookmark.setId(BOOKMARK_ID);
//        testBookmark.setUser(testUser);
//        testBookmark.setItem(testItem);
//
//        bookmarks = Arrays.asList(testBookmark);
//    }
//
//    @Nested
//    @DisplayName("POST /api/bookmarks Tests")
//    class CreateBookmarkTests {
//        @Test
//        @DisplayName("Successfully creates a bookmark")
//        void createBookmarkSuccess() {
//            // Arrange
//            Map<String, Long> payload = new HashMap<>();
//            payload.put("userId", USER_ID);
//            payload.put("itemId", ITEM_ID);
//
//            when(bookmarkService.createBookmark(USER_ID, ITEM_ID)).thenReturn(BOOKMARK_ID);
//
//            // Act
//            ResponseEntity<Long> response = bookmarkController.createBookmark(payload);
//
//            // Assert
//            assertEquals(HttpStatus.CREATED, response.getStatusCode());
//            assertEquals(BOOKMARK_ID, response.getBody());
//            verify(bookmarkService, times(1)).createBookmark(USER_ID, ITEM_ID);
//        }
//
//        @Test
//        @DisplayName("Returns bad request when userId is missing")
//        void createBookmarkMissingUserId() {
//            // Arrange
//            Map<String, Long> payload = new HashMap<>();
//            payload.put("itemId", ITEM_ID);
//
//            // Act
//            ResponseEntity<Long> response = bookmarkController.createBookmark(payload);
//
//            // Assert
//            assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
//            assertNull(response.getBody());
//            verify(bookmarkService, never()).createBookmark(any(), any());
//        }
//
//        @Test
//        @DisplayName("Returns bad request when itemId is missing")
//        void createBookmarkMissingItemId() {
//            // Arrange
//            Map<String, Long> payload = new HashMap<>();
//            payload.put("userId", USER_ID);
//
//            // Act
//            ResponseEntity<Long> response = bookmarkController.createBookmark(payload);
//
//            // Assert
//            assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
//            assertNull(response.getBody());
//            verify(bookmarkService, never()).createBookmark(any(), any());
//        }
//    }
//
//    @Nested
//    @DisplayName("DELETE /api/bookmarks/{bookmarkId} Tests")
//    class DeleteBookmarkTests {
//        @Test
//        @DisplayName("Successfully deletes a bookmark")
//        void deleteBookmarkSuccess() {
//            // Arrange
//            when(bookmarkService.deleteBookmark(BOOKMARK_ID)).thenReturn(true);
//
//            // Act
//            ResponseEntity<Void> response = bookmarkController.deleteBookmark(BOOKMARK_ID);
//
//            // Assert
//            assertEquals(HttpStatus.NO_CONTENT, response.getStatusCode());
//            verify(bookmarkService, times(1)).deleteBookmark(BOOKMARK_ID);
//        }
//
//        @Test
//        @DisplayName("Returns not found when bookmark doesn't exist")
//        void deleteBookmarkNotFound() {
//            // Arrange
//            when(bookmarkService.deleteBookmark(BOOKMARK_ID)).thenReturn(false);
//
//            // Act
//            ResponseEntity<Void> response = bookmarkController.deleteBookmark(BOOKMARK_ID);
//
//            // Assert
//            assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
//            verify(bookmarkService, times(1)).deleteBookmark(BOOKMARK_ID);
//        }
//    }
//
//    @Nested
//    @DisplayName("GET /api/bookmarks/user/{userId} Tests")
//    class GetBookmarksByUserIdTests {
//        @Test
//        @DisplayName("Successfully retrieves bookmarks by user ID")
//        void getBookmarksByUserIdSuccess() {
//            // Arrange
//            when(bookmarkService.getBookmarksByUserId(USER_ID)).thenReturn(bookmarks);
//
//            // Act
//            ResponseEntity<List<Bookmark>> response = bookmarkController.getBookmarksByUserId(USER_ID);
//
//            // Assert
//            assertEquals(HttpStatus.OK, response.getStatusCode());
//            assertEquals(bookmarks, response.getBody());
//            verify(bookmarkService, times(1)).getBookmarksByUserId(USER_ID);
//        }
//    }
//
//    @Nested
//    @DisplayName("GET /api/bookmarks/me Tests")
//    class GetCurrentUserBookmarksTests {
//        @Test
//        @DisplayName("Successfully retrieves bookmarks for authenticated user")
//        void getCurrentUserBookmarksSuccess() {
//            // Arrange
//            SecurityContextHolder.setContext(securityContext);
//            when(securityContext.getAuthentication()).thenReturn(authentication);
//            when(authentication.getName()).thenReturn(USER_EMAIL);
//            when(bookmarkService.getBookmarksByUserEmail(USER_EMAIL)).thenReturn(bookmarks);
//
//            // Act
//            ResponseEntity<List<Bookmark>> response = bookmarkController.getCurrentUserBookmarks();
//
//            // Assert
//            assertEquals(HttpStatus.OK, response.getStatusCode());
//            assertEquals(bookmarks, response.getBody());
//            verify(bookmarkService, times(1)).getBookmarksByUserEmail(USER_EMAIL);
//        }
//    }
//
//    @Nested
//    @DisplayName("GET /api/bookmarks/check Tests")
//    class CheckBookmarkStatusTests {
//        @Test
//        @DisplayName("Successfully checks if user has bookmarked an item - true")
//        void checkBookmarkStatusTrue() {
//            // Arrange
//            when(bookmarkService.hasUserBookmarkedItem(USER_ID, ITEM_ID)).thenReturn(true);
//
//            // Act
//            ResponseEntity<Boolean> response = bookmarkController.checkBookmarkStatus(USER_ID, ITEM_ID);
//
//            // Assert
//            assertEquals(HttpStatus.OK, response.getStatusCode());
//            assertTrue(response.getBody());
//            verify(bookmarkService, times(1)).hasUserBookmarkedItem(USER_ID, ITEM_ID);
//        }
//
//        @Test
//        @DisplayName("Successfully checks if user has bookmarked an item - false")
//        void checkBookmarkStatusFalse() {
//            // Arrange
//            when(bookmarkService.hasUserBookmarkedItem(USER_ID, ITEM_ID)).thenReturn(false);
//
//            // Act
//            ResponseEntity<Boolean> response = bookmarkController.checkBookmarkStatus(USER_ID, ITEM_ID);
//
//            // Assert
//            assertEquals(HttpStatus.OK, response.getStatusCode());
//            assertFalse(response.getBody());
//            verify(bookmarkService, times(1)).hasUserBookmarkedItem(USER_ID, ITEM_ID);
//        }
//    }
//}