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
    Object rawUserId = this.session.getAttribute(UserConstants.USER_ID_SESSION_KEY);

    if (rawUserId instanceof UUID) {
      throw new HttpException(HttpStatus.BAD_REQUEST, UserMessages.LOGGED_IN_ALREADY);
    }

    Optional<User> userRecord =
        this.userRepository.findByRegistrationOrEmail(identifier, identifier);

    if (userRecord.isEmpty()
        || !this.passwordEncoder.matches(password, userRecord.get().getPassword())) {
      throw new HttpException(HttpStatus.BAD_REQUEST, UserMessages.INVALID_CREDENTIALS);
    }

    this.session.setAttribute(UserConstants.USER_ID_SESSION_KEY, userRecord.get().getId());
  }

  public void logout() {
    Object rawUserId = this.session.getAttribute(UserConstants.USER_ID_SESSION_KEY);

    if (rawUserId == null) {
      throw new HttpException(HttpStatus.BAD_REQUEST, UserMessages.NO_USER_LOGGED_IN);
    }

    this.session.close();
  }

  public User getActiveUser() {
    Object rawUserId = this.session.getAttribute(UserConstants.USER_ID_SESSION_KEY);

    if (!(rawUserId instanceof UUID userId)) {
      throw new HttpException(HttpStatus.NOT_FOUND, UserMessages.NO_USER_LOGGED_IN);
    }

    return this.userRepository.findById(userId).get();
  }
}
