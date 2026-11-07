// Importa as funções do React usadas para criar e consumir o contexto.
import { createContext, useContext, useEffect, useState } from "react";

// Importa o hook que fornece o usuário autenticado e o estado de inicialização da autenticação.
import { useAuth } from "./AuthContext";

// Importa o serviço que consulta o summary na API.
import { getSummary } from "../services/messagingService";

// Cria o contexto que compartilhará resumo, carregamento, erro e função de atualização.
const MessagingContext = createContext(null);

// Define o provider que carregará o summary e disponibilizará os dados aos componentes filhos.
export function MessagingProvider({ children }) {
  // Obtém o usuário autenticado e aguarda a restauração inicial da sessão.
  const { user, ready } = useAuth();

  // Guarda o resumo recebido da API; começa vazio enquanto os dados não são carregados.
  const [summary, setSummary] = useState(null);

  // Indica se a chamada do summary está em andamento.
  const [loading, setLoading] = useState(false);

  // Guarda uma mensagem de erro caso a chamada à API falhe.
  const [error, setError] = useState(null);

  // Extrai o username para identificar mudanças de usuário sem depender da referência do objeto inteiro.
  const username = user?.username;

  // Carrega o summary quando a autenticação termina e há um usuário autenticado.
  useEffect(() => {
    // Se a autenticação ainda está sendo verificada, aguarda antes de consultar a API.
    if (!ready) {
      return;
    }

    // Se não há usuário autenticado, limpa os dados e não chama a API.
    if (!username) {
      setSummary(null);
      setLoading(false);
      setError(null);
      return;
    }

    // Cria um controlador para cancelar a requisição se o usuário mudar ou o provider desmontar.
    const controller = new AbortController();

    // Define uma função assíncrona que busca e armazena o summary.
    const loadSummary = async () => {
      // Indica que o carregamento começou e remove um erro anterior.
      setLoading(true);
      setError(null);

      try {
        // Busca as contagens e itens de mensagens e notificações.
        const data = await getSummary(controller.signal);

        // Guarda o primeiro agrupamento de mensagens, ou null se a API não retornou itens.
        const messages = data.messages?.[0] ?? null;

        // Guarda o primeiro agrupamento de notificações, ou null se a API não retornou itens.
        const notifications = data.notifications?.[0] ?? null;

        // Normaliza a resposta para que o restante do frontend use objetos, não arrays de agrupamentos.
        setSummary({ messages, notifications });
      } catch (requestError) {
        // Ignora erros causados pelo cancelamento da requisição.
        if (controller.signal.aborted) {
          return;
        }

        // Registra o erro para diagnóstico no console.
        console.error("Não foi possível carregar o summary de mensagens.", requestError);

        // Define uma mensagem que a interface poderá apresentar ao usuário.
        setError("Não foi possível carregar mensagens e notificações.");
      } finally {
        // Encerra o estado de carregamento se a requisição não foi cancelada.
        if (!controller.signal.aborted) {
          setLoading(false);
        }
      }
    };

    // Inicia a consulta sem bloquear a execução do efeito.
    loadSummary();

    // Cancela a requisição ao desmontar o provider ou quando as dependências mudarem.
    return () => controller.abort();
  }, [ready, username]);

  // Disponibiliza os dados e estados para todos os componentes dentro do provider.
  return (
    <MessagingContext.Provider value={{ summary, loading, error }}>
      {children}
    </MessagingContext.Provider>
  );
}

// Define um hook para os componentes acessarem o contexto de forma simples.
export function useMessaging() {
  // Lê o valor atual do contexto.
  const context = useContext(MessagingContext);

  // Avisa imediatamente se o hook for usado fora do MessagingProvider.
  if (!context) {
    throw new Error("useMessaging deve ser usado dentro de MessagingProvider");
  }

  // Retorna o resumo e os estados disponibilizados pelo provider.
  return context;
}