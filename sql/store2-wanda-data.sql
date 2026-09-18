-- 万达金街店（store_id=2）初始化分类与商品
-- 从绿城广场店复制，可重复执行（已存在则跳过）

INSERT INTO categories (store_id, name, icon, sort, status)
SELECT 2, c1.name, c1.icon, c1.sort, c1.status
FROM categories c1
WHERE c1.store_id = 1
  AND NOT EXISTS (SELECT 1 FROM categories WHERE store_id = 2);

INSERT INTO products (category_id, store_id, name, description, image, price, original_price, monthly_sales, stock, status, tags)
SELECT c2.id, 2, p.name, p.description, p.image, p.price, p.original_price, p.monthly_sales, p.stock, p.status, p.tags
FROM products p
JOIN categories c1 ON p.category_id = c1.id AND c1.store_id = 1
JOIN categories c2 ON c2.store_id = 2 AND c2.name = c1.name
WHERE NOT EXISTS (
  SELECT 1 FROM products p2 WHERE p2.store_id = 2 AND p2.name = p.name
);

INSERT INTO product_skus (product_id, sku_name, sku_values, price, stock)
SELECT p2.id, ps.sku_name, ps.sku_values, ps.price, ps.stock
FROM product_skus ps
JOIN products p1 ON ps.product_id = p1.id AND p1.store_id = 1
JOIN products p2 ON p2.store_id = 2 AND p2.name = p1.name
WHERE NOT EXISTS (
  SELECT 1 FROM product_skus ps2
  WHERE ps2.product_id = p2.id
    AND ps2.sku_name = ps.sku_name
    AND ps2.sku_values = ps.sku_values
);
