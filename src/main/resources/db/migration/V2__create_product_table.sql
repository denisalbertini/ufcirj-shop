CREATE TABLE Promotion (
  id UUID PRIMARY KEY DEFAULT uuidv7(),
  description VARCHAR(100) NOT NULL,
  discount DECIMAL(5, 2) NOT NULL
);

CREATE TABLE Product (
  id UUID PRIMARY KEY DEFAULT uuidv7(),
  name VARCHAR(100) NOT NULL UNIQUE,
  image_url VARCHAR(255) NOT NULL,
  stock INT NOT NULL,
  total_units_sold INT NOT NULL,
  release VARCHAR(6) NOT NULL,
  price DECIMAL(15, 2) NOT NULL,
  promotion_id UUID,
  CONSTRAINT fk_product_promotion FOREIGN KEY (promotion_id) REFERENCES Promotion(id)
);
