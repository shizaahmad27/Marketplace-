package no.ntnu.aganBackend.model.entity.content;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(name = "categories")
public class Category {

  @Id
  @Schema(description = "The auto incremented category id")
  private Long id;


  /**
   * -- GETTER --
   *  Get the name of the category
   *
   * @return the name of the category
   */
  @Getter
  @Schema(description = "The name of the category")
  private String name;


  @Schema(description = "The description of the category")
  private String description;


  @Schema(description = "The name of the icon to display with the category")
  private String iconName;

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
    * @param iconName    the name of the icon to display with the category
   */
  public Category(Long id, String name, String description, String iconName) {
    this.id = id;
    this.name = name;
    this.description = description;
    this.iconName = iconName;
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
