CREATE DATABASE IF NOT EXISTS propertyflow
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE propertyflow;

CREATE TABLE IF NOT EXISTS users (
                                     id BIGINT NOT NULL AUTO_INCREMENT,
                                     full_name VARCHAR(255) NOT NULL,
    email VARCHAR(255) NOT NULL,
    password VARCHAR(255) NOT NULL,
    role VARCHAR(20) NOT NULL DEFAULT 'AGENT',
    active BIT(1) NOT NULL DEFAULT b'0',
    PRIMARY KEY (id),
    UNIQUE KEY uk_users_email (email)
    ) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS properties (
                                          id BIGINT NOT NULL AUTO_INCREMENT,
                                          category VARCHAR(31) NOT NULL,
    title VARCHAR(255) NOT NULL,
    description VARCHAR(2000),
    type VARCHAR(20) NOT NULL,
    city VARCHAR(255) NOT NULL,
    sector VARCHAR(255),
    address VARCHAR(255),
    price BIGINT NOT NULL,
    area_sqft DOUBLE NOT NULL,
    latitude DOUBLE NOT NULL,
    longitude DOUBLE NOT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'AVAILABLE',
    agent_id BIGINT NOT NULL,
    created_at DATETIME(6) NOT NULL,
    bedrooms INT,
    bathrooms INT,
    floors INT,
    plot_number VARCHAR(255),
    PRIMARY KEY (id),
    CONSTRAINT fk_properties_agent FOREIGN KEY (agent_id) REFERENCES users (id)
    ) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS clients (
                                       id BIGINT NOT NULL AUTO_INCREMENT,
                                       full_name VARCHAR(255) NOT NULL,
    phone VARCHAR(255) NOT NULL,
    email VARCHAR(255),
    budget BIGINT NOT NULL,
    preferred_type VARCHAR(20),
    preferred_city VARCHAR(255),
    min_area_sqft DOUBLE,
    preferred_latitude DOUBLE,
    preferred_longitude DOUBLE,
    radius_km DOUBLE,
    notes VARCHAR(1000),
    agent_id BIGINT NOT NULL,
    created_at DATETIME(6) NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT fk_clients_agent FOREIGN KEY (agent_id) REFERENCES users (id)
    ) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS leads (
                                     id BIGINT NOT NULL AUTO_INCREMENT,
                                     client_id BIGINT NOT NULL,
                                     stage VARCHAR(20) NOT NULL DEFAULT 'NEW',
    follow_up_date DATE,
    notes VARCHAR(1000),
    created_at DATETIME(6) NOT NULL,
    updated_at DATETIME(6) NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT fk_leads_client FOREIGN KEY (client_id) REFERENCES clients (id)
    ) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS visits (
                                      id BIGINT NOT NULL AUTO_INCREMENT,
                                      property_id BIGINT NOT NULL,
                                      client_id BIGINT NOT NULL,
                                      agent_id BIGINT NOT NULL,
                                      start_time DATETIME(6) NOT NULL,
    end_time DATETIME(6) NOT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'SCHEDULED',
    notes VARCHAR(1000),
    created_at DATETIME(6) NOT NULL,
    PRIMARY KEY (id),
    KEY idx_visit_agent_start (agent_id, start_time),
    CONSTRAINT fk_visits_property FOREIGN KEY (property_id) REFERENCES properties (id),
    CONSTRAINT fk_visits_client FOREIGN KEY (client_id) REFERENCES clients (id),
    CONSTRAINT fk_visits_agent FOREIGN KEY (agent_id) REFERENCES users (id)
    ) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS deals (
                                     id BIGINT NOT NULL AUTO_INCREMENT,
                                     property_id BIGINT NOT NULL,
                                     agent_id BIGINT NOT NULL,
                                     buyer_name VARCHAR(255) NOT NULL,
    buyer_phone VARCHAR(255),
    sale_price BIGINT NOT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'PENDING',
    commission_total BIGINT NOT NULL,
    agent_share BIGINT NOT NULL,
    agency_share BIGINT NOT NULL,
    created_at DATETIME(6) NOT NULL,
    decided_at DATETIME(6),
    PRIMARY KEY (id),
    CONSTRAINT fk_deals_property FOREIGN KEY (property_id) REFERENCES properties (id),
    CONSTRAINT fk_deals_agent FOREIGN KEY (agent_id) REFERENCES users (id)
    ) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS notifications (
                                             id BIGINT NOT NULL AUTO_INCREMENT,
                                             user_id BIGINT NOT NULL,
                                             type VARCHAR(20) NOT NULL,
    message VARCHAR(500) NOT NULL,
    link VARCHAR(255),
    is_read BIT(1) NOT NULL DEFAULT b'0',
    created_at DATETIME(6) NOT NULL,
    PRIMARY KEY (id),
    KEY idx_notifications_user_created (user_id, created_at),
    CONSTRAINT fk_notifications_user FOREIGN KEY (user_id) REFERENCES users (id)
    ) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS commission_settings (
                                                   id BIGINT NOT NULL,
                                                   residential_rate DOUBLE NOT NULL,
                                                   commercial_rate DOUBLE NOT NULL,
                                                   plot_rate DOUBLE NOT NULL,
                                                   agent_share_percent DOUBLE NOT NULL,
                                                   PRIMARY KEY (id)
    ) ENGINE=InnoDB;

INSERT INTO commission_settings (id, residential_rate, commercial_rate, plot_rate, agent_share_percent)
VALUES (1, 2.0, 2.5, 1.5, 50.0)
    ON DUPLICATE KEY UPDATE id = id;