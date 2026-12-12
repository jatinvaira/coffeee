-- V3: Ensure demo Admin and Customer accounts exist idempotently
INSERT INTO `register` (`Name`, `Email`, `Phone`, `Password`, `User`)
SELECT 'Coffeee Admin', 'admin@coffeee.com', '9876543210', '$2a$10$Vn8xn3KuRkVUky3DeM.TAuqnoVoQIYVqY3.2oZ3dsjRBdCRJsolXa', 'Admin'
WHERE NOT EXISTS (SELECT 1 FROM `register` WHERE `Email` = 'admin@coffeee.com');

INSERT INTO `register` (`Name`, `Email`, `Phone`, `Password`, `User`)
SELECT 'Demo Customer', 'customer@coffeee.com', '9123456789', '$2a$10$OPF4I2OPJOOXfTG6Hl9q/eeN6GODcMz.A0np94WeALtPMTL89xu42', 'Customer'
WHERE NOT EXISTS (SELECT 1 FROM `register` WHERE `Email` = 'customer@coffeee.com');
