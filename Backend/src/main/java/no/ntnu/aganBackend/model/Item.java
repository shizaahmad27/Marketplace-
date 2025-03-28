package no.ntnu.aganBackend.model;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table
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
  private double price;
  @Schema(description = "The status of the item")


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
  @Schema(description = "The seller of this item")
  private User buyer;

  public Item() {
  }

  public Item(Long id, String name, String briefDescription, String fullDescription, double price,
              Category category,
              Location location, User seller, User buyer) {
    this.id = id;
    this.name = name;
    this.briefDescription = briefDescription;
    this.fullDescription = fullDescription;
    this.price = price;
    this.category = category;
    this.seller = seller;
    this.location = location;
    this.buyer = buyer;
  }

  public User getBuyer() {
    return buyer;
  }

  public void setBuyer(User buyer) {
    this.buyer = buyer;
  }

  public Double getPrice() {
    return price;
  }

  public Long getId() {
    return id;
  }

  public String getBriefDescription() {
    return briefDescription;
  }

  public String getFullDescription() {
    return fullDescription;
  }

  public String getName() {
    return name;
  }

  public Status getStatus() {
        return status;
    }

  public void setBriefDescription(String briefDescription) {
    this.briefDescription = briefDescription;
  }


  public void setId(Long id) {
    this.id = id;
  }

  public void setStatus(Status status) {
            this.status = status;
        }

  public void setFullDescription(String fullDescription) {
    this.fullDescription = fullDescription;
  }

  public void setName(String name) {
    this.name = name;
  }

  public void setPrice(double price) {
    this.price = price;
  }

  public Category getCategory() {
    return category;
  }

  public void setCategory(Category category) {
    this.category = category;
  }

  public Location getLocation() {
    return location;
  }

  public void setLocation(Location location) {
    this.location = location;
  }

  public User getSeller() {
    return seller;
  }

  public void setSeller(User seller) {
    this.seller = seller;
  }
}

