-- =====================================================================
-- GastroMatch - v2.4.0: foto de capa dos restaurantes
-- As imagens ficam no próprio front: Frontend/public/images/restaurantes/
-- (publicadas pelo Vercel em https://gastromatch-front.vercel.app/images/restaurantes/).
-- Rode DEPOIS do deploy do front, para os links já existirem.
-- Só cadastra a capa de quem ainda não tem capa; confere id E nome do
-- restaurante. Não apaga nada e pode rodar mais de uma vez.
-- =====================================================================

BEGIN;

INSERT INTO restaurante_imagem (restaurante_id, url, tipo, ordem)
SELECT r.id, 'https://gastromatch-front.vercel.app/images/restaurantes/yoshis-sushi.jpg', 'capa', 0
FROM restaurante r
WHERE r.id = 7 AND r.nome = 'Yoshi''s Sushi'
  AND NOT EXISTS (SELECT 1 FROM restaurante_imagem ri WHERE ri.restaurante_id = r.id AND lower(ri.tipo) = 'capa');

INSERT INTO restaurante_imagem (restaurante_id, url, tipo, ordem)
SELECT r.id, 'https://gastromatch-front.vercel.app/images/restaurantes/naomi-culinaria-japonesa.jpg', 'capa', 0
FROM restaurante r
WHERE r.id = 8 AND r.nome = 'Naomi Culinária Japonesa'
  AND NOT EXISTS (SELECT 1 FROM restaurante_imagem ri WHERE ri.restaurante_id = r.id AND lower(ri.tipo) = 'capa');

INSERT INTO restaurante_imagem (restaurante_id, url, tipo, ordem)
SELECT r.id, 'https://gastromatch-front.vercel.app/images/restaurantes/tomo.jpg', 'capa', 0
FROM restaurante r
WHERE r.id = 11 AND r.nome = 'Tomo'
  AND NOT EXISTS (SELECT 1 FROM restaurante_imagem ri WHERE ri.restaurante_id = r.id AND lower(ri.tipo) = 'capa');

INSERT INTO restaurante_imagem (restaurante_id, url, tipo, ordem)
SELECT r.id, 'https://gastromatch-front.vercel.app/images/restaurantes/bumbu-restaurante.jpg', 'capa', 0
FROM restaurante r
WHERE r.id = 12 AND r.nome = 'Bumbu Restaurante'
  AND NOT EXISTS (SELECT 1 FROM restaurante_imagem ri WHERE ri.restaurante_id = r.id AND lower(ri.tipo) = 'capa');

INSERT INTO restaurante_imagem (restaurante_id, url, tipo, ordem)
SELECT r.id, 'https://gastromatch-front.vercel.app/images/restaurantes/tropical-grill.jpg', 'capa', 0
FROM restaurante r
WHERE r.id = 14 AND r.nome = 'Tropical Grill'
  AND NOT EXISTS (SELECT 1 FROM restaurante_imagem ri WHERE ri.restaurante_id = r.id AND lower(ri.tipo) = 'capa');

INSERT INTO restaurante_imagem (restaurante_id, url, tipo, ordem)
SELECT r.id, 'https://gastromatch-front.vercel.app/images/restaurantes/la-doc-gastronomia.jpg', 'capa', 0
FROM restaurante r
WHERE r.id = 15 AND r.nome = 'La Doc Gastronomia'
  AND NOT EXISTS (SELECT 1 FROM restaurante_imagem ri WHERE ri.restaurante_id = r.id AND lower(ri.tipo) = 'capa');

INSERT INTO restaurante_imagem (restaurante_id, url, tipo, ordem)
SELECT r.id, 'https://gastromatch-front.vercel.app/images/restaurantes/restaurante-da-fazenda.webp', 'capa', 0
FROM restaurante r
WHERE r.id = 16 AND r.nome = 'Restaurante da Fazenda'
  AND NOT EXISTS (SELECT 1 FROM restaurante_imagem ri WHERE ri.restaurante_id = r.id AND lower(ri.tipo) = 'capa');

INSERT INTO restaurante_imagem (restaurante_id, url, tipo, ordem)
SELECT r.id, 'https://gastromatch-front.vercel.app/images/restaurantes/o-lacador.jpg', 'capa', 0
FROM restaurante r
WHERE r.id = 17 AND r.nome = 'O Laçador'
  AND NOT EXISTS (SELECT 1 FROM restaurante_imagem ri WHERE ri.restaurante_id = r.id AND lower(ri.tipo) = 'capa');

COMMIT;
