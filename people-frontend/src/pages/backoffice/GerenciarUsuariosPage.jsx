import { useEffect, useState } from "react";
import { getUsers, getUsersByName, getUsersByRole } from "../../services/userService";
import { getRoles } from "../../services/roleService";
import { userStatus } from "../../constants/userStatus";
import { roleDescription } from "../../constants/roleDescription";
import GridPagination from "../../components/GridPagination"
import Breadcrumb from "../../components/Breadcrumb";
import Loading from "../../components/Loading"

function GerenciarUsuariosPage() {
  const [users, setUsers] = useState([]);
  const [page, setPage] = useState(0);
  const [size, setSize] = useState(5);
  const [totalElements, setTotalElements] = useState(0);
  const [totalPages, setTotalPages] = useState(0);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");
  const [searchDraft, setSearchDraft] = useState("");
  const [searchTerm, setSearchTerm] = useState("");
  const [roles, setRoles] = useState([]);
  const [rolesLoading, setRolesLoading] = useState(true);

  useEffect(() => {
    let isCurrentRequest = true;

    getRoles()
      .then((data) => {
        if (isCurrentRequest) setRoles(data);
      })
      .catch((requestError) => {
        if (!isCurrentRequest) return;

        console.error("Erro ao carregar roles:", requestError);
      })
      .finally(() => {
        if (isCurrentRequest) setRolesLoading(false);
      });

    return () => {
      isCurrentRequest = false;
    };
  }, []);

  useEffect(() => {
    let isCurrentRequest = true;
    const normalizedSearch = searchTerm.trim();

    setLoading(true);
    setError("");

    async function loadUsers() {
      try {
        const data = normalizedSearch
          ? await getUsersByName(normalizedSearch, page, size)
          : await getUsers(page, size);

        if (!isCurrentRequest) return;

        setUsers(data.content);
        setTotalElements(data.totalElements);
        setTotalPages(data.totalPages);
      } catch (error) {
        if (!isCurrentRequest) return;

        console.error("Erro ao carregar usuários:", error);
        setError("Não foi possível carregar os usuários.");
      } finally {
        if (isCurrentRequest) setLoading(false);
      }
    }

    loadUsers();

    return () => {
      isCurrentRequest = false;
    };
  }, [page, size, searchTerm]);

  const handlePageChange = (nextPage) => {
    if (nextPage === page) return;

    setLoading(true);
    setError("");
    setPage(nextPage);
  };

  const handleSearchChange = (event) => {
    setSearchDraft(event.target.value);
  };

  const handleSearchBlur = () => {
    const normalizedSearch = searchDraft.trim();

    setSearchDraft(normalizedSearch);
    setSearchTerm(normalizedSearch);
    setPage(0);
  };

  const handleSizeChange = (nextSize) => {
    if (nextSize === size) return;

    setLoading(true);
    setError("");
    setSize(nextSize);
    setPage(0);
  };

  return (
    <div className="container-fluid">
      <Breadcrumb title="Gerenciamento de Usuários" items={[{ label: "Home", to: "/home" }]} />

      {loading ? (
        <Loading />
      ) : error ? (
        <div className="alert alert-danger" role="alert">
          {error}
        </div>
      ) : (

          <div className="">
            <div className="row">

              <div className="col-12">
                <div className="card mb-4">
                  <div className="card-header">
                    <div className="row g-2 align-items-center">
                      <div className="col-12 col-md-4">
                        <h3 className="card-title">Listagem de Usuários</h3>
                      </div>
                      <div className="col-12 col-md-8">
                        <div className="d-flex flex-wrap justify-content-md-end gap-2">
                          <div className="input-group input-group-sm w-auto">
                            <span className="input-group-text">
                              <i className="bi bi-search" aria-hidden="true"></i>
                            </span>
                            <input 
                              type="search" 
                              id="user-search" 
                              className="form-control" 
                              placeholder="Search users" 
                              aria-label="Search users" 
                              style={{ width: "180px" }}
                              value={searchDraft}
                              onChange={handleSearchChange}
                              onBlur={handleSearchBlur}
                            ></input>
                          </div>
                          <select
                            id="user-role-filter"
                            className="form-select form-select-sm w-auto"
                            aria-label="Filtrar por perfil"
                            disabled={rolesLoading}
                          >
                            <option value="all">Todos os perfis</option>
                            {!rolesLoading && roles.map((role) => {
                              const roleName = typeof role === "string" ? role : role.name;
                              const description = roleDescription(roleName);

                              return (
                                <option key={role.id ?? roleName} value={roleName}>
                                  {description.label}
                                </option>
                              );
                            })}
                          </select>
                          <button type="button" className="btn btn-sm btn-primary" data-bs-toggle="modal" data-bs-target="#modal-add-user">
                            <i className="bi bi-person-plus-fill me-1" aria-hidden="true"> </i>
                            New user
                          </button>
                        </div>
                      </div>
                    </div>
                  </div>

                  <div className="card-body p-0">
                    <div className="table-responsive">
                      
                      <table className="table table-hover align-middle m-0" role="table">

                        <thead>
                          <tr>
                            <th scope="col">User</th>
                            <th scope="col">Login</th>
                            <th scope="col">Email</th>
                            <th scope="col">Role</th>
                            <th scope="col">Status</th>
                            <th scope="col">Created</th>
                            <th className="text-end" scope="col">Actions</th>
                          </tr>
                        </thead>
                        
                        <tbody>
{/* Item linha ----------------------------------------------------------------------------------------*/}

                          {users.length === 0 ? (
                            <tr>
                              <td colSpan="2" className="text-center py-4 text-muted">
                                Nenhum usuário cadastrado.
                              </td>
                            </tr>
                          ) : (
                            users.map((user) => {
                              const status = userStatus(user.status);
                              const createDate = new Date(user.createdAt).toLocaleDateString('pt-BR');

                              return (
                            <tr key={user.id}>
                              <td>
                                <div className="d-flex align-items-center">
                                  <img src="./assets/img/user1-128x128.jpg" alt="" className="img-size-32 rounded-circle me-2"></img>
                                  <span>{user.name}</span>
                                </div>
                              </td>
                              <td>{user.username}</td>
                              <td>{user.email}</td>
                              <td>
                                {Array.isArray(user.roles) && user.roles.length > 0 ? (
                                  <div className="d-flex flex-wrap gap-1">
                                    {user.roles.map((role) => {
                                      const description = roleDescription(role);

                                      return (
                                        <span key={role} className={description.badgeClass}>
                                          {description.label}
                                        </span>
                                      );
                                    })}
                                  </div>
                                ) : (
                                  <span className="text-muted">Sem role atribuída</span>
                                )}
                              </td>
                              <td>
                                <span className={status.badgeClass}>{status.label}</span>
                              </td>
                              <td>{createDate}</td>
                              <td className="text-end">
                                <div className="btn-group btn-group-sm">
                                  <button type="button" className="btn btn-outline-secondary" aria-label="Edit Alexander Pierce">
                                    <i className="bi bi-pencil" aria-hidden="true"> </i>
                                  </button>
                                  <button type="button" className="btn btn-outline-danger" data-bs-toggle="modal" data-bs-target="#modal-delete-user" aria-label="Delete Alexander Pierce">
                                    <i className="bi bi-trash" aria-hidden="true"> </i>
                                  </button>
                                </div>
                              </td>
                            </tr>
                              );
                            })
                          )}
{/* Item linha ----------------------------------------------------------------------------------------*/}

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
                  />
                </div>
              </div>
            </div>

            <div className="modal fade" id="modal-add-user" tabindex="-1" aria-labelledby="modal-add-user-label" aria-hidden="true" style={{ display: "none" }}>
              <div className="modal-dialog">
                <div className="modal-content">
                  <form>
                    <div className="modal-header">
                      <h5 className="modal-title" id="modal-add-user-label">Add new user</h5>
                      <button type="button" className="btn-close" data-bs-dismiss="modal" aria-label="Close"></button>
                    </div>
                    <div className="modal-body">
                      <div className="mb-3">
                        <label for="new-user-name" className="form-label"> Full name <span className="required-indicator sr-only"> (required)</span></label>
                        <input type="text" className="form-control" id="new-user-name" placeholder="e.g. Jane Doe" required=""></input>
                      </div>
                      <div className="mb-3">
                        <label for="new-user-email" className="form-label"> Email address <span className="required-indicator sr-only"> (required)</span></label>
                        <input type="email" className="form-control" id="new-user-email" placeholder="name@example.com" required=""></input>
                        <div className="form-text">The invitation will be sent to this address.</div>
                      </div>
                      <div className="mb-3">
                        <label for="new-user-role" className="form-label"> Role </label>
                        <select id="new-user-role" className="form-select">
                          <option selected="">Subscriber</option>
                          <option>Author</option>
                          <option>Editor</option>
                          <option>Administrator</option>
                        </select>
                      </div>
                      <div className="form-check">
                        <input className="form-check-input" type="checkbox" id="new-user-welcome" checked=""></input>
                        <label className="form-check-label" for="new-user-welcome">
                          Send a welcome email with login details
                        </label>
                      </div>
                    </div>
                    <div className="modal-footer">
                      <button type="button" className="btn btn-secondary" data-bs-dismiss="modal">
                        Cancel
                      </button>
                      <button type="submit" className="btn btn-primary">Create user</button>
                    </div>
                  </form>
                </div>
              </div>
            </div>

            <div className="modal fade" id="modal-delete-user" tabindex="-1" aria-labelledby="modal-delete-user-label" aria-hidden="true" style={{ display: "none" }}>
              <div className="modal-dialog">
                <div className="modal-content">
                  <div className="modal-header">
                    <h5 className="modal-title" id="modal-delete-user-label">Delete user</h5>
                    <button type="button" className="btn-close" data-bs-dismiss="modal" aria-label="Close"></button>
                  </div>
                  <div className="modal-body">
                    <p className="mb-0">
                      Are you sure you want to delete this user? All content owned by the account
                      will be reassigned to the site administrator. This action cannot be undone.
                    </p>
                  </div>
                  <div className="modal-footer">
                    <button type="button" className="btn btn-secondary" data-bs-dismiss="modal">
                      Cancel
                    </button>
                    <button type="button" className="btn btn-danger" data-bs-dismiss="modal">
                      Delete user
                    </button>
                  </div>
                </div>
              </div>
            </div>            
          </div>
      )}
    </div>
  );
}

export default GerenciarUsuariosPage;