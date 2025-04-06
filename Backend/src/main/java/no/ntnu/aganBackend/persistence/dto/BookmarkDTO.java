package no.ntnu.aganBackend.persistence.dto;

import lombok.Data;
import no.ntnu.aganBackend.model.Bookmark;
import no.ntnu.aganBackend.model.Item;

@Data
public class BookmarkDTO {
    private Long id;
    private Long userId;
    private Item item;

    public static BookmarkDTO fromBookmark(Bookmark bookmark) {
        BookmarkDTO dto = new BookmarkDTO();
        dto.setId(bookmark.getId());
        dto.setUserId(bookmark.getUser().getId());
        dto.setItem(bookmark.getItem());
        return dto;
    }
}