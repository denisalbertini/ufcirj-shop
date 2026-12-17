INSERT INTO "order" (id, order_number, date, total, user_id) VALUES 
(
  '9e8195ca-d190-46ac-8b24-cb49703e017b', 
  1797217200000, 
  '2026-12-14 00:00:00', 
  319.70, 
  'd4314882-012b-4b84-9626-4208f4ed8264'
), 
(
  '42acb306-9702-4574-81a0-d6855cfeb290', 
  1797303600000, 
  '2026-12-15 00:00:00', 
  214.50, 
  'd4314882-012b-4b84-9626-4208f4ed8264'
);

INSERT INTO order_item (id, quantity, subtotal, product_id, order_id) VALUES 
(
  '77916fb1-272a-4ed4-b669-ef0a5d503290', 
  1, 
  59.90, 
  '84490d7b-5f06-4443-b064-ef1cd76b9ced', 
  '9e8195ca-d190-46ac-8b24-cb49703e017b'
), 
(
  'efd5a703-6743-4b3f-aaa8-e76722aeb665', 
  2, 
  259.80, 
  'ecfe344b-1437-4774-a4b5-580a2dc4ae7d', 
  '9e8195ca-d190-46ac-8b24-cb49703e017b'
), 
(
  'c65cd02e-5eaf-4004-a379-66501c74c4b1', 
  2, 
  121.80, 
  'f5441968-58c0-41d8-a1ae-fff78c5a94b7', 
  '42acb306-9702-4574-81a0-d6855cfeb290'
), 
(
  '495e8079-3f65-4aef-9754-ec4f55c32bc4', 
  3, 
  92.70, 
  '5c81a278-37e7-4d4f-959e-5f0fe3bc7264', 
  '42acb306-9702-4574-81a0-d6855cfeb290'
);
