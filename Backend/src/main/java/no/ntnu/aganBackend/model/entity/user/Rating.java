package no.ntnu.aganBackend.model.entity.user;

import jakarta.persistence.*;
import no.ntnu.aganBackend.model.entity.item.Item;

import java.sql.Timestamp;

/**
 * The type Rating.
 */
@Entity
@Table(name = "ratings")
public class Rating {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column(nullable = false)
  private Integer score; // 1-5 star rating

  @Column(length = 500)
  private String comment;

  @Column(nullable = false)
  private Timestamp ratingDate;

  @ManyToOne
  @JoinColumn(name = "buyer_id", nullable = false)
  private User buyer;

  @ManyToOne
  @JoinColumn(name = "seller_id", nullable = false)
  private User seller;

  @ManyToOne
  @JoinColumn(name = "item_id", nullable = false)
  private Item item;

  /**
   * Instantiates a new Rating.
   */
  public Rating() {
    }

  /**
   * Instantiates a new Rating.
   *
   * @param id         the id
   * @param score      the score
   * @param comment    the comment
   * @param ratingDate the rating date
   * @param buyer      the buyer
   * @param seller     the seller
   * @param item       the item
   */
  public Rating(Long id, Integer score, String comment, Timestamp ratingDate, User buyer, User seller, Item item) {
    this.id = id;
    this.score = score;
    this.comment = comment;
    this.ratingDate = ratingDate;
    this.buyer = buyer;
    this.seller = seller;
    this.item = item;
  }

  /**
   * Gets id.
   *
   * @return the id
   */
  public Long getId() {
    return id;
  }

  /**
   * Sets id.
   *
   * @param id the id
   */
  public void setId(Long id) {
    this.id = id;
  }

  /**
   * Gets item.
   *
   * @return the item
   */
  public Item getItem() {
    return item;
  }

  /**
   * Sets item.
   *
   * @param item the item
   */
  public void setItem(Item item) {
    this.item = item;
  }

  /**
   * Gets seller.
   *
   * @return the seller
   */
  public User getSeller() {
    return seller;
  }

  /**
   * Sets seller.
   *
   * @param seller the seller
   */
  public void setSeller(User seller) {
    this.seller = seller;
  }

  /**
   * Gets buyer.
   *
   * @return the buyer
   */
  public User getBuyer() {
    return buyer;
  }

  /**
   * Sets buyer.
   *
   * @param buyer the buyer
   */
  public void setBuyer(User buyer) {
    this.buyer = buyer;
  }

  /**
   * Gets rating date.
   *
   * @return the rating date
   */
  public Timestamp getRatingDate() {
    return ratingDate;
  }

  /**
   * Sets rating date.
   *
   * @param ratingDate the rating date
   */
  public void setRatingDate(Timestamp ratingDate) {
    this.ratingDate = ratingDate;
  }

  /**
   * Gets comment.
   *
   * @return the comment
   */
  public String getComment() {
    return comment;
  }

  /**
   * Sets comment.
   *
   * @param comment the comment
   */
  public void setComment(String comment) {
    this.comment = comment;
  }

  /**
   * Gets score.
   *
   * @return the score
   */
  public Integer getScore() {
    return score;
  }

  /**
   * Sets score.
   *
   * @param score the score
   */
  public void setScore(Integer score) {
    this.score = score;
  }
}