package no.ntnu.aganBackend.model;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
@Entity
@Table(name = "item_images")
public class ItemImage {
  @Id
  @Schema(description = "The auto incremented id of the item image")
  private Long id;

  @Schema(description = "The data of the image")
  private String imageData;

  @Schema(description = "The item this image belongs to")
  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "item_id", nullable = false)
  private Item item;

  public ItemImage() {
  }

  public ItemImage(Long id, String imageData, Item item) {
    this.id = id;
    this.imageData = imageData;
    this.item = item;
  }
}
