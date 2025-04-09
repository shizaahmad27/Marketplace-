package no.ntnu.aganBackend.model.entity.item;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.*;
import no.ntnu.aganBackend.model.entity.user.User;

@Entity
@Table(name = "bookmarks")
public class Bookmark {
    @Id
    @Schema(description = "The auto incremented bookmark id")
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    @Schema(description = "The user who created the bookmark")
    private User user;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "item_id", nullable = false)
    @Schema(description = "The bookmarked item")
    private Item item;

    public Bookmark() {
    }

    public Bookmark(Long id, User user, Item item) {
        this.id = id;
        this.user = user;
        this.item = item;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }

    public Item getItem() {
        return item;
    }

    public void setItem(Item item) {
        this.item = item;
    }
}