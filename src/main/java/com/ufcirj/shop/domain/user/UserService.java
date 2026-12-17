package com.ufcirj.shop.domain.user;

import com.ufcirj.shop.exception.HttpException;
import com.ufcirj.shop.session.Session;
import java.util.Optional;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.argon2.Argon2PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class UserService {
  private final UserRepository userRepository;
  private final Session session;
  private final Argon2PasswordEncoder passwordEncoder;

  public UserService(UserRepository userRepository, Session session) {
    this.userRepository = userRepository;
    this.session = session;
    this.passwordEncoder = Argon2PasswordEncoder.defaultsForSpringSecurity_v5_8();
  }

  public void login(String identifier, String password) {
    Object rawUserId = session.getAttribute(UserConstants.SESSION_KEY);

    if (rawUserId instanceof String) {
      throw new HttpException(HttpStatus.BAD_REQUEST, UserMessages.LOGGED_IN_ALREADY);
    }

    Optional<User> userRecord = userRepository.findByRegistrationOrEmail(identifier, identifier);

    if (userRecord.isEmpty()
        || !passwordEncoder.matches(password, userRecord.get().getPassword())) {
      throw new HttpException(HttpStatus.BAD_REQUEST, UserMessages.INVALID_CREDENTIALS);
    }

    session.setAttribute(UserConstants.SESSION_KEY, userRecord.get().getId().toString());
  }

  public void logout() {
    Object rawUserId = session.getAttribute(UserConstants.SESSION_KEY);

    if (rawUserId == null) {
      throw new HttpException(HttpStatus.BAD_REQUEST, UserMessages.NO_USER_LOGGED_IN);
    }

    session.close();
  }

  public User getActiveUser() {
    Object rawUserId = session.getAttribute(UserConstants.SESSION_KEY);

    if (!(rawUserId instanceof String userId)) {
      throw new HttpException(HttpStatus.NOT_FOUND, UserMessages.NO_USER_LOGGED_IN);
    }

    return userRepository.findById(UUID.fromString(userId)).get();
  }
}
