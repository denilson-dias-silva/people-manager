-- 1. Tabela de Roles (Cargos/Papéis)
CREATE TABLE roles (
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(50) NOT NULL UNIQUE
);

-- 2. Tabela de Usuários (Acesso)
CREATE TABLE users (
    id BIGSERIAL PRIMARY KEY,
    username VARCHAR(50) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    enabled BOOLEAN DEFAULT TRUE
);

-- 3. Tabela de Relacionamento (Muitos-para-Muitos)
CREATE TABLE users_roles (
     user_id BIGINT NOT NULL,
     role_id BIGINT NOT NULL,
     PRIMARY KEY (user_id, role_id),
     CONSTRAINT fk_user
         FOREIGN KEY (user_id)
             REFERENCES users(id)
             ON DELETE CASCADE,
     CONSTRAINT fk_role
         FOREIGN KEY (role_id)
             REFERENCES roles(id)
             ON DELETE CASCADE
);

-- 4. Tabela de Pessoas (Dados Pessoais)
CREATE TABLE person (
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(120) NOT NULL,
    email VARCHAR(120) UNIQUE,
    phone VARCHAR(30),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

INSERT INTO roles (name) VALUES
('ROLE_ADMIN'),
('ROLE_USER');