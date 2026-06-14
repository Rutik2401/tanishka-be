-- =====================================================================
-- V2 — Seed: roles, permissions, RBAC mapping, Maharashtra geography slice,
-- default warehouse, base settings, categories.
-- The super-admin USER is bootstrapped in Java (SuperAdminBootstrap) so the
-- configured password can be BCrypt-hashed and only created if absent.
-- =====================================================================

-- ---------------------------------------------------------------------
-- Roles (system roles cannot be deleted)
-- ---------------------------------------------------------------------
INSERT INTO roles (code, name_en, name_mr, is_system) VALUES
  ('SUPER_ADMIN', 'Super Admin',        'सुपर अ‍ॅडमिन',        TRUE),
  ('OWNER',       'Owner',              'मालक',                TRUE),
  ('MANAGER',     'Manager',            'व्यवस्थापक',           TRUE),
  ('SALES',       'Sales Staff',        'विक्री कर्मचारी',      TRUE),
  ('INVENTORY',   'Inventory Staff',    'साठा कर्मचारी',        TRUE),
  ('BILLING',     'Billing Staff',      'बिलिंग कर्मचारी',      TRUE),
  ('COORDINATOR', 'School Coordinator', 'शाळा समन्वयक',         TRUE),
  ('CUSTOMER',    'Customer',           'ग्राहक',               TRUE);

-- ---------------------------------------------------------------------
-- Permissions (resource:action) — see docs/03-roles-permissions.md
-- ---------------------------------------------------------------------
INSERT INTO permissions (code, description) VALUES
  ('dashboard:view', 'View operational dashboard'),
  ('dashboard:view_financials', 'View financial dashboard figures'),
  ('user:view', 'View users'),
  ('user:create', 'Create users'),
  ('user:update', 'Update users'),
  ('user:deactivate', 'Deactivate users'),
  ('role:view', 'View roles'),
  ('role:create', 'Create roles'),
  ('role:update', 'Update roles'),
  ('role:delete', 'Delete roles'),
  ('role:assign', 'Assign roles to users'),
  ('product:view', 'View products'),
  ('product:create', 'Create products'),
  ('product:update', 'Update products'),
  ('product:delete', 'Delete products'),
  ('product:publish', 'Publish/unpublish products'),
  ('category:view', 'View categories'),
  ('category:create', 'Create categories'),
  ('category:update', 'Update categories'),
  ('category:delete', 'Delete categories'),
  ('school:view', 'View schools'),
  ('school:create', 'Create schools'),
  ('school:update', 'Update schools'),
  ('school:delete', 'Delete schools'),
  ('school:map_products', 'Map approved products to school+class'),
  ('school:set_credit', 'Set school credit limits/terms'),
  ('inventory:view', 'View stock'),
  ('inventory:stock_in', 'Record stock-in'),
  ('inventory:stock_out', 'Record stock-out'),
  ('inventory:adjust', 'Adjust stock'),
  ('inventory:allocate', 'Allocate/reserve stock'),
  ('inventory:returns', 'Process returns into stock'),
  ('inventory:ledger_view', 'View stock ledger'),
  ('order:view', 'View orders'),
  ('order:create', 'Create orders'),
  ('order:update_status', 'Update order status'),
  ('order:cancel', 'Cancel orders'),
  ('order:assign', 'Assign orders to staff'),
  ('order:bulk_process', 'Process bulk/school orders'),
  ('billing:invoice_create', 'Create invoices'),
  ('billing:credit_note', 'Create credit notes'),
  ('billing:payment_record', 'Record payments'),
  ('billing:refund', 'Issue refunds'),
  ('billing:statement_view', 'View statements'),
  ('coupon:view', 'View coupons'),
  ('coupon:create', 'Create coupons'),
  ('coupon:update', 'Update coupons'),
  ('coupon:delete', 'Delete coupons'),
  ('pricing:view', 'View pricing'),
  ('pricing:update', 'Update pricing'),
  ('cms:view', 'View CMS content'),
  ('cms:update', 'Update CMS content'),
  ('banner:manage', 'Manage banners'),
  ('homepage:configure', 'Configure homepage sections'),
  ('report:sales', 'Sales reports'),
  ('report:inventory', 'Inventory reports'),
  ('report:financial', 'Financial reports'),
  ('report:export', 'Export reports'),
  ('notification:send', 'Send notifications'),
  ('notification:template_manage', 'Manage notification templates'),
  ('inquiry:manage', 'Manage inquiries'),
  ('settings:view', 'View settings'),
  ('settings:update', 'Update settings'),
  ('settings:payment_config', 'Configure payment integrations'),
  ('settings:integrations', 'Configure integrations'),
  ('audit:view', 'View audit logs'),
  ('self:order', 'Place own orders'),
  ('self:profile', 'Manage own profile'),
  ('self:track', 'Track own orders'),
  ('self:wishlist', 'Manage own wishlist');

