package no.ntnu.aganBackend.model.entity.item;

 import io.swagger.v3.oas.annotations.media.Schema;
 import jakarta.persistence.*;
 import lombok.AllArgsConstructor;
 import lombok.Builder;
 import lombok.Getter;
 import lombok.NoArgsConstructor;
 import lombok.Setter;
 import no.ntnu.aganBackend.model.entity.user.User;

 /**
  * Entity representing a bookmarked item by a user.
  */
 @Entity
 @Table(name = "bookmarks")
 @Getter
 @Setter
 @NoArgsConstructor
 @AllArgsConstructor
 @Schema(description = "Entity representing a bookmarked item by a user")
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
 }