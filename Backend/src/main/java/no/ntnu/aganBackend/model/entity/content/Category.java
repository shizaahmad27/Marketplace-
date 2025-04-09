package no.ntnu.aganBackend.model.entity.content;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "categories")
public class Category {

  @Id
  @Schema(description = "The auto incremented category id")
  private Long id;
  @Schema(description = "The name of the category")
  private String name;
  @Schema(description = "The description of the category")
  private String description;

  /**
   * The constructor for the Category class with default values
   */
  public Category() {
  }

  /**
   * The constructor for the Category class with specified values
   *
   * @param id          the id
   * @param name        the name
   * @param description the description
   */
  public Category(Long id, String name, String description) {
    this.id = id;
    this.name = name;
    this.description = description;
  }

  /**
   * Get the id of the category
   *
   * @return the id of the category
   */
  public Long getId() {
    return id;
  }

  /**
   * Set the id of the category
   *
   * @param id the id of the category
   */
  public void setId(Long id) {
    this.id = id;
  }

  /**
   * Get the name of the category
   *
   * @return the name of the category
   */
  public String getName() {
    return name;
  }

  /**
   * Set the name of the category
   *
   * @param name the name of the category
   */
  public void setName(String name) {
    this.name = name;
  }

  /**
   * Get the description of the category
   *
   * @return the description of the category
   */
  public String getDescription() {
    return description;
  }

  /**
   * Set the description of the category
   *
   * @param description the description of the category
   */
  public void setDescription(String description) {
    this.description = description;
  }
}
