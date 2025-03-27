package no.ntnu.aganBackend.security;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import no.ntnu.aganBackend.security.JwtAuthenticationFilter;
import no.ntnu.aganBackend.utils.JwtTokenUtil;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;


@SpringBootTest
@ActiveProfiles("test")
@WebMvcTest
public class SecurityConfigTest {

  @Autowired
  private MockMvc mockMvc;

  @MockBean
  private JwtTokenUtil jwtTokenUtil;

  @MockBean
  private UserDetailsService userDetailsService;

  // You may need to add a dummy controller for testing public endpoints
/*
  @Test
  public void testPublicEndpoints() throws Exception {
    mockMvc.perform(get("/login"))
            .andExpect(status().isOk());
    mockMvc.perform(get("/register"))
            .andExpect(status().isOk());
  }*/

  @Test
  public void testProtectedEndpoint() throws Exception {
    mockMvc.perform(get("/protected"))
            .andExpect(status().isUnauthorized());
  }
}
