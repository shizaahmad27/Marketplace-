package no.ntnu.aganBackend.model;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import io.swagger.v3.oas.annotations.media.Schema;

/**
 * This class represents a user
 */
@Entity
@Table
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
  private Enum role;

  /**
   * The constructor for the user with default values
   */
  public User () {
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
              String password,  String email, Enum role) {
    this.id = id;
    this.firstname = firstname;
    this.lastname = lastname;
    this.username = username;
    this.password = password;
    this.email = email;
    this.role = role;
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
   * Gets id.
   *
   * @return the id
   */
  public Long getId() {
    return id;
  }

  /**
   * Gets firstname.
   *
   * @return the firstname
   */
  public String getFirstname() {
    return firstname;
  }

  /**
   * Sets firstname.
   *
   * @param firstname the firstname
   */
  public void setFirstname(String firstname) {
    this.firstname = firstname;
  }

  /**
   * Gets lastname.
   *
   * @return the lastname
   */
  public String getLastname() {
    return lastname;
  }

  /**
   * Sets lastname.
   *
   * @param lastname the lastname
   */
  public void setLastname(String lastname) {
    this.lastname = lastname;
  }

  /**
   * Gets username.
   *
   * @return the username
   */
  public String getUsername() {
    return username;
  }

  /**
   * Sets username.
   *
   * @param username the username
   */
  public void setUsername(String username) {
    this.username = username;
  }

  /**
   * Gets password.
   *
   * @return the password
   */
  public String getPassword() {
    return password;
  }

  /**
   * Sets password.
   *
   * @param password the password
   */
  public void setPassword(String password) {
    this.password = password;
  }

  /**
   * Gets email.
   *
   * @return the email
   */
  public String getEmail() {
    return email;
  }

  /**
   * Sets email.
   *
   * @param email the email
   */
  public void setEmail(String email) {
    this.email = email;
  }

  /**
   * Gets role.
   *
   * @return the role
   */
  public Enum getRole() {
    return role;
  }

  /**
   * Sets role.
   *
   * @param role the role
   */
  public void setRole(Enum role) {
    this.role = role;
  }
}
