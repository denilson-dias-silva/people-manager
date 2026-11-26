import { useEffect, useState } from "react";
import { getContacts, syncContacts } from "../../services/contactService";
import GridPagination from "../../components/GridPagination";

function ContactsPage() {
  const [contacts, setContacts] = useState([]);
  const [page, setPage] = useState(0);
  const [size, setSize] = useState(5);
  const [totalElements, setTotalElements] = useState(0);
  const [totalPages, setTotalPages] = useState(0);
  const [loading, setLoading] = useState(true);
  const [syncing, setSyncing] = useState(false);

  useEffect(() => {
    let isCurrentRequest = true;

    getContacts(page, size)
      .then((data) => {
        if (!isCurrentRequest) return;

        setContacts(data.content);
        setTotalElements(data.totalElements);
        setTotalPages(data.totalPages);
      })
      .catch((error) => {
        if (!isCurrentRequest) return;

        console.error("Erro ao carregar contatos:", error);
      })
      .finally(() => {
        if (isCurrentRequest) setLoading(false);
      });

    return () => {
      isCurrentRequest = false;
    };
  }, [page, size]);

  const handlePageChange = (nextPage) => {
    if (nextPage === page) return;

    setLoading(true);
    setPage(nextPage);
  };

  const handleSizeChange = (nextSize) => {
    if (nextSize === size) return;

    setLoading(true);
    setSize(nextSize);
    setPage(0);
  };

  // Handler acionado ao clicar no botão "Atualizar Contatos"
  const handleSync = async () => {
    setSyncing(true);
    try {
      const updatedData = await syncContacts(page, size);
      setContacts(updatedData.content);
      setTotalElements(updatedData.totalElements);
      setTotalPages(updatedData.totalPages);
    } catch (error) {
      console.error("Erro ao sincronizar contatos:", error);
    } finally {
      setSyncing(false);
    }
  };

  return (
    <div className="container-fluid">
      {/* Cabeçalho da página com título e botão de ação */}
      <div className="d-flex justify-content-between align-items-center mb-4">
        <h1 className="mb-0 fs-3">Gerenciador de Contatos</h1>
        <button
          className="btn btn-primary d-flex align-items-center gap-2"
          onClick={handleSync}
          disabled={syncing}
        >
          {syncing ? (
            <>
              <span className="spinner-border spinner-border-sm" role="status" aria-hidden="true"></span>
              Sincronizando...
            </>
          ) : (
            <>
              <i className="bi bi-arrow-repeat" aria-hidden="true" /> Atualizar Contatos
            </>
          )}
        </button>
      </div>

      {/* Exibição de Spinner ou Tabela */}
      {loading ? (
        <div className="text-center my-5">
          <div className="spinner-border text-primary" role="status">
            <span className="visually-hidden">Carregando contatos...</span>
          </div>
        </div>
      ) : (
        <div className="card shadow-sm border-0">
          <div className="card-body p-0">
            <div className="table-responsive">
              <table className="table table-hover align-middle mb-0">
                <thead className="table-dark">
                  <tr>
                    <th>Nome</th>
                    <th>Sobrenome</th>
                    <th>E-mail</th>
                    <th>Telefones</th>
                  </tr>
                </thead>
                <tbody>
                  {contacts.length === 0 ? (
                    <tr>
                      <td colSpan="4" className="text-center py-4 text-muted">
                        Nenhum contato cadastrado. Clique em "Atualizar Contatos" para sincronizar com o Gmail.
                      </td>
                    </tr>
                  ) : (
                    contacts.map((contact) => (
                      <tr key={contact.id}>
                        <td className="fw-semibold">{contact.firstName}</td>
                        <td>{contact.lastName || "-"}</td>
                        <td>{contact.email || "-"}</td>
                        <td>
                          {contact.phones && contact.phones.length > 0 ? (
                            <div className="d-flex flex-wrap gap-1">
                              {contact.phones.map((phone) => (
                                <span
                                  key={phone.id || phone.phoneNumber}
                                  className={`badge ${
                                    phone.phoneType === "WORK" ? "bg-info text-dark" : "bg-secondary"
                                  }`}
                                >
                                  {phone.phoneNumber} <small>({phone.phoneType})</small>
                                </span>
                              ))}
                            </div>
                          ) : (
                            <span className="text-muted small">Sem telefone</span>
                          )}
                        </td>
                      </tr>
                    ))
                  )}
                </tbody>
              </table>
            </div>
          </div>
          <GridPagination
            page={page}
            size={size}
            totalElements={totalElements}
            totalPages={totalPages}
            onPageChange={handlePageChange}
            onSizeChange={handleSizeChange}
            itemLabel="contatos"
          />
        </div>
      )}
    </div>
  );
}

export default ContactsPage;