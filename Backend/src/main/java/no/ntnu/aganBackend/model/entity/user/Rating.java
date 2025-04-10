package no.ntnu.aganBackend.model.entity.user;

import jakarta.persistence.*;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import no.ntnu.aganBackend.model.entity.item.Item;

import java.sql.Timestamp;

/**
 * The type Rating.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "ratings")
public class Rating {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  @Schema(description = "The auto-generated rating ID")
  private Long id;

  @Column(nullable = false)
  @Schema(description = "The rating score (1-5 stars)")
  private Integer score;

  @Column(length = 500)
  @Schema(description = "Optional comment for the rating")
  private String comment;

  @Column(nullable = false)
  @Schema(description = "When the rating was submitted")
  private Timestamp ratingDate;

  @ManyToOne
  @JoinColumn(name = "buyer_id", nullable = false)
  @Schema(description = "The user who made the purchase")
  private User buyer;

  @ManyToOne
  @JoinColumn(name = "seller_id", nullable = false)
  @Schema(description = "The user who sold the item")
  private User seller;

  @ManyToOne
  @JoinColumn(name = "item_id", nullable = false)
  @Schema(description = "The item that was rated")
  private Item item;
}