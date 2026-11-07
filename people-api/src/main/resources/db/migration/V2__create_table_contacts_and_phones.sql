-- V2__create_table_contacts_and_phones.sql

-- 1. Tabela Principal de Contatos
CREATE TABLE contacts (
                          id BIGSERIAL PRIMARY KEY,
                          user_id BIGSERIAL NOT NULL,
                          google_id VARCHAR(255) UNIQUE,
                          first_name VARCHAR(100) NOT NULL,
                          last_name VARCHAR(100),
                          email VARCHAR(150),
                          created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                          updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- 2. Tabela de Telefones (Relacionamento 1:N)
CREATE TABLE phones (
                        id BIGSERIAL PRIMARY KEY,
                        contact_id BIGINT NOT NULL,
                        phone_number VARCHAR(30) NOT NULL,
                        phone_type VARCHAR(20) DEFAULT 'MOBILE',
                        CONSTRAINT fk_phones_contact FOREIGN KEY (contact_id) REFERENCES contacts(id) ON DELETE CASCADE
);

-- Índices
CREATE INDEX idx_contacts_google_id ON contacts(google_id);
CREATE INDEX idx_contacts_email ON contacts(email);
CREATE INDEX idx_phones_contact_id ON phones(contact_id);