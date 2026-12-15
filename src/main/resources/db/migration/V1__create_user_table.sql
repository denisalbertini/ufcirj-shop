CREATE TYPE user_role AS ENUM ('Student', 'Employee');

CREATE TABLE "user" (
  id UUID PRIMARY KEY DEFAULT uuidv7(),
  name VARCHAR(50) NOT NULL,
  surname VARCHAR(100) NOT NULL,
  registration VARCHAR(11) NOT NULL UNIQUE,
  email VARCHAR(100) NOT NULL UNIQUE,
  password VARCHAR(255) NOT NULL, 
  balance DECIMAL(15, 2) NOT NULL, 
  role user_role NOT NULL
);
