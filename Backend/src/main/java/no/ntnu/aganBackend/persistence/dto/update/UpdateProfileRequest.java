package no.ntnu.aganBackend.persistence.dto.update;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class UpdateProfileRequest {
  @NotBlank(message = "First name is required")
  private String firstname;

  @NotBlank(message = "Last name is required")
  private String lastname;

  @NotBlank(message = "Username is required")
  private String username;

  private String currentPassword;
  private String newPassword;
  private String confirmPassword;
}
