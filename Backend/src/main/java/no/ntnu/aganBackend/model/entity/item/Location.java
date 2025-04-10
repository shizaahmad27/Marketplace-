package no.ntnu.aganBackend.model.entity.item;

  import io.swagger.v3.oas.annotations.media.Schema;
  import jakarta.persistence.Entity;
  import jakarta.persistence.Id;
  import jakarta.persistence.Table;
  import lombok.AllArgsConstructor;
  import lombok.Builder;
  import lombok.Getter;
  import lombok.NoArgsConstructor;
  import lombok.Setter;

  /**
   * Entity representing a location.
   */
  @Getter
  @Setter
  @NoArgsConstructor
  @AllArgsConstructor
  @Builder
  @Entity
  @Table(name = "location")
  @Schema(description = "Entity representing a location")
  public class Location {
    @Id
    @Schema(description = "Unique identifier for the location", example = "1")
    private Long id;

    @Schema(description = "Longitude of the location", example = "10.123456")
    private String longitude;

    @Schema(description = "Latitude of the location", example = "59.123456")
    private String latitude;

    @Schema(description = "Street address of the location", example = "123 Main St")
    private String address;

    @Schema(description = "City of the location", example = "Oslo")
    private String city;

    @Schema(description = "Country of the location", example = "Norway")
    private String country;

    @Schema(description = "Area code of the location", example = "123")
    private String areaCode;
  }