## Fluxo, passo a passo
* exemplo click /users

1) O app já está montado no navegador.
Em main.jsx, o <App /> está dentro de <BrowserRouter>. Isso permite que o React Router acompanhe a URL e navegue entre telas.

2) O React Router trata o clique no <Link>.
O link de Navbar.jsx aponta para to="/users". O Router atualiza a URL para /users sem fazer a navegação tradicional do navegador — portanto, sem baixar e reconstruir todo o documento HTML.

3) A rota correspondente é selecionada.
Em AppRoutes.jsx, o caminho /users está associado a ProtectedRoute, Layout e UsersPage.

4) A rota verifica se há autenticação.
ProtectedRoute, em ProtectedRoute.jsx, procura o token. Se não houver, direciona para /. Se houver, permite exibir a página protegida e também gerencia o controle de inatividade da sessão.

5) O layout e a página são renderizados.
O Layout.jsx organiza cabeçalho, menu, conteúdo principal e rodapé. Dentro do conteúdo principal entra o UsersPage.

6) A lista começa carregando os dados.
Em UsersPage.jsx, a página inicia com loading = true e uma lista vazia. Depois da primeira renderização, o useEffect chama getUsers(). Enquanto a requisição está em andamento, aparece o spinner.

7) O frontend consulta a API.
userService.js faz um GET /users usando Axios. A base configurada em api.js é http://localhost:8080. O interceptor em interceptor.js acrescenta o token à requisição e, se a API responder 401 ou 403, tenta renovar o token e repetir a chamada.

8) A resposta atualiza a interface.
Quando os dados chegam, setUsers atualiza o estado; ao terminar, setLoading(false) encerra o carregamento. O React renderiza novamente a página: se houver usuários, mostra as linhas da tabela; se a lista vier vazia, mostra “Nenhum usuário cadastrado”.

9) Em resumo: clique → URL /users → seleção da rota (AppRoutes.jsx) → verificação do token (authService.js) → renderização da página/layout → requisição à API → atualização do estado → renderização da tabela.

10) Uma observação: o projeto usa React.StrictMode em main.jsx. Em desenvolvimento, o React pode executar novamente os efeitos para ajudar a detectar problemas; por isso, você pode observar mais de uma chamada a /users durante testes.