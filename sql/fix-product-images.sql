-- 将商品图统一为小程序可稳定加载的 Unsplash 地址（解决昵图/Bing 防盗链）
USE food_order;

UPDATE products SET image = 'https://images.unsplash.com/photo-1568901346375-23c9450c58cd?w=300&auto=format&fit=crop&q=80'
WHERE name LIKE '%牛肉%' OR name LIKE '%芝士%' OR name LIKE '%培根%'
   OR (name LIKE '%堡%' AND name NOT LIKE '%鸡腿%');

UPDATE products SET image = 'https://images.unsplash.com/photo-1572802419224-296b0aeee0d9?w=300&auto=format&fit=crop&q=80'
WHERE name LIKE '%鸡腿%' OR name LIKE '%板烧%' OR name LIKE '%麦辣%';

UPDATE products SET image = 'https://images.unsplash.com/photo-1551782450-a2132b4ba21d?w=300&auto=format&fit=crop&q=80'
WHERE name LIKE '%鱼排%';

UPDATE products SET image = 'https://images.unsplash.com/photo-1554866585-cd94860890b7?w=300&auto=format&fit=crop&q=80'
WHERE name LIKE '%可乐%';

UPDATE products SET image = 'https://images.unsplash.com/photo-1625772299848-391b6a87d7b3?w=300&auto=format&fit=crop&q=80'
WHERE name LIKE '%雪碧%';

UPDATE products SET image = 'https://images.unsplash.com/photo-1525385133512-879f3b890ee4?w=300&auto=format&fit=crop&q=80'
WHERE name LIKE '%奶茶%';

UPDATE products SET image = 'https://images.unsplash.com/photo-1556679343-c7306c1976bc?w=300&auto=format&fit=crop&q=80'
WHERE name LIKE '%柠檬茶%';

UPDATE products SET image = 'https://images.unsplash.com/photo-1621501677873-3412b08bb0b8?w=300&auto=format&fit=crop&q=80'
WHERE name LIKE '%橙汁%';
