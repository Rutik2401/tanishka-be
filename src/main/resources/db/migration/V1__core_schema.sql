-- =====================================================================
-- V1 — Core schema for Tanishka Garments
-- Engine: PostgreSQL 16
-- Conventions: snake_case, plural tables, identity/UUID PKs, timestamptz UTC,
-- money NUMERIC(12,2). See docs/08-database-design.md.
-- =====================================================================

CREATE EXTENSION IF NOT EXISTS pg_trgm;     -- typeahead / fuzzy search
CREATE EXTENSION IF NOT EXISTS pgcrypto;    -- gen_random_uuid()

-- ---------------------------------------------------------------------
-- 1. Geography & Schools (the drill-down spine)
-- ---------------------------------------------------------------------
CREATE TABLE states (
  id          BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
  name_en     TEXT NOT NULL,
  name_mr     TEXT NOT NULL,
  code        TEXT UNIQUE,
  created_at  TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE TABLE districts (
  id          BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
  state_id    BIGINT NOT NULL REFERENCES states(id),
  name_en     TEXT NOT NULL,
  name_mr     TEXT NOT NULL,
  created_at  TIMESTAMPTZ NOT NULL DEFAULT now(),
  UNIQUE (state_id, name_en)
);
CREATE INDEX idx_districts_state ON districts(state_id);

CREATE TABLE talukas (
  id          BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
  district_id BIGINT NOT NULL REFERENCES districts(id),
  name_en     TEXT NOT NULL,
  name_mr     TEXT NOT NULL,
  created_at  TIMESTAMPTZ NOT NULL DEFAULT now(),
  UNIQUE (district_id, name_en)
);
CREATE INDEX idx_talukas_district ON talukas(district_id);

CREATE TABLE villages (
  id          BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
  taluka_id   BIGINT NOT NULL REFERENCES talukas(id),
  name_en     TEXT NOT NULL,
  name_mr     TEXT NOT NULL,
  pincode     TEXT,
  created_at  TIMESTAMPTZ NOT NULL DEFAULT now(),
  UNIQUE (taluka_id, name_en)
);
CREATE INDEX idx_villages_taluka ON villages(taluka_id);

CREATE TABLE schools (
  id            BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
  udise_code    TEXT UNIQUE,
  name_en       TEXT NOT NULL,
  name_mr       TEXT NOT NULL,
  school_type   TEXT NOT NULL CHECK (school_type IN ('ZP','GOVT','AIDED','PRIVATE','OTHER')),
  village_id    BIGINT NOT NULL REFERENCES villages(id),
  address       TEXT,
  contact_name  TEXT,
  contact_phone TEXT,
  gstin         TEXT,
  classes       TEXT[],
  is_active     BOOLEAN NOT NULL DEFAULT TRUE,
  created_at    TIMESTAMPTZ NOT NULL DEFAULT now(),
  updated_at    TIMESTAMPTZ NOT NULL DEFAULT now()
);
CREATE INDEX idx_schools_village ON schools(village_id);
CREATE INDEX idx_schools_name_trgm ON schools USING gin (name_en gin_trgm_ops);
CREATE UNIQUE INDEX uq_school_identity ON schools(name_en, village_id);

-- ---------------------------------------------------------------------
-- 2. Identity, Roles, Permissions
-- ---------------------------------------------------------------------
CREATE TABLE users (
  id            UUID PRIMARY KEY DEFAULT gen_random_uuid(),
  full_name     TEXT NOT NULL,
  mobile        TEXT UNIQUE,
  email         TEXT UNIQUE,
  password_hash TEXT,
  locale        TEXT NOT NULL DEFAULT 'mr' CHECK (locale IN ('mr','en')),
  user_type     TEXT NOT NULL CHECK (user_type IN ('CUSTOMER','STAFF','COORDINATOR')),
  school_id     BIGINT REFERENCES schools(id),
  is_active     BOOLEAN NOT NULL DEFAULT TRUE,
  last_login_at TIMESTAMPTZ,
  created_at    TIMESTAMPTZ NOT NULL DEFAULT now(),
  updated_at    TIMESTAMPTZ NOT NULL DEFAULT now()
);
CREATE INDEX idx_users_school ON users(school_id);

CREATE TABLE roles (
  id          BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
  code        TEXT UNIQUE NOT NULL,
  name_en     TEXT NOT NULL,
  name_mr     TEXT NOT NULL,
  is_system   BOOLEAN NOT NULL DEFAULT FALSE,
  created_at  TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE TABLE permissions (
  id          BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
  code        TEXT UNIQUE NOT NULL,
  description TEXT
);

CREATE TABLE role_permissions (
  role_id       BIGINT NOT NULL REFERENCES roles(id) ON DELETE CASCADE,
  permission_id BIGINT NOT NULL REFERENCES permissions(id) ON DELETE CASCADE,
  PRIMARY KEY (role_id, permission_id)
);

CREATE TABLE user_roles (
  user_id         UUID   NOT NULL REFERENCES users(id) ON DELETE CASCADE,
  role_id         BIGINT NOT NULL REFERENCES roles(id) ON DELETE CASCADE,
  scope_branch_id BIGINT,
  PRIMARY KEY (user_id, role_id)
);

CREATE TABLE addresses (
  id          BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
  user_id     UUID NOT NULL REFERENCES users(id) ON DELETE CASCADE,
  label       TEXT,
  line1       TEXT NOT NULL,
  line2       TEXT,
  village_id  BIGINT REFERENCES villages(id),
  city        TEXT,
  pincode     TEXT NOT NULL,
  phone       TEXT NOT NULL,
  is_default  BOOLEAN NOT NULL DEFAULT FALSE,
  created_at  TIMESTAMPTZ NOT NULL DEFAULT now()
);
CREATE INDEX idx_addresses_user ON addresses(user_id);

CREATE TABLE otp_requests (
  id          BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
  mobile      TEXT NOT NULL,
  code_hash   TEXT NOT NULL,
  channel     TEXT NOT NULL CHECK (channel IN ('SMS','WHATSAPP')),
  expires_at  TIMESTAMPTZ NOT NULL,
  consumed_at TIMESTAMPTZ,
  attempts    INT NOT NULL DEFAULT 0,
  created_at  TIMESTAMPTZ NOT NULL DEFAULT now()
);
CREATE INDEX idx_otp_mobile ON otp_requests(mobile, created_at DESC);

CREATE TABLE refresh_tokens (
  id          UUID PRIMARY KEY DEFAULT gen_random_uuid(),
  user_id     UUID NOT NULL REFERENCES users(id) ON DELETE CASCADE,
  token_hash  TEXT NOT NULL,
  device_info TEXT,
  expires_at  TIMESTAMPTZ NOT NULL,
  revoked_at  TIMESTAMPTZ,
  created_at  TIMESTAMPTZ NOT NULL DEFAULT now()
);
CREATE INDEX idx_refresh_user ON refresh_tokens(user_id);

-- ---------------------------------------------------------------------
-- 3. Catalogue
-- ---------------------------------------------------------------------
CREATE TABLE categories (
  id          BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
  parent_id   BIGINT REFERENCES categories(id),
  slug        TEXT UNIQUE NOT NULL,
  name_en     TEXT NOT NULL,
  name_mr     TEXT NOT NULL,
  kind        TEXT NOT NULL CHECK (kind IN ('SCHOOL_UNIFORM','TEACHER_UNIFORM','STATIONERY','OTHER_GARMENT')),
  icon_url    TEXT,
  sort_order  INT NOT NULL DEFAULT 0,
  is_active   BOOLEAN NOT NULL DEFAULT TRUE,
  created_at  TIMESTAMPTZ NOT NULL DEFAULT now()
);
CREATE INDEX idx_categories_parent ON categories(parent_id);

CREATE TABLE size_charts (
  id        BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
  name_en   TEXT,
  name_mr   TEXT,
  data      JSONB NOT NULL
);

CREATE TABLE products (
  id             BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
  category_id    BIGINT NOT NULL REFERENCES categories(id),
  product_code   TEXT UNIQUE NOT NULL,
  slug           TEXT UNIQUE NOT NULL,
  name_en        TEXT NOT NULL,
  name_mr        TEXT NOT NULL,
  description_en TEXT,
  description_mr TEXT,
  gender         TEXT CHECK (gender IN ('BOY','GIRL','UNISEX','MALE','FEMALE')),
  base_price     NUMERIC(12,2) NOT NULL DEFAULT 0,
  hsn_code       TEXT,
  gst_rate       NUMERIC(5,2) NOT NULL DEFAULT 5.00,
  is_combo       BOOLEAN NOT NULL DEFAULT FALSE,
  is_active      BOOLEAN NOT NULL DEFAULT TRUE,
  size_chart_id  BIGINT REFERENCES size_charts(id),
  search_tsv     tsvector,
  created_at     TIMESTAMPTZ NOT NULL DEFAULT now(),
  updated_at     TIMESTAMPTZ NOT NULL DEFAULT now()
);
CREATE INDEX idx_products_category ON products(category_id);
CREATE INDEX idx_products_active ON products(is_active);
CREATE INDEX idx_products_name_trgm ON products USING gin (name_en gin_trgm_ops);
CREATE INDEX idx_products_tsv ON products USING gin (search_tsv);

-- Keep the FTS vector in sync from bilingual name/description columns.
CREATE FUNCTION products_tsv_update() RETURNS trigger AS $$
BEGIN
  NEW.search_tsv :=
    setweight(to_tsvector('simple', coalesce(NEW.name_en,'')), 'A') ||
    setweight(to_tsvector('simple', coalesce(NEW.name_mr,'')), 'A') ||
    setweight(to_tsvector('simple', coalesce(NEW.description_en,'')), 'B') ||
    setweight(to_tsvector('simple', coalesce(NEW.description_mr,'')), 'B');
  RETURN NEW;
END;
$$ LANGUAGE plpgsql;

CREATE TRIGGER trg_products_tsv
  BEFORE INSERT OR UPDATE OF name_en, name_mr, description_en, description_mr
  ON products FOR EACH ROW EXECUTE FUNCTION products_tsv_update();

CREATE TABLE product_variants (
  id                BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
  product_id        BIGINT NOT NULL REFERENCES products(id) ON DELETE CASCADE,
  sku               TEXT UNIQUE NOT NULL,
  size              TEXT NOT NULL,
  color             TEXT,
  barcode           TEXT UNIQUE,
  price             NUMERIC(12,2),
  is_active         BOOLEAN NOT NULL DEFAULT TRUE,
  backorder_enabled BOOLEAN NOT NULL DEFAULT FALSE,
  created_at        TIMESTAMPTZ NOT NULL DEFAULT now(),
  UNIQUE (product_id, size, color)
);
CREATE INDEX idx_variants_product ON product_variants(product_id);

CREATE TABLE product_images (
  id          BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
  product_id  BIGINT NOT NULL REFERENCES products(id) ON DELETE CASCADE,
  url         TEXT NOT NULL,
  alt_en      TEXT,
  alt_mr      TEXT,
  sort_order  INT NOT NULL DEFAULT 0,
  is_primary  BOOLEAN NOT NULL DEFAULT FALSE
);
CREATE INDEX idx_images_product ON product_images(product_id);

CREATE TABLE combo_items (
  combo_product_id BIGINT NOT NULL REFERENCES products(id) ON DELETE CASCADE,
  variant_id       BIGINT NOT NULL REFERENCES product_variants(id),
  quantity         INT NOT NULL DEFAULT 1,
  PRIMARY KEY (combo_product_id, variant_id)
);

CREATE TABLE school_class_products (
  id           BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
  school_id    BIGINT NOT NULL REFERENCES schools(id) ON DELETE CASCADE,
  class_label  TEXT NOT NULL,
  product_id   BIGINT NOT NULL REFERENCES products(id),
  is_mandatory BOOLEAN NOT NULL DEFAULT TRUE,
  created_at   TIMESTAMPTZ NOT NULL DEFAULT now(),
  UNIQUE (school_id, class_label, product_id)
);
CREATE INDEX idx_scp_school_class ON school_class_products(school_id, class_label);

-- ---------------------------------------------------------------------
-- 4. Pricing
-- ---------------------------------------------------------------------
CREATE TABLE price_lists (
  id          BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
  name        TEXT NOT NULL,
  scope       TEXT NOT NULL CHECK (scope IN ('RETAIL','SCHOOL','SEASON')),
  school_id   BIGINT REFERENCES schools(id),
  valid_from  DATE,
  valid_to    DATE,
  is_active   BOOLEAN NOT NULL DEFAULT TRUE
);

CREATE TABLE price_list_items (
  price_list_id BIGINT NOT NULL REFERENCES price_lists(id) ON DELETE CASCADE,
  variant_id    BIGINT NOT NULL REFERENCES product_variants(id),
  price         NUMERIC(12,2) NOT NULL,
  PRIMARY KEY (price_list_id, variant_id)
);

-- ---------------------------------------------------------------------
-- 5. Inventory
-- ---------------------------------------------------------------------
CREATE TABLE warehouses (
  id        BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
  code      TEXT UNIQUE NOT NULL,
  name      TEXT NOT NULL,
  branch_id BIGINT,
  is_active BOOLEAN NOT NULL DEFAULT TRUE
);

CREATE TABLE stock_balance (
  variant_id    BIGINT NOT NULL REFERENCES product_variants(id),
  warehouse_id  BIGINT NOT NULL REFERENCES warehouses(id),
  on_hand_qty   INT NOT NULL DEFAULT 0,
  reserved_qty  INT NOT NULL DEFAULT 0,
  damaged_qty   INT NOT NULL DEFAULT 0,
  reorder_level INT NOT NULL DEFAULT 0,
  reorder_qty   INT NOT NULL DEFAULT 0,
  avg_cost      NUMERIC(12,2) NOT NULL DEFAULT 0,
  version       INT NOT NULL DEFAULT 0,
  updated_at    TIMESTAMPTZ NOT NULL DEFAULT now(),
  PRIMARY KEY (variant_id, warehouse_id),
  CHECK (on_hand_qty >= 0),
  CHECK (reserved_qty >= 0)
);
CREATE INDEX idx_stockbal_low ON stock_balance(warehouse_id)
  WHERE on_hand_qty - reserved_qty <= reorder_level;

CREATE TABLE stock_ledger (
  id            BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
  variant_id    BIGINT NOT NULL REFERENCES product_variants(id),
  warehouse_id  BIGINT NOT NULL REFERENCES warehouses(id),
  movement_type TEXT NOT NULL CHECK (movement_type IN
     ('STOCK_IN','STOCK_OUT','ADJUST_POS','ADJUST_NEG','DAMAGE',
      'RETURN_IN','ALLOCATE','DEALLOCATE','TRANSFER_IN','TRANSFER_OUT')),
  qty           INT NOT NULL,
  balance_after INT NOT NULL,
  unit_cost     NUMERIC(12,2),
  ref_type      TEXT,
  ref_id        BIGINT,
  reason        TEXT,
  created_by    UUID REFERENCES users(id),
  created_at    TIMESTAMPTZ NOT NULL DEFAULT now()
);
CREATE INDEX idx_ledger_variant ON stock_ledger(variant_id, created_at DESC);
CREATE INDEX idx_ledger_ref ON stock_ledger(ref_type, ref_id);

CREATE TABLE school_allocations (
  id           BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
  school_id    BIGINT NOT NULL REFERENCES schools(id),
  variant_id   BIGINT NOT NULL REFERENCES product_variants(id),
  warehouse_id BIGINT NOT NULL REFERENCES warehouses(id),
  qty          INT NOT NULL,
  order_id     BIGINT,
  status       TEXT NOT NULL DEFAULT 'RESERVED' CHECK (status IN ('RESERVED','RELEASED','CONSUMED')),
  created_at   TIMESTAMPTZ NOT NULL DEFAULT now()
);

-- ---------------------------------------------------------------------
-- 6. Cart & Orders
-- ---------------------------------------------------------------------
CREATE TABLE carts (
  id          UUID PRIMARY KEY DEFAULT gen_random_uuid(),
  user_id     UUID REFERENCES users(id),
  guest_token TEXT,
  school_id   BIGINT REFERENCES schools(id),
  class_label TEXT,
  updated_at  TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE TABLE cart_items (
  id         BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
  cart_id    UUID NOT NULL REFERENCES carts(id) ON DELETE CASCADE,
  variant_id BIGINT NOT NULL REFERENCES product_variants(id),
  quantity   INT NOT NULL CHECK (quantity > 0),
  UNIQUE (cart_id, variant_id)
);

CREATE TABLE orders (
  id             BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
  order_number   TEXT UNIQUE NOT NULL,
  order_type     TEXT NOT NULL CHECK (order_type IN ('RETAIL','SCHOOL','CUSTOM')),
  status         TEXT NOT NULL DEFAULT 'PENDING' CHECK (status IN
     ('PENDING','CONFIRMED','PACKED','SHIPPED','DELIVERED','RETURNED','CANCELLED')),
  customer_id    UUID REFERENCES users(id),
  school_id      BIGINT REFERENCES schools(id),
  class_label    TEXT,
  address_id     BIGINT REFERENCES addresses(id),
  delivery_mode  TEXT CHECK (delivery_mode IN ('HOME','PICKUP','TO_SCHOOL')),
  subtotal       NUMERIC(12,2) NOT NULL DEFAULT 0,
  discount       NUMERIC(12,2) NOT NULL DEFAULT 0,
  tax_total      NUMERIC(12,2) NOT NULL DEFAULT 0,
  grand_total    NUMERIC(12,2) NOT NULL DEFAULT 0,
  coupon_id      BIGINT,
  payment_status TEXT NOT NULL DEFAULT 'UNPAID' CHECK (payment_status IN ('UNPAID','PARTIAL','PAID','CREDIT','REFUNDED')),
  payment_method TEXT CHECK (payment_method IN ('CASH','UPI','BANK','ONLINE','COD','CREDIT')),
  is_credit      BOOLEAN NOT NULL DEFAULT FALSE,
  placed_by      UUID REFERENCES users(id),
  notes          TEXT,
  created_at     TIMESTAMPTZ NOT NULL DEFAULT now(),
  updated_at     TIMESTAMPTZ NOT NULL DEFAULT now()
);
CREATE INDEX idx_orders_customer ON orders(customer_id, created_at DESC);
CREATE INDEX idx_orders_school ON orders(school_id, created_at DESC);
CREATE INDEX idx_orders_status ON orders(status);
CREATE INDEX idx_orders_created ON orders(created_at DESC);

CREATE TABLE order_items (
  id                    BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
  order_id              BIGINT NOT NULL REFERENCES orders(id) ON DELETE CASCADE,
  variant_id            BIGINT NOT NULL REFERENCES product_variants(id),
  product_name_snapshot TEXT NOT NULL,
  sku_snapshot          TEXT NOT NULL,
  size                  TEXT,
  quantity              INT NOT NULL CHECK (quantity > 0),
  fulfilled_qty         INT NOT NULL DEFAULT 0,
  unit_price            NUMERIC(12,2) NOT NULL,
  gst_rate              NUMERIC(5,2) NOT NULL,
  tax_amount            NUMERIC(12,2) NOT NULL DEFAULT 0,
  line_total            NUMERIC(12,2) NOT NULL
);
CREATE INDEX idx_orderitems_order ON order_items(order_id);
CREATE INDEX idx_orderitems_variant ON order_items(variant_id);

CREATE TABLE order_status_history (
  id          BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
  order_id    BIGINT NOT NULL REFERENCES orders(id) ON DELETE CASCADE,
  from_status TEXT,
  to_status   TEXT NOT NULL,
  changed_by  UUID REFERENCES users(id),
  reason      TEXT,
  created_at  TIMESTAMPTZ NOT NULL DEFAULT now()
);
CREATE INDEX idx_osh_order ON order_status_history(order_id, created_at);

CREATE TABLE returns (
  id          BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
  order_id    BIGINT NOT NULL REFERENCES orders(id),
  status      TEXT NOT NULL DEFAULT 'REQUESTED' CHECK (status IN ('REQUESTED','APPROVED','REJECTED','RECEIVED','RESOLVED')),
  reason      TEXT,
  resolution  TEXT CHECK (resolution IN ('REFUND','REPLACEMENT','CREDIT_NOTE')),
  created_by  UUID REFERENCES users(id),
  created_at  TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE TABLE return_items (
  id            BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
  return_id     BIGINT NOT NULL REFERENCES returns(id) ON DELETE CASCADE,
  order_item_id BIGINT NOT NULL REFERENCES order_items(id),
  quantity      INT NOT NULL CHECK (quantity > 0),
  condition     TEXT CHECK (condition IN ('GOOD','DAMAGED'))
);

-- ---------------------------------------------------------------------
-- 7. Billing & Payments
-- ---------------------------------------------------------------------
CREATE TABLE invoice_sequences (
  series      TEXT NOT NULL,
  fy          TEXT NOT NULL,
  last_number BIGINT NOT NULL DEFAULT 0,
  PRIMARY KEY (series, fy)
);

CREATE TABLE invoices (
  id              BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
  invoice_no      TEXT UNIQUE NOT NULL,
  series          TEXT NOT NULL,
  fy              TEXT NOT NULL,
  invoice_type    TEXT NOT NULL CHECK (invoice_type IN ('TAX','PROFORMA','BULK')),
  order_id        BIGINT REFERENCES orders(id),
  customer_id     UUID REFERENCES users(id),
  school_id       BIGINT REFERENCES schools(id),
  buyer_name      TEXT NOT NULL,
  buyer_gstin     TEXT,
  place_of_supply TEXT,
  invoice_date    DATE NOT NULL,
  due_date        DATE,
  taxable_value   NUMERIC(12,2) NOT NULL DEFAULT 0,
  cgst            NUMERIC(12,2) NOT NULL DEFAULT 0,
  sgst            NUMERIC(12,2) NOT NULL DEFAULT 0,
  igst            NUMERIC(12,2) NOT NULL DEFAULT 0,
  round_off       NUMERIC(12,2) NOT NULL DEFAULT 0,
  grand_total     NUMERIC(12,2) NOT NULL DEFAULT 0,
  amount_paid     NUMERIC(12,2) NOT NULL DEFAULT 0,
  balance_due     NUMERIC(12,2) NOT NULL DEFAULT 0,
  status          TEXT NOT NULL DEFAULT 'ISSUED' CHECK (status IN ('DRAFT','ISSUED','CANCELLED')),
  pdf_url         TEXT,
  created_by      UUID REFERENCES users(id),
  created_at      TIMESTAMPTZ NOT NULL DEFAULT now()
);
CREATE INDEX idx_invoices_school ON invoices(school_id, invoice_date DESC);
CREATE INDEX idx_invoices_order ON invoices(order_id);
CREATE INDEX idx_invoices_balance ON invoices(school_id) WHERE balance_due > 0;

CREATE TABLE invoice_items (
  id            BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
  invoice_id    BIGINT NOT NULL REFERENCES invoices(id) ON DELETE CASCADE,
  description   TEXT NOT NULL,
  hsn_code      TEXT,
  quantity      INT NOT NULL,
  unit_price    NUMERIC(12,2) NOT NULL,
  taxable_value NUMERIC(12,2) NOT NULL,
  gst_rate      NUMERIC(5,2) NOT NULL,
  cgst          NUMERIC(12,2) NOT NULL DEFAULT 0,
  sgst          NUMERIC(12,2) NOT NULL DEFAULT 0,
  igst          NUMERIC(12,2) NOT NULL DEFAULT 0,
  line_total    NUMERIC(12,2) NOT NULL
);

CREATE TABLE payments (
  id                 BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
  payment_no         TEXT UNIQUE NOT NULL,
  invoice_id         BIGINT REFERENCES invoices(id),
  order_id           BIGINT REFERENCES orders(id),
  school_id          BIGINT REFERENCES schools(id),
  method             TEXT NOT NULL CHECK (method IN ('CASH','UPI','BANK','ONLINE','CREDIT')),
  amount             NUMERIC(12,2) NOT NULL CHECK (amount > 0),
  reference          TEXT,
  gateway_payment_id TEXT UNIQUE,
  received_by        UUID REFERENCES users(id),
  received_at        TIMESTAMPTZ NOT NULL DEFAULT now()
);
CREATE INDEX idx_payments_invoice ON payments(invoice_id);
CREATE INDEX idx_payments_school ON payments(school_id, received_at DESC);

CREATE TABLE credit_notes (
  id            BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
  cn_no         TEXT UNIQUE NOT NULL,
  invoice_id    BIGINT NOT NULL REFERENCES invoices(id),
  reason        TEXT,
  taxable_value NUMERIC(12,2) NOT NULL,
  tax_total     NUMERIC(12,2) NOT NULL,
  total         NUMERIC(12,2) NOT NULL,
  created_by    UUID REFERENCES users(id),
  created_at    TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE TABLE credit_note_items (
  id             BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
  credit_note_id BIGINT NOT NULL REFERENCES credit_notes(id) ON DELETE CASCADE,
  description    TEXT,
  quantity       INT,
  amount         NUMERIC(12,2)
);

CREATE TABLE school_credit_accounts (
  school_id    BIGINT PRIMARY KEY REFERENCES schools(id),
  credit_limit NUMERIC(12,2) NOT NULL DEFAULT 0,
  terms_days   INT NOT NULL DEFAULT 30,
  balance      NUMERIC(12,2) NOT NULL DEFAULT 0,
  updated_at   TIMESTAMPTZ NOT NULL DEFAULT now()
);

-- ---------------------------------------------------------------------
-- 8. Marketing, CMS, Notifications, Audit, i18n
-- ---------------------------------------------------------------------
CREATE TABLE banners (
  id                BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
  title_en          TEXT,
  title_mr          TEXT,
  image_url_mobile  TEXT NOT NULL,
  image_url_desktop TEXT,
  link_url          TEXT,
  position          TEXT NOT NULL DEFAULT 'HERO',
  sort_order        INT NOT NULL DEFAULT 0,
  starts_at         TIMESTAMPTZ,
  ends_at           TIMESTAMPTZ,
  is_active         BOOLEAN NOT NULL DEFAULT TRUE
);

CREATE TABLE coupons (
  id             BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
  code           TEXT UNIQUE NOT NULL,
  type           TEXT NOT NULL CHECK (type IN ('PERCENT','FLAT')),
  value          NUMERIC(12,2) NOT NULL,
  min_cart       NUMERIC(12,2) DEFAULT 0,
  max_discount   NUMERIC(12,2),
  usage_limit    INT,
  per_user_limit INT,
  used_count     INT NOT NULL DEFAULT 0,
  scope          TEXT DEFAULT 'ALL',
  valid_from     TIMESTAMPTZ,
  valid_to       TIMESTAMPTZ,
  is_active      BOOLEAN NOT NULL DEFAULT TRUE
);

CREATE TABLE cms_pages (
  id           BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
  slug         TEXT UNIQUE NOT NULL,
  title_en     TEXT,
  title_mr     TEXT,
  body_en      TEXT,
  body_mr      TEXT,
  is_published BOOLEAN NOT NULL DEFAULT TRUE,
  updated_at   TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE TABLE inquiries (
  id          BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
  name        TEXT,
  phone       TEXT,
  message     TEXT,
  source      TEXT,
  school_name TEXT,
  village     TEXT,
  status      TEXT NOT NULL DEFAULT 'NEW' CHECK (status IN ('NEW','IN_PROGRESS','CLOSED')),
  assigned_to UUID REFERENCES users(id),
  created_at  TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE TABLE notifications (
  id        BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
  user_id   UUID REFERENCES users(id),
  title_en  TEXT,
  title_mr  TEXT,
  body_en   TEXT,
  body_mr   TEXT,
  type      TEXT,
  ref_type  TEXT,
  ref_id    BIGINT,
  is_read   BOOLEAN NOT NULL DEFAULT FALSE,
  channels  TEXT[],
  created_at TIMESTAMPTZ NOT NULL DEFAULT now()
);
CREATE INDEX idx_notif_user ON notifications(user_id, is_read, created_at DESC);

CREATE TABLE audit_logs (
  id          BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
  actor_id    UUID REFERENCES users(id),
  action      TEXT NOT NULL,
  entity_type TEXT NOT NULL,
  entity_id   TEXT,
  before_json JSONB,
  after_json  JSONB,
  ip_address  INET,
  user_agent  TEXT,
  created_at  TIMESTAMPTZ NOT NULL DEFAULT now()
);
CREATE INDEX idx_audit_entity ON audit_logs(entity_type, entity_id);
CREATE INDEX idx_audit_actor ON audit_logs(actor_id, created_at DESC);

CREATE TABLE translations (
  id        BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
  namespace TEXT NOT NULL,
  key       TEXT NOT NULL,
  locale    TEXT NOT NULL CHECK (locale IN ('mr','en')),
  value     TEXT NOT NULL,
  UNIQUE (namespace, key, locale)
);

CREATE TABLE settings (
  key        TEXT PRIMARY KEY,
  value      JSONB NOT NULL,
  updated_at TIMESTAMPTZ NOT NULL DEFAULT now()
);
