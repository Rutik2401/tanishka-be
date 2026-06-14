-- =====================================================================
-- V5 — Grant order:cancel to CUSTOMER and COORDINATOR.
-- The RBAC matrix (docs/03 §4) allows a customer to cancel their OWN order
-- before it is Packed, and a coordinator before Confirmed. The own-scope +
-- pre-pack rules are enforced in the service layer (OrderService.cancelOwn);
-- this just grants the base authority. Idempotent.
-- =====================================================================
INSERT INTO role_permissions (role_id, permission_id)
SELECT r.id, p.id
FROM roles r
JOIN permissions p ON p.code = 'order:cancel'
WHERE r.code IN ('CUSTOMER', 'COORDINATOR')
ON CONFLICT (role_id, permission_id) DO NOTHING;
