package no.ntnu.aganBackend.repository;

import no.ntnu.aganBackend.persistence.repository.content.image.ImageRepository;
import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

@SpringBootTest
@ActiveProfiles("test")
public class ImageRepositoryTest {
  @Autowired
  private ImageRepository repository;

  @BeforeEach
  void setUp() {

  }


}
