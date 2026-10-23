# Como adicionar um componente

1. Criar o Serviço de API (src/services/contactService.js)
    Na sua pasta src/services, crie o arquivo contactService.js para isolar as chamadas Axios para a API:

2. Criar o Componente da Tela (src/pages/ContactsPage.jsx)
   Crie o arquivo ContactsPage.jsx dentro de src/pages. Ele gerencia a busca inicial dos dados, o estado do botão de 
   atualização e a renderização dos telefones na tabela Bootstrap:

3. Registrando a Nova Rota (src/routes/AppRoutes.jsx)
   Adicione a nova rota para mapear o caminho /contacts:

4. Adicionando o Link no Menu (Navbar.jsx ou Header.jsx)
   Insira o atalho para a tela de contatos na sua barra de navegação: