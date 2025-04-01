package no.ntnu.aganBackend.controller;

import io.swagger.v3.oas.annotations.Operation;
import java.util.List;
import java.util.Map;
import no.ntnu.aganBackend.service.UserAuthService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
  private UserAuthService userAuthService;

  @Operation(summary = "Sign in a user")
  @PostMapping("/signIn")
  public ResponseEntity<String> signIn(List<Map<String, String>> signInInfo) {
    try {
      userAuthService.registerUser(signInInfo.getFirst().get("firstname"),
          signInInfo.getFirst().get("lastname"), signInInfo.getFirst().get("username"),
          signInInfo.getFirst().get("password"), signInInfo.getFirst().get("email")
      );

      return ResponseEntity.ok("User registered successfully");
    } catch (Exception e) {
      return ResponseEntity.badRequest().body("Could not register user" + e.getMessage());
    }
  }

}
