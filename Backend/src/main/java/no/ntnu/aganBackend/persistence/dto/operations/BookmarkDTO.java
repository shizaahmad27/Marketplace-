package no.ntnu.aganBackend.persistence.dto.operations;

import lombok.Data;
import no.ntnu.aganBackend.model.entity.item.Bookmark;
import no.ntnu.aganBackend.model.entity.item.Item;

/**
 * <h3>BookmarkDTO</h3>
 * <p>Data Transfer Object that carries bookmark information from server to client.</p>
 *
 * Responsibility: Encapsulates bookmark data to be transferred between application layers.
 *
 * @see {@code Bookmark} The entity class this DTO is mapped from
 * @see {@code Item} The item entity associated with the bookmark
 * @see {@code BookmarkController} The controller that processes this DTO
 * @see {@code BookmarkService} The service that handles business logic with this DTO
 */
@Data
public class BookmarkDTO {
    /**
     * The unique identifier of the bookmark.
     */
    private Long id;

    /**
     * The ID of the user who created this bookmark.
     */
    private Long userId;

    /**
     * The item entity that has been bookmarked.
     * Contains all relevant information about the bookmarked item.
     */
    private Item item;

    /**
     * Converts a Bookmark entity to a BookmarkDTO.
     *
     * @param bookmark the bookmark entity to convert
     * @return a new BookmarkDTO populated with data from the bookmark entity
     */
    public static BookmarkDTO fromBookmark(Bookmark bookmark) {
        BookmarkDTO dto = new BookmarkDTO();
        dto.setId(bookmark.getId());
        dto.setUserId(bookmark.getUser().getId());
        dto.setItem(bookmark.getItem());
        return dto;
    }
}