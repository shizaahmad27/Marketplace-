package no.ntnu.aganBackend.service.user;

import no.ntnu.aganBackend.model.entity.user.User;
import no.ntnu.aganBackend.persistence.exceptions.UserNotFoundException;
import no.ntnu.aganBackend.persistence.repository.user.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.HashMap;
import java.util.Map;

/**
 * <h3>UserService</h3>
 * <p>Service responsible for user-related business logic.</p>
 *
 * Responsibility: Manages user operations and acts as an intermediary between
 * controllers and the user repository.
 *
 * @see {@code User} The entity class this service manages
 * @see {@code UserRepository} The repository this service uses for data access
 * @see {@code UserDTO} Data transfer object used to expose user data
 */
@Service
public class UserService {

    /**
     * Logger for logging messages
     */
    private static final org.slf4j.Logger logger = org.slf4j.LoggerFactory.getLogger(UserService.class);

    /**
     * User repository for accessing user data
     */
    private final UserRepository userRepository;

    /**
     * Constructs a new UserService with the necessary dependencies.
     *
     * @param userRepository the user repository
     */

    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }


    /**
     * Retrieves a user by their ID and transforms it to a DTO.
     *
     * @param userId the ID of the user to retrieve
     * @return the user data transfer object
     * @throws ResponseStatusException with NOT_FOUND if user doesn't exist
     */
    public Map<String, Object> getUserById(Long userId) {
      try {
        User user = userRepository.findUserById(userId);
        if (user == null) {
            return null;
        }

        Map<String, Object> userData = new HashMap<>();
        userData.put("id", user.getId());
        userData.put("firstname", user.getFirstname());
        userData.put("lastname", user.getLastname());

        return userData;
      } catch (UserNotFoundException e) {
        logger.error("User not found: " + userId, e);
      }
      return null;
    }
}