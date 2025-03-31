package no.ntnu.aganBackend.model;

import java.time.LocalDateTime;

import jakarta.persistence.*;

/**
 * The type Recommended item.
 */
@Entity
@Table(name = "recommended_items")
public class RecommendedItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(name = "user_id")
    private Integer userId;

    @Column(name = "item_id")
    private Integer itemId;

    @Column(name = "recommendation_date")
    private LocalDateTime recommendationDate;

    @ManyToOne
    @JoinColumn(name = "user_id", insertable = false, updatable = false)
    private User user;

    @ManyToOne
    @JoinColumn(name = "item_id", insertable = false, updatable = false)
    private Item item;

  /**
   * Instantiates a new Recommended item.
   */
  public RecommendedItem() {
    }

  /**
   * Instantiates a new Recommended item.
   *
   * @param id                 the id
   * @param userId             the user id
   * @param itemId             the item id
   * @param recommendationDate the recommendation date
   * @param user               the user
   * @param item               the item
   */
  public RecommendedItem(Integer id, Integer userId, Integer itemId, LocalDateTime recommendationDate, User user, Item item) {
        this.id = id;
        this.userId = userId;
        this.itemId = itemId;
        this.recommendationDate = recommendationDate;
        this.user = user;
        this.item = item;
    }

  /**
   * Gets id.
   *
   * @return the id
   */
  public Integer getId() {
    return id;
  }

  /**
   * Sets id.
   *
   * @param id the id
   */
  public void setId(Integer id) {
    this.id = id;
  }

  /**
   * Gets user id.
   *
   * @return the user id
   */
  public Integer getUserId() {
    return userId;
  }

  /**
   * Sets user id.
   *
   * @param userId the user id
   */
  public void setUserId(Integer userId) {
    this.userId = userId;
  }

  /**
   * Gets recommendation date.
   *
   * @return the recommendation date
   */
  public LocalDateTime getRecommendationDate() {
    return recommendationDate;
  }

  /**
   * Sets recommendation date.
   *
   * @param recommendationDate the recommendation date
   */
  public void setRecommendationDate(LocalDateTime recommendationDate) {
    this.recommendationDate = recommendationDate;
  }

  /**
   * Gets item id.
   *
   * @return the item id
   */
  public Integer getItemId() {
    return itemId;
  }

  /**
   * Sets item id.
   *
   * @param itemId the item id
   */
  public void setItemId(Integer itemId) {
    this.itemId = itemId;
  }

  /**
   * Gets user.
   *
   * @return the user
   */
  public User getUser() {
    return user;
  }

  /**
   * Sets user.
   *
   * @param user the user
   */
  public void setUser(User user) {
    this.user = user;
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
}
