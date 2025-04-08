package no.ntnu.aganBackend.persistence.dto.update;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class UpdateItemRequestDTO {

    @NotBlank(message = "Item ID is required")
    private Long itemId;

    @NotBlank(message = "Name is required")
    private String name;

    @NotBlank(message = "Brief description is required")
    private String briefDescription;

    @NotBlank(message = "Full  description is required")
    private String fullDescription;

    @NotBlank(message = "Price is required")
    private Double price;

    @NotBlank(message = "Category ID is required")
    private Long categoryId;

    private String imageUrl;

  public Long getItemId() {
    return itemId;
  }

  public void setItemId(Long itemId) {
    this.itemId = itemId;
  }

  public String getName() {
    return name;
  }

  public void setName(String name) {
    this.name = name;
  }

  public String getFull_description() {
    return fullDescription;
  }

  public void setFull_description(String full_description) {
    this.fullDescription = full_description;
  }

  public String getBrief_description() {
    return briefDescription;
  }

  public void setBrief_description(String brief_description) {
    this.briefDescription = brief_description;
  }

  public Double getPrice() {
    return price;
  }

  public void setPrice(Double price) {
    this.price = price;
  }

  public Long getCategoryId() {
    return categoryId;
  }

  public void setCategoryId(Long categoryId) {
    this.categoryId = categoryId;
  }

  public String getImageUrl() {
    return imageUrl;
  }

  public void setImageUrl(String imageUrl) {
    this.imageUrl = imageUrl;
  }
}
