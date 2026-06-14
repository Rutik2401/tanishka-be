-- =====================================================================
-- V3 — Sample catalogue for the demo school (Class 5 uniform set + items),
-- so the drill-down returns real products end-to-end.
-- =====================================================================

-- Products (school-uniform category) ----------------------------------
INSERT INTO products (category_id, product_code, slug, name_en, name_mr,
                      description_en, description_mr, gender, base_price, hsn_code, gst_rate, is_combo)
SELECT c.id, v.product_code, v.slug, v.name_en, v.name_mr,
       v.description_en, v.description_mr, v.gender, v.base_price, v.hsn_code, v.gst_rate, v.is_combo
FROM categories c
JOIN (VALUES
  ('UNI-SET-5',   'class-5-uniform-set', 'Class 5 Uniform Set', 'इयत्ता ५ वी गणवेश संच',
     'Complete approved uniform set for Class 5', 'इयत्ता ५ वी साठी संपूर्ण मंजूर गणवेश संच',
     'UNISEX', 720.00, '6211', 5.00, TRUE),
  ('UNI-SHRT-SKY', 'sky-blue-shirt', 'Sky Blue Shirt', 'आकाशी शर्ट',
     'Half-sleeve sky blue school shirt', 'अर्ध्या बाह्यांचा आकाशी शाळेचा शर्ट',
     'UNISEX', 320.00, '6205', 5.00, FALSE),
  ('UNI-PANT-NVY', 'navy-blue-pant', 'Navy Blue Pant', 'गडद निळी पँट',
     'Navy blue school trousers', 'गडद निळी शाळेची पँट',
     'BOY', 400.00, '6203', 5.00, FALSE)
) AS v(product_code, slug, name_en, name_mr, description_en, description_mr, gender, base_price, hsn_code, gst_rate, is_combo)
  ON TRUE
WHERE c.slug = 'school-uniform';

-- Variants (SKUs) -----------------------------------------------------
-- Shirt sizes
INSERT INTO product_variants (product_id, sku, size, color)
SELECT p.id, 'UNI-SHRT-SKY-' || s.size, s.size, 'Sky Blue'
FROM products p
JOIN (VALUES ('24'),('26'),('28'),('30'),('32')) AS s(size) ON TRUE
WHERE p.product_code = 'UNI-SHRT-SKY';

-- Pant sizes
INSERT INTO product_variants (product_id, sku, size, color)
SELECT p.id, 'UNI-PANT-NVY-' || s.size, s.size, 'Navy Blue'
FROM products p
JOIN (VALUES ('24'),('26'),('28'),('30'),('32')) AS s(size) ON TRUE
WHERE p.product_code = 'UNI-PANT-NVY';

-- Uniform set: a single standard variant
INSERT INTO product_variants (product_id, sku, size)
SELECT p.id, 'UNI-SET-5-STD', 'STD'
FROM products p WHERE p.product_code = 'UNI-SET-5';

-- Primary images (placeholder storage URLs) ---------------------------
INSERT INTO product_images (product_id, url, alt_en, alt_mr, is_primary)
SELECT p.id, '/images/' || p.slug || '.webp', p.name_en, p.name_mr, TRUE
FROM products p
WHERE p.product_code IN ('UNI-SET-5', 'UNI-SHRT-SKY', 'UNI-PANT-NVY');

-- Approved mapping: school (Wadgaon ZP) + Class 5 -> these products -----
INSERT INTO school_class_products (school_id, class_label, product_id, is_mandatory)
SELECT s.id, '5', p.id, TRUE
FROM schools s
JOIN products p ON p.product_code IN ('UNI-SET-5', 'UNI-SHRT-SKY', 'UNI-PANT-NVY')
WHERE s.udise_code = '27250100101';

-- Opening stock for variants at the main warehouse --------------------
INSERT INTO stock_balance (variant_id, warehouse_id, on_hand_qty, reorder_level, reorder_qty)
SELECT pv.id, w.id, 100, 20, 100
FROM product_variants pv
CROSS JOIN warehouses w
WHERE w.code = 'MAIN';
