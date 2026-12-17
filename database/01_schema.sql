-- ============================================================================
-- Hero Cycles - Bicycle Configuration and Pricing Management System
-- MySQL 8.x Normalized Database Schema
-- ============================================================================

CREATE DATABASE IF NOT EXISTS hero_cycles_db
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;

USE hero_cycles_db;

-- Drop tables in reverse dependency order if re-initializing cleanly
DROP TABLE IF EXISTS configuration_items;
DROP TABLE IF EXISTS bicycle_configurations;
DROP TABLE IF EXISTS price_history;
DROP TABLE IF EXISTS components;
DROP TABLE IF EXISTS users;

-- 1. USERS TABLE
CREATE TABLE users (
    id BIGINT NOT NULL AUTO_INCREMENT,
    username VARCHAR(50) NOT NULL,
    email VARCHAR(120) NOT NULL,
    password_hash VARCHAR(255) NOT NULL,
    full_name VARCHAR(100) NOT NULL,
    role VARCHAR(20) NOT NULL,
    active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    UNIQUE KEY uk_users_username (username),
    UNIQUE KEY uk_users_email (email),
    KEY idx_users_role (role),
    CONSTRAINT chk_users_role CHECK (role IN ('ADMIN', 'SALESPERSON'))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 2. COMPONENTS TABLE
CREATE TABLE components (
    id BIGINT NOT NULL AUTO_INCREMENT,
    component_code VARCHAR(32) NOT NULL,
    name VARCHAR(120) NOT NULL,
    component_type VARCHAR(30) NOT NULL,
    description TEXT,
    compatibility_spec VARCHAR(60) NOT NULL DEFAULT 'UNIVERSAL',
    current_price DECIMAL(12, 2) NOT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE',
    version BIGINT NOT NULL DEFAULT 0,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    UNIQUE KEY uk_components_code (component_code),
    KEY idx_components_type_status (component_type, status),
    KEY idx_components_name (name),
    CONSTRAINT chk_components_type CHECK (
        component_type IN ('FRAME', 'GEAR_SET', 'TYRES', 'BRAKES', 'HANDLEBAR', 'SEAT', 'ACCESSORY')
    ),
    CONSTRAINT chk_components_status CHECK (status IN ('ACTIVE', 'INACTIVE')),
    CONSTRAINT chk_components_price CHECK (current_price > 0)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 3. PRICE HISTORY TABLE (Immutable Audit Trail)
CREATE TABLE price_history (
    id BIGINT NOT NULL AUTO_INCREMENT,
    component_id BIGINT NOT NULL,
    price DECIMAL(12, 2) NOT NULL,
    effective_from TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    effective_to TIMESTAMP NULL DEFAULT NULL,
    changed_by BIGINT NULL,
    change_reason VARCHAR(255) NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    KEY idx_price_history_component_active (component_id, effective_to),
    KEY idx_price_history_dates (component_id, effective_from, effective_to),
    CONSTRAINT fk_price_history_component
        FOREIGN KEY (component_id) REFERENCES components (id)
        ON DELETE RESTRICT ON UPDATE CASCADE,
    CONSTRAINT fk_price_history_user
        FOREIGN KEY (changed_by) REFERENCES users (id)
        ON DELETE SET NULL ON UPDATE CASCADE,
    CONSTRAINT chk_price_history_price CHECK (price > 0)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 4. BICYCLE CONFIGURATIONS TABLE
CREATE TABLE bicycle_configurations (
    id BIGINT NOT NULL AUTO_INCREMENT,
    config_code VARCHAR(40) NOT NULL,
    configuration_name VARCHAR(150) NOT NULL,
    created_by BIGINT NOT NULL,
    total_price DECIMAL(12, 2) NOT NULL,
    notes VARCHAR(500) NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    UNIQUE KEY uk_config_code (config_code),
    KEY idx_config_created_by (created_by),
    KEY idx_config_created_at (created_at),
    CONSTRAINT fk_config_user
        FOREIGN KEY (created_by) REFERENCES users (id)
        ON DELETE RESTRICT ON UPDATE CASCADE,
    CONSTRAINT chk_config_total_price CHECK (total_price >= 0)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 5. CONFIGURATION ITEMS TABLE (Point-in-Time Price Snapshots)
CREATE TABLE configuration_items (
    id BIGINT NOT NULL AUTO_INCREMENT,
    configuration_id BIGINT NOT NULL,
    component_id BIGINT NOT NULL,
    price_history_id BIGINT NULL,
    component_name_snapshot VARCHAR(120) NOT NULL,
    component_type_snapshot VARCHAR(30) NOT NULL,
    unit_price DECIMAL(12, 2) NOT NULL,
    quantity INT NOT NULL DEFAULT 1,
    line_total DECIMAL(12, 2) NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    KEY idx_item_config (configuration_id),
    KEY idx_item_component (component_id),
    CONSTRAINT fk_item_config
        FOREIGN KEY (configuration_id) REFERENCES bicycle_configurations (id)
        ON DELETE CASCADE ON UPDATE CASCADE,
    CONSTRAINT fk_item_component
        FOREIGN KEY (component_id) REFERENCES components (id)
        ON DELETE RESTRICT ON UPDATE CASCADE,
    CONSTRAINT fk_item_price_history
        FOREIGN KEY (price_history_id) REFERENCES price_history (id)
        ON DELETE SET NULL ON UPDATE CASCADE,
    CONSTRAINT chk_item_unit_price CHECK (unit_price > 0),
    CONSTRAINT chk_item_quantity CHECK (quantity > 0),
    CONSTRAINT chk_item_line_total CHECK (line_total > 0)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
