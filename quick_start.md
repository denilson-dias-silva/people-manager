## -------------------------------------------------------------------------

# 1 INICIAR O GIT TEA
no terminal 
* gitea-on
http://localhost:3000/
  user denilson
  pass 251203

## -------------------------------------------------------------------------

# 2 INICIAR DOCKER
na pasta do projeto: /prw-people-manager-2026/docker
* docker compose up -d (inicializa o docker)
* docker compose down (para o docker)
* Kafka: localhost:9092
* Mailpit SMTP: localhost:1025
* Mailpit UI: http://localhost:8025/

Se a API também estiver em um container na mesma rede do Compose, use
`KAFKA_BOOTSTRAP_SERVERS=kafka:29092` e `MAIL_HOST=mailpit`.

## -------------------------------------------------------------------------

# 3 INICIAR APLICAÇÃO:
na pasta do projeto: /prw-people-manager-2026/people-api
mvn spring-boot:run

## -------------------------------------------------------------------------
# 4 VISUALIZAR SWAGGER:
http://localhost:8080/swagger-ui.html

## -------------------------------------------------------------------------
# 5 INICIAR FRONT:
na pasta do projeto: /prw-people-manager-2026/people-front
npm run dev
http://localhost:5173/

## -------------------------------------------------------------------------
# 6 LOGIN FRONT:
* user: user_admin
* pass: 123456

## -------------------------------------------------------------------------
# 7 DATABASE PRODUÇÃO:
https://neon.com/

usuario: denilson.dias.silva@gmail.com
senha: 7scYuA.yh7uYZ3e

SPRING_DATASOURCE_USERNAME: neondb_owner
SPRING_DATASOURCE_PASSWORD: npg_pM9zGhm5stYK
SPRING_DATASOURCE_URL: jdbc:postgresql://ep-autumn-water-b67nlr9w-pooler.c-2.sa-east-1.aws.neon.tech/neondb?sslmode=require&channel_binding=require

## -------------------------------------------------------------------------
# 8 DEPLOY BACKEND:
https://render.com/
* login: github

## -------------------------------------------------------------------------
# 9 DEPLOY FRONT:
https://dash.cloudflare.com/
* login: github

## -------------------------------------------------------------------------
# 10 GOOGLE CLOUD:
https://console.cloud.google.com/

deploy em: https://people-manager.denilson-dias.workers.dev/

## -------------------------------------------------------------------------
# 11 MAILPIT:
http://localhost:8025/