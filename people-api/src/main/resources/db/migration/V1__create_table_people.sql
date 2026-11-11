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
    status INTEGER,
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

-- senha 124578
INSERT INTO users (username, password, name, email, status, created_at, thumbnail_key, thumbnail_content_type) VALUES
    (
        'user01',
        '$2a$10$0SSc5BDwsjfLSsCv8QxP1eHX5KaGbbKD0YqJP5yhYYVmnlb./kti.',
        'Peter Parker',
        'denilson.dias.silva@gmail.com',
        2,
        CURRENT_TIMESTAMP,
        NULL,
        NULL
    ),
    (
        'user02',
        '$2a$10$0SSc5BDwsjfLSsCv8QxP1eHX5KaGbbKD0YqJP5yhYYVmnlb./kti.',
        'Tony Stark',
        'tony.stark@gmail.com',
        2,
        CURRENT_TIMESTAMP,
        NULL,
        NULL
    ),
    (
        'user03',
        '$2a$10$0SSc5BDwsjfLSsCv8QxP1eHX5KaGbbKD0YqJP5yhYYVmnlb./kti.',
        'Steve Rogers',
        'steve.rogers@gmail.com',
        2,
        CURRENT_TIMESTAMP,
        NULL,
        NULL
    ),
    (
        'user04',
        '$2a$10$0SSc5BDwsjfLSsCv8QxP1eHX5KaGbbKD0YqJP5yhYYVmnlb./kti.',
        'Bruce Banner',
        'bruce.banner@gmail.com',
        2,
        CURRENT_TIMESTAMP,
        NULL,
        NULL
    ),
    (
        'user05',
        '$2a$10$0SSc5BDwsjfLSsCv8QxP1eHX5KaGbbKD0YqJP5yhYYVmnlb./kti.',
        'Stephen Stran',
        'stephen.strange@gmail.com',
        2,
        CURRENT_TIMESTAMP,
        NULL,
        NULL
    ),
    (
        'user06',
        '$2a$10$0SSc5BDwsjfLSsCv8QxP1eHX5KaGbbKD0YqJP5yhYYVmnlb./kti.',
        'Matthew Murdock',
        'matthew.murdock@gmail.com',
        2,
        CURRENT_TIMESTAMP,
        NULL,
        NULL
    ),
    (
        'user07',
        '$2a$10$0SSc5BDwsjfLSsCv8QxP1eHX5KaGbbKD0YqJP5yhYYVmnlb./kti.',
        'Wade Wilson',
        'wade.wilson@gmail.com',
        2,
        CURRENT_TIMESTAMP,
        NULL,
        NULL
    ),
    (
        'user08',
        '$2a$10$0SSc5BDwsjfLSsCv8QxP1eHX5KaGbbKD0YqJP5yhYYVmnlb./kti.',
        'Scott Summer',
        'scott.summers@gmail.com',
        2,
        CURRENT_TIMESTAMP,
        NULL,
        NULL
    ),
    (
        'user09',
        '$2a$10$0SSc5BDwsjfLSsCv8QxP1eHX5KaGbbKD0YqJP5yhYYVmnlb./kti.',
        'Jean Grey',
        'jean.grey@gmail.com',
        2,
        CURRENT_TIMESTAMP,
        NULL,
        NULL
    ),
    (
        'user10',
        '$2a$10$0SSc5BDwsjfLSsCv8QxP1eHX5KaGbbKD0YqJP5yhYYVmnlb./kti.',
        'Charles Xavier',
        'charles.xavier@gmail.com',
        3,
        CURRENT_TIMESTAMP,
        NULL,
        NULL
    ),
    (
        'user11',
        '$2a$10$0SSc5BDwsjfLSsCv8QxP1eHX5KaGbbKD0YqJP5yhYYVmnlb./kti.',
        'Reed Richards',
        'reed.richards@gmail.com',
        4,
        CURRENT_TIMESTAMP,
        NULL,
        NULL
    ),
    (
        'user12',
        '$2a$10$0SSc5BDwsjfLSsCv8QxP1eHX5KaGbbKD0YqJP5yhYYVmnlb./kti.',
        'Sue Storm',
        'sue.storm@gmail.com',
        3,
        CURRENT_TIMESTAMP,
        NULL,
        NULL
    ),    
    (
        'user13',
        '$2a$10$0SSc5BDwsjfLSsCv8QxP1eHX5KaGbbKD0YqJP5yhYYVmnlb./kti.',
        'Hank Pym',
        'hank.pym@gmail.com',
        4,
        CURRENT_TIMESTAMP,
        NULL,
        NULL
    );    

INSERT INTO users_roles (user_id, role_id) VALUES
    (1, 1),
    (2, 1),
    (3, 2),
    (4, 2),
    (5, 2),
    (6, 2),
    (7, 2),
    (8, 2),
    (9, 2),
    (10, 2),
    (11, 2),
    (12, 2),
    (13, 2);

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
