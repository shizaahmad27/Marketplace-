package no.ntnu.aganBackend.service.item.operations;

import no.ntnu.aganBackend.model.Bookmark;
import no.ntnu.aganBackend.model.Item;
import no.ntnu.aganBackend.model.User;
import no.ntnu.aganBackend.persistence.repository.BookmarkRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class BookmarkServiceTest {

    @Mock
    private BookmarkRepository bookmarkRepository;

    @InjectMocks
    private BookmarkService bookmarkService;

    private User testUser;
    private Item testItem;
    private Bookmark testBookmark;
    private final Long TEST_USER_ID = 1L;
    private final Long TEST_ITEM_ID = 2L;
    private final Long TEST_BOOKMARK_ID = 3L;
    private final String TEST_EMAIL = "test@example.com";

    @BeforeEach
    void setUp() {
        testUser = new User();
        testUser.setId(TEST_USER_ID);
        testUser.setEmail(TEST_EMAIL);

        testItem = new Item();
        testItem.setId(TEST_ITEM_ID);

        testBookmark = new Bookmark();
        testBookmark.setId(TEST_BOOKMARK_ID);
        testBookmark.setUser(testUser);
        testBookmark.setItem(testItem);
    }

    @Nested
    @DisplayName("createBookmark Tests")
    class CreateBookmarkTests {
        @Test
        @DisplayName("Positive: creates bookmark and returns ID")
        void positive_createBookmark() {
            when(bookmarkRepository.addBookmark(any(Bookmark.class))).thenReturn(TEST_BOOKMARK_ID);

            Long result = bookmarkService.createBookmark(TEST_USER_ID, TEST_ITEM_ID);

            assertEquals(TEST_BOOKMARK_ID, result);
            verify(bookmarkRepository, times(1)).addBookmark(any(Bookmark.class));
        }

        @Test
        @DisplayName("Negative: returns null when repository fails")
        void negative_createBookmark() {
            when(bookmarkRepository.addBookmark(any(Bookmark.class))).thenReturn(null);

            Long result = bookmarkService.createBookmark(TEST_USER_ID, TEST_ITEM_ID);

            assertNull(result);
            verify(bookmarkRepository, times(1)).addBookmark(any(Bookmark.class));
        }
    }

    @Nested
    @DisplayName("deleteBookmark Tests")
    class DeleteBookmarkTests {
        @Test
        @DisplayName("Positive: deletes bookmark successfully")
        void positive_deleteBookmark() {
            when(bookmarkRepository.removeBookmark(TEST_BOOKMARK_ID)).thenReturn(true);

            boolean result = bookmarkService.deleteBookmark(TEST_BOOKMARK_ID);

            assertTrue(result);
            verify(bookmarkRepository, times(1)).removeBookmark(TEST_BOOKMARK_ID);
        }

        @Test
        @DisplayName("Negative: fails to delete bookmark")
        void negative_deleteBookmark() {
            when(bookmarkRepository.removeBookmark(TEST_BOOKMARK_ID)).thenReturn(false);

            boolean result = bookmarkService.deleteBookmark(TEST_BOOKMARK_ID);

            assertFalse(result);
            verify(bookmarkRepository, times(1)).removeBookmark(TEST_BOOKMARK_ID);
        }
    }

    @Nested
    @DisplayName("getBookmarksByUserId Tests")
    class GetBookmarksByUserIdTests {
        @Test
        @DisplayName("Positive: returns bookmarks for user ID")
        void positive_getBookmarksByUserId() {
            List<Bookmark> bookmarks = Arrays.asList(testBookmark);
            when(bookmarkRepository.findBookmarksByUserId(TEST_USER_ID)).thenReturn(bookmarks);

            List<Bookmark> result = bookmarkService.getBookmarksByUserId(TEST_USER_ID);

            assertEquals(bookmarks, result);
            assertEquals(1, result.size());
            verify(bookmarkRepository, times(1)).findBookmarksByUserId(TEST_USER_ID);
        }

        @Test
        @DisplayName("Positive: returns empty list when user has no bookmarks")
        void positive_noBookmarks() {
            when(bookmarkRepository.findBookmarksByUserId(TEST_USER_ID)).thenReturn(new ArrayList<>());

            List<Bookmark> result = bookmarkService.getBookmarksByUserId(TEST_USER_ID);

            assertTrue(result.isEmpty());
            verify(bookmarkRepository, times(1)).findBookmarksByUserId(TEST_USER_ID);
        }
    }

    @Nested
    @DisplayName("getBookmarksByUserEmail Tests")
    class GetBookmarksByUserEmailTests {
        @Test
        @DisplayName("Positive: returns bookmarks for user email")
        void positive_getBookmarksByUserEmail() {
            List<Bookmark> bookmarks = Arrays.asList(testBookmark);
            when(bookmarkRepository.findByUserEmail(TEST_EMAIL)).thenReturn(bookmarks);

            List<Bookmark> result = bookmarkService.getBookmarksByUserEmail(TEST_EMAIL);

            assertEquals(bookmarks, result);
            assertEquals(1, result.size());
            verify(bookmarkRepository, times(1)).findByUserEmail(TEST_EMAIL);
        }

        @Test
        @DisplayName("Positive: returns empty list when user has no bookmarks")
        void positive_noBookmarksByEmail() {
            when(bookmarkRepository.findByUserEmail(TEST_EMAIL)).thenReturn(new ArrayList<>());

            List<Bookmark> result = bookmarkService.getBookmarksByUserEmail(TEST_EMAIL);

            assertTrue(result.isEmpty());
            verify(bookmarkRepository, times(1)).findByUserEmail(TEST_EMAIL);
        }
    }

    @Nested
    @DisplayName("hasUserBookmarkedItem Tests")
    class HasUserBookmarkedItemTests {
        @Test
        @DisplayName("Positive: returns true when user has bookmarked item")
        void positive_hasBookmarked() {
            List<Bookmark> bookmarks = Arrays.asList(testBookmark);
            when(bookmarkRepository.findBookmarksByUserId(TEST_USER_ID)).thenReturn(bookmarks);

            boolean result = bookmarkService.hasUserBookmarkedItem(TEST_USER_ID, TEST_ITEM_ID);

            assertTrue(result);
            verify(bookmarkRepository, times(1)).findBookmarksByUserId(TEST_USER_ID);
        }

        @Test
        @DisplayName("Negative: returns false when user has not bookmarked item")
        void negative_hasNotBookmarked() {
            // Create bookmark with different item ID
            Item differentItem = new Item();
            differentItem.setId(999L);
            Bookmark differentBookmark = new Bookmark();
            differentBookmark.setUser(testUser);
            differentBookmark.setItem(differentItem);

            List<Bookmark> bookmarks = Arrays.asList(differentBookmark);
            when(bookmarkRepository.findBookmarksByUserId(TEST_USER_ID)).thenReturn(bookmarks);

            boolean result = bookmarkService.hasUserBookmarkedItem(TEST_USER_ID, TEST_ITEM_ID);

            assertFalse(result);
            verify(bookmarkRepository, times(1)).findBookmarksByUserId(TEST_USER_ID);
        }

        @Test
        @DisplayName("Negative: returns false when user has no bookmarks")
        void negative_noBookmarks() {
            when(bookmarkRepository.findBookmarksByUserId(TEST_USER_ID)).thenReturn(new ArrayList<>());

            boolean result = bookmarkService.hasUserBookmarkedItem(TEST_USER_ID, TEST_ITEM_ID);

            assertFalse(result);
            verify(bookmarkRepository, times(1)).findBookmarksByUserId(TEST_USER_ID);
        }
    }
}