package com.ufcirj.shop.domain.order;

public class OrderMessages {
  public static final String CART_IS_EMPTY = "The cart is empty";
  public static final String INSUFFICIENT_BALANCE =
      "User balance is insufficient to plcae the order";
  public static final String ITEM_WAS_REMOVED =
      "An item was removed from the cart due to it being out of stock";
  public static final String ITEM_WAS_ALTERED =
      "An item's quantity was altered due to insufficient stock";
  public static final String NOT_FOUND = "Order not found";
}