-- ---------------------------------------------------------------------
-- Role → Permission mapping
-- ---------------------------------------------------------------------

-- SUPER_ADMIN and OWNER: every permission.
INSERT INTO role_permissions (role_id, permission_id)
SELECT r.id, p.id FROM roles r CROSS JOIN permissions p
WHERE r.code IN ('SUPER_ADMIN', 'OWNER');

-- MANAGER
INSERT INTO role_permissions (role_id, permission_id)
SELECT r.id, p.id FROM roles r JOIN permissions p ON p.code IN (
  'dashboard:view','dashboard:view_financials','user:view',
  'product:view','product:create','product:update','product:delete','product:publish',
  'category:view','category:create','category:update','category:delete',
  'school:view','school:create','school:update','school:map_products','school:set_credit',
  'inventory:view','inventory:stock_in','inventory:stock_out','inventory:adjust','inventory:allocate','inventory:returns','inventory:ledger_view',
  'order:view','order:create','order:update_status','order:cancel','order:assign','order:bulk_process',
  'billing:invoice_create','billing:credit_note','billing:payment_record','billing:refund','billing:statement_view',
  'coupon:view','coupon:create','coupon:update','coupon:delete',
  'pricing:view','pricing:update',
  'cms:view','cms:update','banner:manage','homepage:configure',
  'report:sales','report:inventory','report:financial','report:export',
  'notification:send','inquiry:manage','audit:view',
  'self:order','self:profile','self:track','self:wishlist'
) WHERE r.code = 'MANAGER';

-- SALES
INSERT INTO role_permissions (role_id, permission_id)
SELECT r.id, p.id FROM roles r JOIN permissions p ON p.code IN (
  'dashboard:view','product:view','category:view','school:view','inventory:view',
  'order:view','order:create','order:update_status','order:assign','order:bulk_process',
  'billing:payment_record','inquiry:manage','report:sales',
  'self:order','self:profile','self:track','self:wishlist'
) WHERE r.code = 'SALES';

-- INVENTORY
INSERT INTO role_permissions (role_id, permission_id)
SELECT r.id, p.id FROM roles r JOIN permissions p ON p.code IN (
  'dashboard:view','product:view','school:view',
  'inventory:view','inventory:stock_in','inventory:stock_out','inventory:adjust','inventory:allocate','inventory:returns','inventory:ledger_view',
  'order:view','report:inventory','report:export',
  'self:profile','self:track'
) WHERE r.code = 'INVENTORY';

-- BILLING
INSERT INTO role_permissions (role_id, permission_id)
SELECT r.id, p.id FROM roles r JOIN permissions p ON p.code IN (
  'dashboard:view','dashboard:view_financials','product:view','school:view','inventory:view',
  'order:view',
  'billing:invoice_create','billing:credit_note','billing:payment_record','billing:refund','billing:statement_view',
  'report:financial','report:sales','report:export',
  'self:profile','self:track'
) WHERE r.code = 'BILLING';

