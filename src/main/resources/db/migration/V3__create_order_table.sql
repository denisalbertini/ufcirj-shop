CREATE TABLE "order" (
  id UUID PRIMARY KEY DEFAULT uuidv7(),
  order_number BIGINT NOT NULL UNIQUE,
  date TIMESTAMP NOT NULL,
  total DECIMAL(15,2) NOT NULL,
  user_id UUID NOT NULL,
  CONSTRAINT fk_order_user FOREIGN KEY (user_id) REFERENCES "user"(id)
);

CREATE TABLE order_item (
  id UUID PRIMARY KEY DEFAULT uuidv7(),
  quantity INT NOT NULL,
  subtotal DECIMAL(15,2) NOT NULL, 
  product_id UUID NOT NULL,
  order_id UUID NOT NULL,
  CONSTRAINT fk_item_product FOREIGN KEY (product_id) REFERENCES product(id),
  CONSTRAINT fk_item_order FOREIGN KEY (order_id) REFERENCES "order"(id)
);
