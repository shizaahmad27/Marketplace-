package no.ntnu.aganBackend.service.user;

import no.ntnu.aganBackend.model.entity.user.User;
import no.ntnu.aganBackend.persistence.repository.user.UserRepository;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

@Service
public class UserService {
    private final UserRepository userRepository;

    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public Map<String, Object> getUserById(Long userId) {
        User user = userRepository.findUserById(userId);
        if (user == null) {
            return null;
        }

        Map<String, Object> userData = new HashMap<>();
        userData.put("id", user.getId());
        userData.put("firstname", user.getFirstname());
        userData.put("lastname", user.getLastname());

        return userData;
    }
}