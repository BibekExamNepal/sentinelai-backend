USE sentinelai_auth_db;

INSERT INTO roles (role_id, role, description) VALUES
                                                   (UUID(), 'ADMIN', 'System Administrator with full access'),
                                                   (UUID(), 'SOC_ANALYST', 'Security Operations Center Analyst'),
                                                   (UUID(), 'AUDITOR', 'Audit and compliance role'),
                                                   (UUID(), 'VIEWER', 'Read-only access role');


INSERT INTO permissions (permissions_id, name, resource, action, description) VALUES
                                                                                  (UUID(), 'user:read', 'users', 'read', 'Read users'),
                                                                                  (UUID(), 'user:write', 'users', 'write', 'Create or update users'),
                                                                                  (UUID(), 'transaction:read', 'transactions', 'read', 'View transactions'),
                                                                                  (UUID(), 'alert:read', 'alerts', 'read', 'View alerts'),
                                                                                  (UUID(), 'alert:write', 'alerts', 'write', 'Create or manage alerts'),
                                                                                  (UUID(), 'customer:read', 'customers', 'read', 'View customers'),
                                                                                  (UUID(), 'customer:block', 'customers', 'block', 'Block customers'),
                                                                                  (UUID(), 'rule:write', 'rules', 'write', 'Create or modify rules');


