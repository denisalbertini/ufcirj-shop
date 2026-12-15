INSERT INTO promotion (id, description, discount) VALUES
('518bb7dd-2dac-4c63-9131-d754443596c9', 'Black Friday', 0.2),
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
  '/src/img/bone_turismo.webp', 
  60, 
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
),
(
  '3fe39597-8365-4556-b241-052478325498', 
  'Jacket', 
  '/src/img/jacket.webp', 
  35, 
  95, 
  '2024-1', 
  159.90, 
  (SELECT id FROM promotion WHERE description = 'Black Friday')
),
(
  '517ee811-d9db-41ea-933c-70abbb252ea8', 
  'Shorts', 
  '/src/img/shorts.webp', 
  90, 
  270, 
  '2024-2', 
  79.90, 
  NULL
),
(
  'b560099f-0493-4876-a851-ee142c2297dc', 
  'Bracelet', 
  '/src/img/bracelet.webp', 
  70, 
  310, 
  '2024-1', 
  15.90, 
  (SELECT id FROM promotion WHERE description = 'Monday Sale')
),
(
  'c2547a1b-f88e-4244-afd2-41ad2601628a', 
  'Slipers', 
  '/src/img/slipers.webp', 
  8, 
  390, 
  '2023-2', 
  49.90, 
  NULL
),
(
  '5e0fc44b-2bf6-4225-b2da-c112f9074720', 
  'Hoodie', 
  '/src/img/hoodie.webp', 
  65, 
  205, 
  '2024-1', 
  89.90, 
  NULL
),
(
  '210f24dd-df02-412a-adbe-57dbbf99925b', 
  'Pin', 
  '/src/img/pin.webp', 
  45, 
  140, 
  '2024-2', 
  6.99, 
  (SELECT id FROM promotion WHERE description = 'Black Friday')
);
