-- Une base ET un compte par service : aucun service ne peut lire la base d'un autre.
CREATE DATABASE IF NOT EXISTS markethub_catalog   CHARACTER SET utf8mb4;
CREATE DATABASE IF NOT EXISTS markethub_orders    CHARACTER SET utf8mb4;
CREATE DATABASE IF NOT EXISTS markethub_inventory CHARACTER SET utf8mb4;
CREATE DATABASE IF NOT EXISTS markethub_payout    CHARACTER SET utf8mb4;

CREATE USER IF NOT EXISTS 'catalog_user'@'%'   IDENTIFIED BY 'catalog_pwd';
CREATE USER IF NOT EXISTS 'orders_user'@'%'    IDENTIFIED BY 'orders_pwd';
CREATE USER IF NOT EXISTS 'inventory_user'@'%' IDENTIFIED BY 'inventory_pwd';
CREATE USER IF NOT EXISTS 'payout_user'@'%'    IDENTIFIED BY 'payout_pwd';

GRANT ALL PRIVILEGES ON markethub_catalog.*   TO 'catalog_user'@'%';
GRANT ALL PRIVILEGES ON markethub_orders.*    TO 'orders_user'@'%';
GRANT ALL PRIVILEGES ON markethub_inventory.* TO 'inventory_user'@'%';
GRANT ALL PRIVILEGES ON markethub_payout.*    TO 'payout_user'@'%';
FLUSH PRIVILEGES;