package no.ntnu.aganBackend.model.entity.item;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(name = "location")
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
  @Schema(description = "Country  of the location", example = "Norway")
  private String country;
  @Schema(description = "Area code of the location", example = "123")
  private String areaCode;

  public Location() {
  }

  public Location(Long id, String longitude, String latitude, String address, String city,
                  String country, String areaCode) {
    this.id = id;
    this.longitude = longitude;
    this.latitude = latitude;
    this.address = address;
    this.city = city;
    this.country = country;
    this.areaCode = areaCode;
  }


  public String getLongitude() {
    return longitude;
  }

  public void setLongitude(String longitude) {
    this.longitude = longitude;
  }

  public String getLatitude() {
    return latitude;
  }

  public void setLatitude(String latitude) {
    this.latitude = latitude;
  }

  public Long getId() {
    return id;
  }

  public void setId(Long id) {
    this.id = id;
  }

}
