package no.ntnu.aganBackend.model;

import jakarta.persistence.*;
import java.sql.Timestamp;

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

    public Rating() {
    }

  public Rating(Long id, Integer score, String comment, Timestamp ratingDate, User buyer, User seller, Item item) {
    this.id = id;
    this.score = score;
    this.comment = comment;
    this.ratingDate = ratingDate;
    this.buyer = buyer;
    this.seller = seller;
    this.item = item;
  }

  public Long getId() {
    return id;
  }

  public void setId(Long id) {
    this.id = id;
  }

  public Item getItem() {
    return item;
  }

  public void setItem(Item item) {
    this.item = item;
  }

  public User getSeller() {
    return seller;
  }

  public void setSeller(User seller) {
    this.seller = seller;
  }

  public User getBuyer() {
    return buyer;
  }

  public void setBuyer(User buyer) {
    this.buyer = buyer;
  }

  public Timestamp getRatingDate() {
    return ratingDate;
  }

  public void setRatingDate(Timestamp ratingDate) {
    this.ratingDate = ratingDate;
  }

  public String getComment() {
    return comment;
  }

  public void setComment(String comment) {
    this.comment = comment;
  }

  public Integer getScore() {
    return score;
  }

  public void setScore(Integer score) {
    this.score = score;
  }
}