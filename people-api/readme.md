# Nota: sempre iniciar o docker antes do mcv install

# Iniciar o git tea
gitea-on 
http://localhost:3000/
user denilson
pass 251203


# Iniciar o docker:
na pasta do projeto: /mnt/arquivos_2/Projetos/Projetos Ativos/Java/workspace-git/prw-people-manager-2026/docker
docker compose up -d

# Parar doker:
docker compose down

# Alterações tabela:
docker exec -it people_postgres psql -U people_user -d people_db
DROP SCHEMA public CASCADE;
CREATE SCHEMA public;
ou
docker compose down -v
docker compose up -d

# Inicar a aplicação:
mvn spring-boot:run

# swagger:
http://localhost:8080/swagger-ui.html

## Imagens de usuário

O diretório externo padrão para imagens é `./data/user-images`. Ele pode ser alterado
pela variável de ambiente `USER_IMAGES_DIR`. O banco guarda apenas `thumbnail_key` e
`thumbnail_content_type`; o endpoint de upload e a entrega das imagens ainda não foram
implementados.

# Modelo Insert:

//person
{
	"name": "Denilson Dias",
	"email": "denilson.dias@email.com",
	"phone": "11991855119"
}

POST /roles
{
	"name": "ROLE_ADMIN"
}

POST /roles
{
	"name": "ROLE_USER"
}

POST /users
{
	"username": "admin",
	"password": "123456",
	"roleIds": [1]
}

## -------------------------------------------------------------------------

# Front
http://localhost:5173/

# Executar 
npm run dev
