package no.ntnu.aganBackend.model.entity.user;

import java.time.LocalDateTime;

import jakarta.persistence.*;

/**
 * The type User search history.
 */
@Entity
@Table(name = "user_search_history")
public class UserSearchHistory {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(name = "user_id")
    private Integer userId;

    @Column(name = "search_query")
    private String searchQuery;

    @Column(name = "search_timestamp")
    private LocalDateTime searchTimestamp;

    @ManyToOne
    @JoinColumn(name = "user_id", insertable = false, updatable = false)
    private User user;

    public UserSearchHistory() {
    }
  /**
   * Instantiates a new User search history.
   *
   * @param id              the id
   * @param userId          the user id
   * @param searchQuery     the search query
   * @param searchTimestamp the search timestamp
   * @param user            the user
   */
  public UserSearchHistory(Integer id, Integer userId, String searchQuery, LocalDateTime searchTimestamp, User user) {
    this.id = id;
    this.userId = userId;
    this.searchQuery = searchQuery;
    this.searchTimestamp = searchTimestamp;
    this.user = user;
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
   * Gets search timestamp.
   *
   * @return the search timestamp
   */
  public LocalDateTime getSearchTimestamp() {
    return searchTimestamp;
  }

  /**
   * Sets search timestamp.
   *
   * @param searchTimestamp the search timestamp
   */
  public void setSearchTimestamp(LocalDateTime searchTimestamp) {
    this.searchTimestamp = searchTimestamp;
  }

  /**
   * Gets search query.
   *
   * @return the search query
   */
  public String getSearchQuery() {
    return searchQuery;
  }

  /**
   * Sets search query.
   *
   * @param searchQuery the search query
   */
  public void setSearchQuery(String searchQuery) {
    this.searchQuery = searchQuery;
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
}