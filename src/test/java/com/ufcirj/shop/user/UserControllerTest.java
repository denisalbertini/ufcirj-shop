package com.ufcirj.shop.user;

import com.ufcirj.shop.domain.money.Money;
import com.ufcirj.shop.domain.student.Student;
import com.ufcirj.shop.domain.user.User;
import com.ufcirj.shop.domain.user.UserController;
import com.ufcirj.shop.domain.user.UserLoginData;
import com.ufcirj.shop.domain.user.UserService;
import java.math.BigDecimal;
import org.junit.jupiter.api.Test;
import org.mockito.BDDMockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import org.springframework.test.web.servlet.result.MockMvcResultMatchers;
import tools.jackson.databind.ObjectMapper;

@WebMvcTest(UserController.class)
public class UserControllerTest {
  @Autowired
  private MockMvc mockMvc;
  @Autowired
  private ObjectMapper objectMapper;
  @MockitoBean
  private UserService userService;

  @Test
  void itShouldNotLoginWithBlanckIdentifier() throws Exception {
    UserLoginData userLoginData = new UserLoginData("", "password");

    mockMvc
      .perform(MockMvcRequestBuilders
        .post("/users/login")
        .contentType(MediaType.APPLICATION_JSON)
        .content(objectMapper.writeValueAsString(userLoginData))
      )
      .andExpect(MockMvcResultMatchers.status().isBadRequest())
      .andExpect(MockMvcResultMatchers
        .jsonPath("$.status")
        .value(HttpStatus.BAD_REQUEST.toString())
      );
  }

  @Test
  void itShouldNotLoginWithBlanckIPassword() throws Exception {
    UserLoginData userLoginData = new UserLoginData("identifier", "");

    mockMvc
      .perform(MockMvcRequestBuilders
        .post("/users/login")
        .contentType(MediaType.APPLICATION_JSON)
        .content(objectMapper.writeValueAsString(userLoginData))
      )
      .andExpect(MockMvcResultMatchers.status().isBadRequest())
      .andExpect(MockMvcResultMatchers
        .jsonPath("$.status")
        .value(HttpStatus.BAD_REQUEST.toString())
      );
  }

  @Test
  void itShouldLoginWithValidData() throws Exception {
    UserLoginData userLoginData = new UserLoginData("identifier", "password");

    mockMvc
      .perform(MockMvcRequestBuilders
        .post("/users/login")
        .contentType(MediaType.APPLICATION_JSON)
        .content(objectMapper.writeValueAsString(userLoginData))
      )
      .andExpect(MockMvcResultMatchers.status().isNoContent());
  }

  @Test
  void itShouldLogout() throws Exception {
    mockMvc
      .perform(MockMvcRequestBuilders.post("/users/logout"))
      .andExpect(MockMvcResultMatchers.status().isNoContent());
  }

  @Test
  void itShouldReturnTheActiveUser() throws Exception {
    User user =
        Student.of(
            "name",
            "surname",
            "registration",
            "email",
            "password",
            Money.of(BigDecimal.ZERO)
    );

    BDDMockito.given(userService.getActiveUser()).willReturn(user);

    mockMvc
      .perform(MockMvcRequestBuilders.get("/users/active"))
      .andExpect(MockMvcResultMatchers.status().isOk())
      .andExpect(MockMvcResultMatchers.jsonPath("$.name").value(user.getName()))
      .andExpect(MockMvcResultMatchers.jsonPath("$.surname").value(user.getSurname()))
      .andExpect(MockMvcResultMatchers.jsonPath("$.registration").value(user.getRegistration()))
      .andExpect(MockMvcResultMatchers.jsonPath("$.email").value(user.getEmail()))
      .andExpect(MockMvcResultMatchers.jsonPath("$.password").value(user.getPassword()));
  }
}
