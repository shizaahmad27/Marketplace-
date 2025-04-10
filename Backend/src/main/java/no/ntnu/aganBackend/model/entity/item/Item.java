package no.ntnu.aganBackend.model.entity.item;

  import io.swagger.v3.oas.annotations.media.Schema;
  import jakarta.persistence.*;
  import lombok.*;
  import no.ntnu.aganBackend.model.entity.content.Category;
  import no.ntnu.aganBackend.model.entity.user.User;
  import no.ntnu.aganBackend.model.enums.Status;

  import java.sql.Timestamp;

  /**
   * Entity representing an item for sale or purchase.
   */
  @Entity
  @Table(name = "items")
  @Getter
  @Setter
  @NoArgsConstructor
  @Schema(description = "Entity representing an item for sale or purchase")
  public class Item {
    @Id
    @Schema(description = "The auto incremented id of the item")
    private Long id;

    @Schema(description = "The name of the item")
    private String name;

    @Schema(description = "A brief description of the item")
    private String briefDescription;

    @Schema(description = "The full description of the item")
    private String fullDescription;

    @Schema(description = "The price of the item")
    private Double price;

    @Schema(description = "Whether this item is archived")
    private boolean archived;

    @Schema(description = "The date when this item was archived")
    private Timestamp archivedDate;

    @Schema(description = "The status of the item")
    @Enumerated(EnumType.STRING)
    private Status status;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "category_id", nullable = false)
    @Schema(description = "The category this item belongs to")
    private Category category;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "location_id", nullable = false)
    @Schema(description = "The location of this item")
    private Location location;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "seller_id", nullable = false)
    @Schema(description = "The seller of this item")
    private User seller;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "buyer_id")
    @Schema(description = "The buyer of this item")
    private User buyer;

    /**
     * Constructor with default archived values.
     */
    public Item(Long id, String name, String briefDescription, String fullDescription, double price,
                Category category, Location location, User seller, User buyer) {
      this.id = id;
      this.name = name;
      this.briefDescription = briefDescription;
      this.fullDescription = fullDescription;
      this.price = price;
      this.category = category;
      this.seller = seller;
      this.location = location;
      this.buyer = buyer;
      this.archived = false;
      this.archivedDate = null;
    }
  }