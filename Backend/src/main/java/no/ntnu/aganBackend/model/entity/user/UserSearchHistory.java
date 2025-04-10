package no.ntnu.aganBackend.model.entity.user;

import java.time.LocalDateTime;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import io.swagger.v3.oas.annotations.media.Schema;

/**
   * The type User search history.
   */
  @Getter
  @Setter
  @NoArgsConstructor
  @AllArgsConstructor
  @Entity
  @Table(name = "user_search_history")
  public class UserSearchHistory {

      @Id
      @GeneratedValue(strategy = GenerationType.IDENTITY)
      @Schema(description = "The auto-generated search history ID")
      private Integer id;

      @Column(name = "user_id")
      @Schema(description = "The ID of the user who performed the search")
      private Integer userId;

      @Column(name = "search_query")
      @Schema(description = "The search query text")
      private String searchQuery;

      @Column(name = "search_timestamp")
      @Schema(description = "The timestamp when the search was performed")
      private LocalDateTime searchTimestamp;

      @ManyToOne
      @JoinColumn(name = "user_id", insertable = false, updatable = false)
      @Schema(description = "The user who performed the search")
      private User user;
  }