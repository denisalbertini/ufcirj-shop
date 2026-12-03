package com.ufcirj.shop.session;

import org.springframework.stereotype.Component;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;

@Component
public class Session {

  private final HttpServletRequest request;

  protected Session(HttpServletRequest request) {
    this.request = request;
  }

  private HttpSession getHttpSession() {
    return this.request.getSession();
  }

  public Object getAttribute(String key) {
    return this.getHttpSession().getAttribute(key);
  }

  public void setAttribute(String key, Object attribute) {
    this.getHttpSession().setAttribute(key, attribute);
  }

  public void close() {
    this.getHttpSession().invalidate();
  }
}
