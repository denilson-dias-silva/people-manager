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
    name VARCHAR(255) NOT NULL,
    email VARCHAR(120) NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT NULL,
    enabled BOOLEAN DEFAULT TRUE,
    thumbnail_key VARCHAR(255),
    thumbnail_content_type VARCHAR(100)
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

-- 5. tabela para controle de tokens de sessão
CREATE TABLE refresh_tokens (
    id BIGSERIAL PRIMARY KEY,
    token VARCHAR(255) NOT NULL,
    expiration TIMESTAMP NOT NULL,
    user_id BIGINT NOT NULL,
    CONSTRAINT fk_refresh_tokens_user FOREIGN KEY (user_id) REFERENCES users(id)
);

CREATE TABLE permissions (
     id BIGSERIAL PRIMARY KEY,
     name VARCHAR(100) NOT NULL UNIQUE
);

CREATE TABLE roles_permissions (
   role_id BIGINT NOT NULL,
   permission_id BIGINT NOT NULL,
   PRIMARY KEY (role_id, permission_id),
   FOREIGN KEY (role_id) REFERENCES roles(id),
   FOREIGN KEY (permission_id) REFERENCES permissions(id)
);

INSERT INTO roles (name) VALUES
    ('ROLE_ADMIN'),
    ('ROLE_USER');

-- senha 123456
INSERT INTO users (username, password, name, email, created_at, thumbnail_key, thumbnail_content_type) VALUES
    (
        'user_admin',
        '$2a$10$PKYTBi1Cf2aSLhVaSRBydOU6fDHVW3O.9ROQ6./WZ/U1NU9zSd9eK',
        'Ken Takakura',
        'denilson_dias@icloud.com',
        CURRENT_DATE,
        NULL,
        NULL
    ),
    (
        'user_default',
        '$2a$10$PKYTBi1Cf2aSLhVaSRBydOU6fDHVW3O.9ROQ6./WZ/U1NU9zSd9eK',
        'Momo Ayase',
        'denilson.dias.silva@gmail.com',
        CURRENT_DATE,
        NULL,
        NULL
    );

INSERT INTO users_roles (user_id, role_id) VALUES
    (1, 1),
    (2, 2);

INSERT INTO permissions (name) VALUES
    ('READ_USER'),
    ('CREATE_USER'),
    ('UPDATE_USER'),
    ('DELETE_USER'),

    ('READ_PERSON'),
    ('CREATE_PERSON'),
    ('UPDATE_PERSON'),
    ('DELETE_PERSON');

-- ROLE_ADMIN → tudo
INSERT INTO roles_permissions
SELECT r.id, p.id
FROM roles r, permissions p
WHERE r.name = 'ROLE_ADMIN';

-- ROLE_USER → apenas leitura
INSERT INTO roles_permissions (role_id, permission_id)
SELECT r.id, p.id
FROM roles r JOIN permissions p ON p.name IN ('READ_USER', 'READ_PERSON')
WHERE r.name = 'ROLE_USER';