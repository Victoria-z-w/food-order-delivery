USE food_order;

-- 饮品：使用项目内置 SVG（/products/*.svg），避免外链失效
UPDATE products SET image = 'https://imgservice.suning.cn/uimg1/b2c/image/zZ55MeTKzQceBriw7NRXmw.jpg' WHERE id = 16;
UPDATE products SET image = 'https://tse3.mm.bing.net/th/id/OIP.gwV9826DLv7g6U_zNeXK8wHaHa?r=0&rs=1&pid=ImgDetMain&o=7&rm=3' WHERE id = 17;
UPDATE products SET image = '/products/drink-orange.svg' WHERE id = 18;
UPDATE products SET image = '/products/drink-milktea.svg' WHERE id = 19;
UPDATE products SET image = '/products/drink-lemontea.svg' WHERE id = 20;

-- 套餐
UPDATE products SET image = 'https://tse3.mm.bing.net/th/id/OIP.qffDyAYlFQ9LV1V7Wg4YSAHaEK?r=0&rs=1&pid=ImgDetMain&o=7&rm=3' WHERE id = 1;
UPDATE products SET image = 'https://tse4.mm.bing.net/th/id/OIP.cv8Sqf_hHS71FzNKieoyXgHaI4?r=0&rs=1&pid=ImgDetMain&o=7&rm=3' WHERE id = 2;
UPDATE products SET image = 'https://pic.pngsucai.com/00/94/14/b36c45d5eaca5a09.webp' WHERE id = 3;

-- 其他商品：仅使用已验证可访问的 Unsplash 链接
UPDATE products SET image = 'https://images.unsplash.com/photo-1568901346375-23c9450c58cd?w=300' WHERE id IN (4, 5, 6, 7, 27, 28);
UPDATE products SET image = 'https://images.unsplash.com/photo-1572802419224-296b0aeee0d9?w=300' WHERE id IN (8, 9);
UPDATE products SET image = 'https://images.unsplash.com/photo-1551782450-a2132b4ba21d?w=300' WHERE id = 10;
UPDATE products SET image = 'https://images.unsplash.com/photo-1562967914-608f82629710?w=300' WHERE id IN (11, 12, 13, 14, 15);
UPDATE products SET image = 'https://images.unsplash.com/photo-1512621776951-a57141f2eefd?w=300' WHERE id IN (21, 22, 23);
UPDATE products SET image = 'https://images.unsplash.com/photo-1488477181946-6428a0291777?w=300' WHERE id = 24;
UPDATE products SET image = 'https://images.unsplash.com/photo-1551024506-0bccd828d307?w=300' WHERE id IN (25, 26);
UPDATE products SET image = 'https://images.unsplash.com/photo-1568901346375-23c9450c58cd?w=300' WHERE id IN (29, 30);
