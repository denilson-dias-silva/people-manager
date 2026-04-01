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

-- 5. tabela para controle de tokens de sessão
CREATE TABLE refresh_tokens (
    id BIGSERIAL PRIMARY KEY,
    token VARCHAR(255) NOT NULL,
    expiration TIMESTAMP NOT NULL,
    user_id BIGINT NOT NULL,
    CONSTRAINT fk_user FOREIGN KEY (user_id) REFERENCES users(id)
);

INSERT INTO roles (name) VALUES
('ROLE_ADMIN'),
('ROLE_USER');

-- senha 123456
INSERT INTO users (username, password)
VALUES ('user_admin', '$2a$10$PKYTBi1Cf2aSLhVaSRBydOU6fDHVW3O.9ROQ6./WZ/U1NU9zSd9eK');

INSERT INTO public.users_roles (user_id, role_id)
VALUES(1, 1);