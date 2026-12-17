INSERT INTO promotion (id, description, discount) VALUES
('518bb7dd-2dac-4c63-9131-d754443596c9', 'Black Friday', 0.25),
('35609774-d44b-4a95-be09-180326578f1f', 'Monday Sale', 0.1);

INSERT INTO product (id, name, image_url, stock, total_units_sold, release, price, promotion_id) VALUES
(
  '84490d7b-5f06-4443-b064-ef1cd76b9ced', 
  'Neko Shirt', 
  '/src/img/neko_shirt.webp', 
  120, 
  450, 
  '2024-1', 
  59.90, 
  NULL
),
(
  'ecfe344b-1437-4774-a4b5-580a2dc4ae7d', 
  'Black Jeans', 
  '/src/img/black_jeans.webp', 
  0, 
  320, 
  '2024-2', 
  129.90, 
  (SELECT id FROM promotion WHERE description = 'Black Friday')
),
(
  'f5441968-58c0-41d8-a1ae-fff78c5a94b7', 
  'White Cap', 
  '/src/img/white_cap.webp', 
  5, 
  210, 
  '2024-1', 
  60.90, 
  (SELECT id FROM promotion WHERE description = 'Monday Sale')
),
(
  '5c81a278-37e7-4d4f-959e-5f0fe3bc7264', 
  'Mug', 
  '/src/img/mug.webp', 
  0, 
  180, 
  '2023-2', 
  30.90, 
  NULL
);
