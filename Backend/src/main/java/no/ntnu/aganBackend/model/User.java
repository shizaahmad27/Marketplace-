package no.ntnu.aganBackend.model;

import jakarta.persistence.*;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

/**
 * This class represents a user
 */
@Getter
@Setter
@Entity
@Table ( name = "users")
public class User {

  @Id
  @Schema(description = "The auto incremented user id")
  private Long id;

  @Schema(description = "The first name of the user")
  private String firstname;

  @Schema(description = "The last name of the user")
  private String lastname;

  @Schema(description = "The users username")
  private String username;

  @Schema(description = "The users password")
  private String password;

  @Schema(description = "The users email address")
  private String email;

  @Schema(description = "The users role")
  @Enumerated(EnumType.STRING)
  private Role role;

  @Schema(description = "The users profile picture")
  @OneToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "profile_picture_id")
  private Image profilePicture;

  /**
   * The constructor for the user with default values
   */
  public User() {
  }

  /**
   * The constructor for the User class with specified values
   *
   * @param id        the id
   * @param firstname the firstname
   * @param lastname  the lastname
   * @param username  the username
   * @param password  the password
   * @param email     the email
   * @param role      the role
   */
  public User(Long id, String firstname, String lastname, String username,
              String password, String email, Role role, Image profilePicture) {
    this.id = id;
    this.firstname = firstname;
    this.lastname = lastname;
    this.username = username;
    this.password = password;
    this.email = email;
    this.role = role;
    this.profilePicture = profilePicture;
  }


}
