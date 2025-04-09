package no.ntnu.aganBackend.persistence.dto.update;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * <h3>UpdateItemRequestDTO</h3>
 * <p>Data Transfer Object that carries item update information from client to server.</p>
 *
 * Responsibility: Encapsulates all fields needed to update an existing item, with validation constraints.
 *
 * @see {@code Item} The entity class this DTO is mapped to
 * @see {@code ItemController} The controller that processes this DTO
 * @see {@code ItemService} The service that handles business logic with this DTO
 */
@Data
public class UpdateItemRequestDTO {

    /**
     * The unique identifier of the item to be updated.
     * Must reference an existing item in the database.
     */
    @NotBlank(message = "Item ID is required")
    private Long itemId;

    /**
     * The updated name of the item.
     * Cannot be blank.
     */
    @NotBlank(message = "Name is required")
    private String name;

    /**
     * A short description of the item that appears in listings.
     * Cannot be blank.
     */
    @NotBlank(message = "Brief description is required")
    private String briefDescription;

    /**
     * Detailed description of the item including all relevant information.
     * Cannot be blank.
     */
    @NotBlank(message = "Full description is required")
    private String fullDescription;

    /**
     * The price of the item in the store's currency.
     * Cannot be blank.
     */
    @NotBlank(message = "Price is required")
    private Double price;

    /**
     * The category ID to which this item belongs.
     * Must reference an existing category in the database.
     */
    @NotBlank(message = "Category ID is required")
    private Long categoryId;

    /**
     * URL to the image representing this item.
     * Optional field - can be null.
     */
    private String imageUrl;

    /**
     * Gets the item ID.
     *
     * @return the item ID
     */
    public Long getItemId() {
        return itemId;
    }

    /**
     * Sets the item ID.
     *
     * @param itemId the item ID to set
     */
    public void setItemId(Long itemId) {
        this.itemId = itemId;
    }

    /**
     * Gets the item name.
     *
     * @return the item name
     */
    public String getName() {
        return name;
    }

    /**
     * Sets the item name.
     *
     * @param name the name to set
     */
    public void setName(String name) {
        this.name = name;
    }

    /**
     * Gets the full description of the item.
     * Note: Method name does not follow Java conventions.
     *
     * @return the full description
     */
    public String getFull_description() {
        return fullDescription;
    }

    /**
     * Sets the full description of the item.
     * Note: Method name does not follow Java conventions.
     *
     * @param full_description the full description to set
     */
    public void setFull_description(String full_description) {
        this.fullDescription = full_description;
    }

    /**
     * Gets the brief description of the item.
     * Note: Method name does not follow Java conventions.
     *
     * @return the brief description
     */
    public String getBrief_description() {
        return briefDescription;
    }

    /**
     * Sets the brief description of the item.
     * Note: Method name does not follow Java conventions.
     *
     * @param brief_description the brief description to set
     */
    public void setBrief_description(String brief_description) {
        this.briefDescription = brief_description;
    }

    /**
     * Gets the price of the item.
     *
     * @return the price
     */
    public Double getPrice() {
        return price;
    }

    /**
     * Sets the price of the item.
     *
     * @param price the price to set
     */
    public void setPrice(Double price) {
        this.price = price;
    }

    /**
     * Gets the category ID of the item.
     *
     * @return the category ID
     */
    public Long getCategoryId() {
        return categoryId;
    }

    /**
     * Sets the category ID of the item.
     *
     * @param categoryId the category ID to set
     */
    public void setCategoryId(Long categoryId) {
        this.categoryId = categoryId;
    }

    /**
     * Gets the image URL of the item.
     *
     * @return the image URL
     */
    public String getImageUrl() {
        return imageUrl;
    }

    /**
     * Sets the image URL of the item.
     *
     * @param imageUrl the image URL to set
     */
    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
    }
}