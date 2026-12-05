package com.ufcirj.shop.session;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Component;

@Component
public class Session {
  private final HttpServletRequest request;

  protected Session(HttpServletRequest request) {
    this.request = request;
  }

  private HttpSession getHttpSession() {
    return request.getSession();
  }

  public Object getAttribute(String key) {
    return getHttpSession().getAttribute(key);
  }

  public void setAttribute(String key, Object attribute) {
    getHttpSession().setAttribute(key, attribute);
  }

  public void close() {
    getHttpSession().invalidate();
  }
}
