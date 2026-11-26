# 📘 Frontend – People Manager

Este projeto é o frontend da aplicação **People Manager**, desenvolvido com **React + Vite**, consumindo uma API REST em Spring Boot com autenticação JWT.

---

# 🧱 Arquitetura do Projeto

O projeto segue uma estrutura modular inspirada em boas práticas de frontend moderno, com separação clara de responsabilidades.

```plaintext
src/
├── api/          # Configuração de comunicação HTTP (Axios)
├── assets/       # Arquivos estáticos (imagens, ícones, etc.)
├── components/   # Componentes reutilizáveis (botões, inputs, etc.)
├── pages/        # Páginas da aplicação (Login, Dashboard, etc.)
├── routes/       # Configuração de rotas
├── services/     # Regras de negócio (ex: autenticação)
├── hooks/        # Hooks customizados
├── context/      # Gerenciamento de estado global
└── utils/        # Funções utilitárias
```

---

# 🌐 Comunicação com API

## 📁 `src/api/api.js`

Responsável por criar uma instância centralizada do Axios. A URL da API é lida da variável `VITE_API_URL`, definida conforme o ambiente:

* `.env.development`: usada ao executar `npm run dev` (local: `http://localhost:8080`)
* `.env.production`: usada ao executar `npm run build` (produção: `https://people-api-yx2q.onrender.com`)

Para apontar para outra API, altere o valor nesses arquivos ou defina `VITE_API_URL` no ambiente de build/deploy. No Render, configure essa variável no serviço frontend e faça um novo deploy para que o valor seja incorporado ao build.

> Variáveis `VITE_*` são incluídas no código enviado ao navegador; use-as somente para configurações públicas, nunca para senhas ou segredos.

O OAuth do Google usa `VITE_GOOGLE_CLIENT_ID` nos arquivos `.env.development` e `.env.production`. Configure esse ID de cliente como uma variável pública do frontend nos ambientes de deploy e cadastre a origem do frontend no cliente OAuth do Google. O fluxo de contatos solicita somente o escopo `https://www.googleapis.com/auth/contacts.readonly`; habilite a People API no projeto Google Cloud correspondente.

### Benefício:

Evita repetição de URL e facilita manutenção.

---

## 📁 `src/api/interceptor.js`

Responsável por interceptar requisições HTTP e adicionar o token JWT automaticamente.

### Função:

* Injetar o header `Authorization` em todas as requisições
* Garantir autenticação automática

```javascript
config.headers.Authorization = `Bearer ${token}`;
```

### Analogia:

Equivalente ao `JwtAuthenticationFilter` no backend.

---

# 🔐 Autenticação

## 📁 `src/services/authService.js`

Camada responsável por gerenciar os tokens no frontend.

### Funções principais:

* Salvar token (`setToken`)
* Recuperar token (`getToken`)
* Remover token (`removeToken`)

### Exemplo:

```javascript
localStorage.setItem("access_token", token);
```

### Benefício:

Evita uso direto do `localStorage` espalhado pelo código.

---

# 📄 Páginas

## 📁 `src/pages/Login.jsx`

Responsável pela interface de login.

### Função:

* Capturar dados do usuário
* Disparar requisição de autenticação
* Renderizar formulário

### Responsabilidades:

* UI + interação

---

# 🔀 Rotas

## 📁 `src/routes/AppRoutes.jsx`

Gerencia a navegação da aplicação.

### Função:

Mapear URLs para páginas:

```plaintext
/ → Login
```

### Ferramenta:

React Router

---

# 🚀 Inicialização da Aplicação

## 📁 `src/App.jsx`

Componente raiz da aplicação.

### Função:

* Inicializar rotas
* Estruturar o app

```jsx
function App() {
  return <AppRoutes />;
}
```

---

# 🧠 Conceitos Aplicados

Este projeto aplica conceitos modernos de desenvolvimento frontend:

* Separação de responsabilidades
* Arquitetura modular
* Centralização de configuração HTTP
* Interceptors para autenticação
* Estrutura escalável
* Preparação para gerenciamento de estado global

---

# 🔐 Fluxo de Autenticação (Planejado)

1. Usuário envia login (`username` + `password`)
2. API retorna:

   * `accessToken`
   * `refreshToken`
3. Tokens são armazenados no frontend
4. Interceptor adiciona token automaticamente nas requisições
5. Rotas protegidas validam autenticação

---

# 📦 Tecnologias Utilizadas

* React
* Vite
* Axios
* React Router

---

# 🚀 Próximos Passos

* Implementar login real com API
* Armazenamento de tokens
* Proteção de rotas
* Refresh automático de token
* CRUD de usuários
* Controle de acesso por roles

---

# 📌 Observações

Este projeto foi estruturado com foco em:

✔ Escalabilidade
✔ Manutenibilidade
✔ Boas práticas de mercado

---

# 👨‍💻 Autor

Projeto desenvolvido como parte de estudo avançado de arquitetura fullstack (Java + React).