-- COORDINATOR (own-school scope enforced in service layer)
INSERT INTO role_permissions (role_id, permission_id)
SELECT r.id, p.id FROM roles r JOIN permissions p ON p.code IN (
  'dashboard:view','school:view','product:view',
  'order:view','order:create','order:bulk_process','billing:statement_view',
  'self:order','self:profile','self:track','self:wishlist'
) WHERE r.code = 'COORDINATOR';

-- CUSTOMER (self-service)
INSERT INTO role_permissions (role_id, permission_id)
SELECT r.id, p.id FROM roles r JOIN permissions p ON p.code IN (
  'product:view','order:view','order:create',
  'self:order','self:profile','self:track','self:wishlist'
) WHERE r.code = 'CUSTOMER';

-- ---------------------------------------------------------------------
-- Geography seed — Maharashtra slice (full UDISE import is a later task)
-- ---------------------------------------------------------------------
INSERT INTO states (name_en, name_mr, code) VALUES ('Maharashtra', 'महाराष्ट्र', 'MH');

INSERT INTO districts (state_id, name_en, name_mr)
SELECT s.id, d.name_en, d.name_mr
FROM states s
JOIN (VALUES
  ('Pune', 'पुणे'),
  ('Nagpur', 'नागपूर'),
  ('Nashik', 'नाशिक'),
  ('Chhatrapati Sambhajinagar', 'छत्रपती संभाजीनगर'),
  ('Kolhapur', 'कोल्हापूर')
) AS d(name_en, name_mr) ON TRUE
WHERE s.code = 'MH';

INSERT INTO talukas (district_id, name_en, name_mr)
SELECT d.id, t.name_en, t.name_mr
FROM districts d
JOIN (VALUES
  ('Haveli', 'हवेली'),
  ('Mulshi', 'मुळशी'),
  ('Maval', 'मावळ')
) AS t(name_en, name_mr) ON TRUE
WHERE d.name_en = 'Pune';

INSERT INTO villages (taluka_id, name_en, name_mr, pincode)
SELECT t.id, v.name_en, v.name_mr, v.pincode
FROM talukas t
JOIN (VALUES
  ('Wadgaon', 'वडगाव', '412115'),
  ('Khed Shivapur', 'खेड शिवापूर', '412205')
) AS v(name_en, name_mr, pincode) ON TRUE
WHERE t.name_en = 'Haveli';

INSERT INTO schools (udise_code, name_en, name_mr, school_type, village_id, classes, contact_name, contact_phone)
SELECT '27250100101',
       'ZP Primary School, Wadgaon', 'जिल्हा परिषद प्राथमिक शाळा, वडगाव',
       'ZP', v.id, ARRAY['1','2','3','4','5','6','7'], 'Mukhyadhyapak', '9000000000'
FROM villages v WHERE v.name_en = 'Wadgaon';

-- ---------------------------------------------------------------------
-- Default warehouse, categories, settings
-- ---------------------------------------------------------------------
INSERT INTO warehouses (code, name) VALUES ('MAIN', 'Main Warehouse');

INSERT INTO categories (slug, name_en, name_mr, kind, sort_order) VALUES
  ('school-uniform',  'School Uniform',  'शालेय गणवेश',   'SCHOOL_UNIFORM', 1),
  ('teacher-uniform', 'Teacher Uniform', 'शिक्षक गणवेश',  'TEACHER_UNIFORM', 2),
  ('stationery',      'Stationery',      'लेखन साहित्य',   'STATIONERY', 3);

INSERT INTO settings (key, value) VALUES
  ('gst.default_rate', '5'::jsonb),
  ('company.name', '"Tanishka Garments"'::jsonb),
  ('company.state_code', '"27"'::jsonb),
  ('invoice.fy', '"25-26"'::jsonb),
  ('locale.default', '"mr"'::jsonb);
