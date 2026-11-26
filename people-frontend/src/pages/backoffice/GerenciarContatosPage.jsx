import { useEffect, useState } from "react";
import { getContacts, syncContacts, deleteContact, updateContact } from "../../services/contactService";
import { useGoogleLogin } from "@react-oauth/google";
import GridPagination from "../../components/GridPagination";
import Breadcrumb from "../../components/Breadcrumb";
import Loading from "../../components/Loading";
import ModalConfirmacao from "../../components/ModalConfirmacao";
import { ExportarCsv } from "../../utils/csv";

function GerenciarContatosPage() {
  const CONTACTS_READONLY_SCOPE = "https://www.googleapis.com/auth/contacts.readonly";

  const [contacts, setContacts] = useState([]);
  const [loading, setLoading] = useState(true);
  const [page, setPage] = useState(0);
  const [size, setSize] = useState(5);
  const [totalElements, setTotalElements] = useState(0);
  const [totalPages, setTotalPages] = useState(0);
  const [error, setError] = useState("");
  const [syncing, setSyncing] = useState(false);
  const [syncSuccess, setSyncSuccess] = useState(false);
  const [selectedContactId, setSelectedContactId] = useState(null);
  const [selectedContact, setSelectedContact] = useState(null);
  const [contactForm, setContactForm] = useState({firstName: "",lastName: "",email: ""});
  const [deletingContact, setDeletingContact] = useState(false);
  const [deleteError, setDeleteError] = useState("");
  const [deleteSuccess, setDeleteSuccess] = useState("");
  const [updatingContact, setUpdatingContact] = useState(false);
  const [updateError, setUpdateError] = useState("");
  const [updateSuccess, setUpdateSuccess] = useState("");
  const [showEditContactModal, setShowEditContactModal] = useState(false);
  const [exportingContacts, setExportingContacts] = useState(false);

  useEffect(() => {
    if (!showEditContactModal) return undefined;

    const handleKeyDown = (event) => {
      if (event.key === "Escape" && !updatingContact) {
        setShowEditContactModal(false);
      }
    };

    document.body.classList.add("modal-open");
    document.addEventListener("keydown", handleKeyDown);

    return () => {
      document.body.classList.remove("modal-open");
      document.removeEventListener("keydown", handleKeyDown);
    };
  }, [showEditContactModal, updatingContact]);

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
        setError("Não foi possível carregar os contatos.");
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
    setError("");
    setPage(nextPage);
  };

  const handleSizeChange = (nextSize) => {
    if (nextSize === size) return;

    setLoading(true);
    setError("");
    setSize(nextSize);
    setPage(0);
  };

  const handleGoogleAuthorized = async (tokenResponse) => {
    const accessToken = tokenResponse?.access_token;
    if (!accessToken) {
      setError("O Google não retornou um token de acesso.");
      setSyncing(false);
      return;
    }

    try {
      const updatedData = await syncContacts(page, size, accessToken);
      setContacts(updatedData.content);
      setTotalElements(updatedData.totalElements);
      setTotalPages(updatedData.totalPages);
      setSyncSuccess(true);
    } catch (error) {
      console.error("Erro ao sincronizar contatos.", {
        status: error.response?.status,
      });
      setError("Não foi possível sincronizar os contatos.");
    } finally {
      setSyncing(false);
    }
  };

  const startAuthorization = useGoogleLogin({
    scope: CONTACTS_READONLY_SCOPE,
    onSuccess: handleGoogleAuthorized,
    onError: (oauthError) => {
      console.error("Falha ao autorizar acesso aos contatos Google.", oauthError);
      setError("Não foi possível autorizar o acesso aos contatos Google.");
      setSyncing(false);
    },
    onNonOAuthError: (oauthError) => {
      console.error("O fluxo de autorização Google foi interrompido.", oauthError);
      setError("A janela de autorização do Google foi fechada ou não pôde ser aberta.");
      setSyncing(false);
    },
  });

  const handleSync = () => {
    setError("");
    setSyncSuccess(false);
    setSyncing(true);
    startAuthorization();
  };

  const handleDeleteContact = async () => {
    if (selectedContactId === null) return;

    setDeletingContact(true);
    setDeleteError("");
    setDeleteSuccess("");

    try {
      await deleteContact(selectedContactId);

      const remainingElements = totalElements - 1;
      const lastPage = Math.max(0, Math.ceil(remainingElements / size) - 1);

      setContacts((currentContacts) =>
        currentContacts.filter((contact) => contact.id !== selectedContactId),
      );
      setTotalElements(remainingElements);
      setTotalPages(Math.ceil(remainingElements / size));
      setSelectedContactId(null);
      setDeleteSuccess("Contato excluído com sucesso.");

      if (page > lastPage) {
        setPage(lastPage);
      }
    } catch (error) {
      console.error("Erro ao excluir contato.", {
        status: error.response?.status,
      });
      setDeleteError("Não foi possível excluir o contato.");
    } finally {
      setDeletingContact(false);
    }
  };

  const handleUpdateContact = async (contactId, contactData) => {
    setUpdatingContact(true);
    setUpdateError("");
    setUpdateSuccess("");

    try {
      await updateContact(contactId, contactData);
      setContacts((currentContacts) =>
        currentContacts.map((contact) =>
          contact.id === contactId ? { ...contact, ...contactData } : contact,
        ),
      );
      setUpdateSuccess("Contato atualizado com sucesso.");
      setShowEditContactModal(false);
    } catch (error) {
      console.error("Erro ao atualizar contato.", {
        status: error.response?.status,
      });
      setUpdateError("Não foi possível atualizar o contato.");
    } finally {
      setUpdatingContact(false);
    }
  };

  const handleUpdateContactSubmit = (event) => {
    event.preventDefault();
    if (!selectedContact) return;

    void handleUpdateContact(selectedContact.id, {
      ...selectedContact,
      ...contactForm,
    });
  };

  const handleContactFormChange = (event) => {
    const { name, value } = event.target;
    setContactForm((currentForm) => ({ ...currentForm, [name]: value }));
  };

  const handleExportCsv = async () => {
    setExportingContacts(true);
    setError("");

    try {
      const firstPage = await getContacts(0, size);
      const allPages = [firstPage];

      for (let currentPage = 1; currentPage < firstPage.totalPages; currentPage += 1) {
        allPages.push(await getContacts(currentPage, size));
      }

      const allContacts = allPages.flatMap((contactPage) => contactPage.content);
      const contactsToExport = allContacts.map((contact) => ({
        Nome: contact.firstName,
        Sobrenome: contact.lastName,
        "E-mail": contact.email,
        Telefones: contact.phones
          ?.map((phone) =>
            [phone.phoneNumber, phone.phoneType].filter(Boolean).join(" "),
          )
          .join(" | "),
      }));

      ExportarCsv(contactsToExport, "contatos.csv");
    } catch (exportError) {
      console.error("Erro ao exportar contatos para CSV.", exportError);
      setError("Não foi possível carregar todos os contatos para exportação.");
    } finally {
      setExportingContacts(false);
    }
  };

  return (
    <div className="container-fluid">
      <Breadcrumb title="Gerenciamento de Contatos" items={[{ label: "Home", to: "/home" }]} />

      {loading ? (
        <Loading />
      ) : (
          <div className="">
            {deleteSuccess && (
              <div className="alert alert-success alert-dismissible fade show" role="status">
                {deleteSuccess}
                <button
                  type="button"
                  className="btn-close"
                  aria-label="Fechar"
                  onClick={() => setDeleteSuccess("")}
                />
              </div>
            )}
            {updateSuccess && (
              <div className="alert alert-success alert-dismissible fade show" role="status">
                {updateSuccess}
                <button
                  type="button"
                  className="btn-close"
                  aria-label="Fechar"
                  onClick={() => setUpdateSuccess("")}
                />
              </div>
            )}
            {error && (
              <div className="alert alert-danger alert-dismissible fade show" role="status">
                {error}
                <button
                  type="button"
                  className="btn-close"
                  aria-label="Fechar"
                  onClick={() => setError("")}
                />                
              </div>
            )}
            <div className="row">

              <div className="col-12">
                <div className="card mb-4">
                  <div className="card-header">
                    <div className="row g-2 align-items-center">
                      <div className="col-12 col-md-4">
                        <h3 className="card-title">Listagem de Contatos</h3>
                      </div>
                      <div className="col-12 col-md-8">
                        <div className="d-flex flex-wrap justify-content-md-end gap-2">
                          <button 
                            id="export-csv" 
                            type="button" 
                            className="btn btn-sm btn-outline-secondary" 
                            onClick={handleExportCsv}
                            disabled={totalElements === 0 || exportingContacts}
                            aria-label="Exportar todos os contatos para CSV"
                          >
                            {exportingContacts ? (
                              <>
                                <span className="spinner-border spinner-border-sm me-1" role="status" aria-hidden="true" />
                                Exportando...
                              </>
                            ) : (
                              <>
                                <i className="bi bi-filetype-csv me-1" aria-hidden="true"></i>
                                Exportar CSV
                              </>
                            )}
                          </button>
                          <button
                            type="button"
                            className="btn btn-sm btn-primary"
                            onClick={handleSync}
                            disabled={syncing}
                          >
                            {syncing ? (
                              <>
                                <span className="spinner-border spinner-border-sm" role="status" aria-hidden="true"></span>
                                Autorizando e sincronizando...
                              </>
                            ) : (
                              <>
                                <i className="bi bi-arrow-repeat" aria-hidden="true" /> Atualizar Contatos
                              </>
                            )}
                          </button>

                        </div>
                      </div>
                    </div>
                  </div>

                  {syncSuccess && (
                    <div className="alert alert-success alert-dismissible fade show m-3 mb-0" role="status">
                      Contatos sincronizados com sucesso.
                      <button type="button" className="btn-close" data-bs-dismiss="alert" aria-label="Close"></button>
                    </div>
                  )}

                  <div className="card-body p-0">
                    <div className="table-responsive">
                      
                      <table className="table table-hover align-middle m-0">
                        <thead>
                          <tr>
                            <th scope="col">Nome</th>
                            <th scope="col">Sobrenome</th>
                            <th scope="col">E-mail</th>
                            <th scope="col">Telefones</th>
                            <th className="text-end" scope="col">Ações</th>
                          </tr>
                        </thead>
                        <tbody>
                          {contacts.length === 0 ? (
                            <tr>
                              <td colSpan="5" className="text-center py-4 text-muted">
                                Nenhum contato cadastrado.
                              </td>
                            </tr>
                          ) : (
                            contacts.map((contact) => (
                              <tr key={contact.id}>
                                <td className="fw-semibold">{contact.firstName}</td>
                                <td>{contact.lastName || "-"}</td>
                                <td>{contact.email || "-"}</td>
                                <td>
                                  {contact.phones?.length ? (
                                    <div className="d-flex flex-wrap gap-1">
                                      {contact.phones.map((phone) => (
                                        <span
                                          key={phone.id || phone.phoneNumber}
                                          className={`badge ${
                                            phone.phoneType === "WORK"
                                              ? "bg-info text-dark"
                                              : "bg-secondary"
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
                                <td className="text-end">
                                  <div className="btn-group btn-group-sm">
                                    <button 
                                      type="button" 
                                      className="btn btn-outline-secondary" 
                                      aria-label={`Editar ${contact.firstName} ${contact.lastName || ""}`.trim()}
                                      onClick={() => {
                                        setSelectedContact(contact);
                                        setUpdateError("");
                                        setUpdateSuccess("");
                                        setShowEditContactModal(true);
                                        setContactForm({
                                          firstName: contact.firstName || "",
                                          lastName: contact.lastName || "",
                                          email: contact.email || "",
                                        });
                                      }}
                                    >
                                      <i className="bi bi-pencil" aria-hidden="true"> </i>
                                    </button>
                                    <button
                                      type="button"
                                      className="btn btn-outline-danger"
                                      aria-label={`Excluir ${contact.firstName} ${contact.lastName || ""}`.trim()}
                                      onClick={() => {
                                        setSelectedContactId(contact.id);
                                        setDeleteError("");
                                        setDeleteSuccess("");
                                      }}
                                    >
                                      <i className="bi bi-trash" aria-hidden="true"> </i>
                                    </button>
                                  </div>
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
                    itemLabel='contatos'
                  />
                </div>
              </div>
            </div>
            <ModalConfirmacao
              id="modal-delete-contact"
              show={selectedContactId !== null}
              onClose={() => setSelectedContactId(null)}
              title="Excluir Contato"
              message="Tem certeza que deseja excluir este Contato? Esta ação não pode ser desfeita."
              confirmText={deletingContact ? "Excluindo..." : "Excluir Contato"}
              onConfirm={handleDeleteContact}
              confirming={deletingContact}
              confirmDisabled={selectedContactId === null}
              error={deleteError}
            />
            {showEditContactModal && (
              <>
                <div className="modal-backdrop fade show" />
                <div
                  className="modal fade show d-block"
                  id="modal-edit-contact"
                  tabIndex={-1}
                  aria-labelledby="modal-edit-contact-label"
                  aria-modal="true"
                  role="dialog"
                >
                  <div className="modal-dialog">
                    <div className="modal-content">
                      <form onSubmit={handleUpdateContactSubmit}>
                        <div className="modal-header">
                          <h5 className="modal-title" id="modal-edit-contact-label">
                            Editar contato{selectedContact ? `: ${selectedContact.firstName}` : ""}
                          </h5>
                          <button
                            type="button"
                            className="btn-close"
                            aria-label="Fechar"
                            onClick={() => setShowEditContactModal(false)}
                            disabled={updatingContact}
                          />
                        </div>

                        <div className="modal-body">
                          {updateError && (
                            <div className="alert alert-danger" role="alert">
                              {updateError}
                            </div>
                          )}
                          <div className="mb-3">
                            <label htmlFor="edit-contact-first-name" className="form-label">Nome</label>
                            <input
                              type="text"
                              className="form-control"
                              id="edit-contact-first-name"
                              name="firstName"
                              value={contactForm.firstName}
                              onChange={handleContactFormChange}
                              required
                            />
                          </div>

                          <div className="mb-3">
                            <label htmlFor="edit-contact-last-name" className="form-label">Sobrenome</label>
                            <input
                              type="text"
                              className="form-control"
                              id="edit-contact-last-name"
                              name="lastName"
                              value={contactForm.lastName}
                              onChange={handleContactFormChange}
                              required
                            />
                          </div>

                          <div className="mb-3">
                            <label htmlFor="edit-contact-email" className="form-label">E-mail</label>
                            <input
                              type="email"
                              className="form-control"
                              id="edit-contact-email"
                              name="email"
                              value={contactForm.email}
                              onChange={handleContactFormChange}
                              required
                            />
                          </div>
                        </div>

                        <div className="modal-footer">
                          <button
                            type="button"
                            className="btn btn-secondary"
                            onClick={() => setShowEditContactModal(false)}
                            disabled={updatingContact}
                          >
                            Cancelar
                          </button>
                          <button type="submit" className="btn btn-primary" disabled={updatingContact || !selectedContact}>
                            {updatingContact ? "Atualizando..." : "Atualizar"}
                          </button>
                        </div>
                      </form>
                    </div>
                  </div>
                </div>
              </>
            )}


          </div>
      )}
    </div>
  );
}

export default GerenciarContatosPage;