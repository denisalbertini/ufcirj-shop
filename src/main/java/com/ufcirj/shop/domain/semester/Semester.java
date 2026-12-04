package com.ufcirj.shop.domain.semester;

import org.springframework.http.HttpStatus;

import com.ufcirj.shop.exception.HttpException;

public class Semester {

  private int year;
  private int half;

  protected Semester() {
  }

  private Semester(int year, int half) {
    this.year = year;
    this.half = half;
  }

  public static Semester of(int year, int half) {
    if (half != 1 && half != 2) {
      throw new HttpException(HttpStatus.BAD_REQUEST, SemesterMessages.INVALID_HALF);
    }

    return new Semester(year, half);
  }

  public int getYear() {
    return year;
  }

  public int getHalf() {
    return half;
  }
}
