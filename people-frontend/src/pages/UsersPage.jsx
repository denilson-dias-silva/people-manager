import { useEffect, useState } from "react";
import { getUsers } from "../services/userService";
import Breadcrumb from "../components/Breadcrumb";
import GridPagination from "../components/GridPagination"

function UsersPage() {
  const [users, setUsers] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");

  useEffect(() => {
    getUsers()
      .then(setUsers)
      .catch((error) => {
        console.error("Erro ao carregar usuários:", error);
        setError("Não foi possível carregar os usuários.");
      })
      .finally(() => setLoading(false));
  }, []);

  return (
    <div className="container-fluid">
      <Breadcrumb title="Users" items={[{ label: "Home", to: "/home" }]} />

      {loading ? (
        <div className="text-center my-5">
          <div className="spinner-border text-primary" role="status">
            <span className="visually-hidden">Carregando usuarios...</span>
          </div>
        </div>
      ) : error ? (
        <div className="alert alert-danger" role="alert">
          {error}
        </div>
      ) : (

          <div className="container-fluid">
            <div className="row">

              <div className="col-12">
                <div className="card mb-4">
                  <div className="card-header">
                    <div className="row g-2 align-items-center">
                      <div className="col-12 col-md-4">
                        <h3 className="card-title">User Directory</h3>
                      </div>
                      <div className="col-12 col-md-8">
                        <div className="d-flex flex-wrap justify-content-md-end gap-2">
                          <div className="input-group input-group-sm w-auto">
                            <span className="input-group-text">
                              <i className="bi bi-search" aria-hidden="true"></i>
                            </span>
                            <input type="search" id="user-search" className="form-control" placeholder="Search users" aria-label="Search users" style={{ width: "180px" }}></input>
                          </div>
                          <select id="user-role-filter" className="form-select form-select-sm w-auto" aria-label="Filter by role">
                            <option value="all" selected="">All roles</option>
                            <option value="administrator">Administrator</option>
                            <option value="editor">Editor</option>
                            <option value="author">Author</option>
                            <option value="subscriber">Subscriber</option>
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
                            <th scope="col">Email</th>
                            <th scope="col">Role</th>
                            <th scope="col">Status</th>
                            <th scope="col">Created</th>
                            <th className="text-end" scope="col">Actions</th>
                          </tr>
                        </thead>
                        
                        <tbody>
{/* Item linha ----------------------------------------------------------------------------------------*/}                          
                          <tr>                            
                            <td>
                              <div className="d-flex align-items-center">
                                <img src="./assets/img/user1-128x128.jpg" alt="" className="img-size-32 rounded-circle me-2"></img>
                                <span>Alexander Pierce</span>
                              </div>
                            </td>
                            <td>alexander.pierce@example.com</td>
                            <td>
                              <span className="badge text-bg-danger"> Administrator </span>
                            </td>
                            <td>
                              <span className="badge text-bg-success">Active</span>
                            </td>
                            <td>Mar 12, 2025</td>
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
{/* Item linha ----------------------------------------------------------------------------------------*/}
                          <tr>
                            <td>
                              <div className="d-flex align-items-center">
                                <img src="./assets/img/user3-128x128.jpg" alt="" className="img-size-32 rounded-circle me-2"></img>
                                <span>Sarah Bullock</span>
                              </div>
                            </td>
                            <td>sarah.bullock@example.com</td>
                            <td>
                              <span className="badge text-bg-primary">Editor</span>
                            </td>
                            <td>
                              <span className="badge text-bg-success">Active</span>
                            </td>
                            <td>Apr 3, 2025</td>
                            <td className="text-end">
                              <div className="btn-group btn-group-sm">
                                <button type="button" className="btn btn-outline-secondary" aria-label="Edit Sarah Bullock">
                                  <i className="bi bi-pencil" aria-hidden="true"> </i>
                                </button>
                                <button type="button" className="btn btn-outline-danger" data-bs-toggle="modal" data-bs-target="#modal-delete-user" aria-label="Delete Sarah Bullock">
                                  <i className="bi bi-trash" aria-hidden="true"> </i>
                                </button>
                              </div>
                            </td>
                          </tr>
{/* Item linha ----------------------------------------------------------------------------------------*/}
                          <tr>
                            <td>
                              <div className="d-flex align-items-center">
                                <img src="./assets/img/user6-128x128.jpg" alt="" className="img-size-32 rounded-circle me-2"></img>
                                <span>Daniel Cooper</span>
                              </div>
                            </td>
                            <td>daniel.cooper@example.com</td>
                            <td>
                              <span className="badge text-bg-info">Author</span>
                            </td>
                            <td>
                              <span className="badge text-bg-warning">Pending</span>
                            </td>
                            <td>Apr 28, 2025</td>
                            <td className="text-end">
                              <div className="btn-group btn-group-sm">
                                <button type="button" className="btn btn-outline-secondary" aria-label="Edit Daniel Cooper">
                                  <i className="bi bi-pencil" aria-hidden="true"> </i>
                                </button>
                                <button type="button" className="btn btn-outline-danger" data-bs-toggle="modal" data-bs-target="#modal-delete-user" aria-label="Delete Daniel Cooper">
                                  <i className="bi bi-trash" aria-hidden="true"> </i>
                                </button>
                              </div>
                            </td>
                          </tr>
{/* Item linha ----------------------------------------------------------------------------------------*/}
                          <tr>
                            <td>
                              <div className="d-flex align-items-center">
                                <img src="./assets/img/user4-128x128.jpg" alt="" className="img-size-32 rounded-circle me-2"></img>
                                <span>Nora Vans</span>
                              </div>
                            </td>
                            <td>nora.vans@example.com</td>
                            <td>
                              <span className="badge text-bg-primary">Editor</span>
                            </td>
                            <td>
                              <span className="badge text-bg-success">Active</span>
                            </td>
                            <td>May 9, 2025</td>
                            <td className="text-end">
                              <div className="btn-group btn-group-sm">
                                <button type="button" className="btn btn-outline-secondary" aria-label="Edit Nora Vans">
                                  <i className="bi bi-pencil" aria-hidden="true"> </i>
                                </button>
                                <button type="button" className="btn btn-outline-danger" data-bs-toggle="modal" data-bs-target="#modal-delete-user" aria-label="Delete Nora Vans">
                                  <i className="bi bi-trash" aria-hidden="true"> </i>
                                </button>
                              </div>
                            </td>
                          </tr>
{/* Item linha ----------------------------------------------------------------------------------------*/}
                          <tr>
                            <td>
                              <div className="d-flex align-items-center">
                                <img src="./assets/img/user7-128x128.jpg" alt="" className="img-size-32 rounded-circle me-2"></img>
                                <span>Jane Holland</span>
                              </div>
                            </td>
                            <td>jane.holland@example.com</td>
                            <td>
                              <span className="badge text-bg-secondary"> Subscriber </span>
                            </td>
                            <td>
                              <span className="badge text-bg-success">Active</span>
                            </td>
                            <td>May 21, 2025</td>
                            <td className="text-end">
                              <div className="btn-group btn-group-sm">
                                <button type="button" className="btn btn-outline-secondary" aria-label="Edit Jane Holland">
                                  <i className="bi bi-pencil" aria-hidden="true"> </i>
                                </button>
                                <button type="button" className="btn btn-outline-danger" data-bs-toggle="modal" data-bs-target="#modal-delete-user" aria-label="Delete Jane Holland">
                                  <i className="bi bi-trash" aria-hidden="true"> </i>
                                </button>
                              </div>
                            </td>
                          </tr>
{/* Item linha ----------------------------------------------------------------------------------------*/}
                          <tr>
                            <td>
                              <div className="d-flex align-items-center">
                                <img src="./assets/img/user8-128x128.jpg" alt="" className="img-size-32 rounded-circle me-2"></img>
                                <span>Kenneth Miles</span>
                              </div>
                            </td>
                            <td>kenneth.miles@example.com</td>
                            <td>
                              <span className="badge text-bg-info">Author</span>
                            </td>
                            <td>
                              <span className="badge text-bg-danger"> Suspended </span>
                            </td>
                            <td>Jun 2, 2025</td>
                            <td className="text-end">
                              <div className="btn-group btn-group-sm">
                                <button type="button" className="btn btn-outline-secondary" aria-label="Edit Kenneth Miles">
                                  <i className="bi bi-pencil" aria-hidden="true"> </i>
                                </button>
                                <button type="button" className="btn btn-outline-danger" data-bs-toggle="modal" data-bs-target="#modal-delete-user" aria-label="Delete Kenneth Miles">
                                  <i className="bi bi-trash" aria-hidden="true"> </i>
                                </button>
                              </div>
                            </td>
                          </tr>
{/* Item linha ----------------------------------------------------------------------------------------*/}
                          <tr>
                            <td>
                              <div className="d-flex align-items-center">
                                <img src="./assets/img/user2-160x160.jpg" alt="" className="img-size-32 rounded-circle me-2"></img>
                                <span> Nadia Carmichael </span>
                              </div>
                            </td>
                            <td>nadia.carmichael@example.com</td>
                            <td>
                              <span className="badge text-bg-secondary"> Subscriber </span>
                            </td>
                            <td>
                              <span className="badge text-bg-success">Active</span>
                            </td>
                            <td>Jun 15, 2025</td>
                            <td className="text-end">
                              <div className="btn-group btn-group-sm">
                                <button type="button" className="btn btn-outline-secondary" aria-label="Edit Nadia Carmichael">
                                  <i className="bi bi-pencil" aria-hidden="true"> </i>
                                </button>
                                <button type="button" className="btn btn-outline-danger" data-bs-toggle="modal" data-bs-target="#modal-delete-user" aria-label="Delete Nadia Carmichael">
                                  <i className="bi bi-trash" aria-hidden="true"> </i>
                                </button>
                              </div>
                            </td>
                          </tr>
{/* Item linha ----------------------------------------------------------------------------------------*/}
                          <tr>
                            <td>
                              <div className="d-flex align-items-center">
                                <img src="./assets/img/user5-128x128.jpg" alt="" className="img-size-32 rounded-circle me-2"></img>
                                <span>Marcus Reed</span>
                              </div>
                            </td>
                            <td>marcus.reed@example.com</td>
                            <td>
                              <span className="badge text-bg-primary">Editor</span>
                            </td>
                            <td>
                              <span className="badge text-bg-warning">Pending</span>
                            </td>
                            <td>Jun 24, 2025</td>
                            <td className="text-end">
                              <div className="btn-group btn-group-sm">
                                <button type="button" className="btn btn-outline-secondary" aria-label="Edit Marcus Reed">
                                  <i className="bi bi-pencil" aria-hidden="true"> </i>
                                </button>
                                <button type="button" className="btn btn-outline-danger" data-bs-toggle="modal" data-bs-target="#modal-delete-user" aria-label="Delete Marcus Reed">
                                  <i className="bi bi-trash" aria-hidden="true"> </i>
                                </button>
                              </div>
                            </td>
                          </tr>
{/* Item linha ----------------------------------------------------------------------------------------*/}
                          <tr>
                            <td>
                              <div className="d-flex align-items-center">
                                <img src="./assets/img/avatar5.png" alt="" className="img-size-32 rounded-circle me-2"></img>
                                <span>Elena Weber</span>
                              </div>
                            </td>
                            <td>elena.weber@example.com</td>
                            <td>
                              <span className="badge text-bg-secondary"> Subscriber </span>
                            </td>
                            <td>
                              <span className="badge text-bg-success">Active</span>
                            </td>
                            <td>Jul 1, 2025</td>
                            <td className="text-end">
                              <div className="btn-group btn-group-sm">
                                <button type="button" className="btn btn-outline-secondary" aria-label="Edit Elena Weber">
                                  <i className="bi bi-pencil" aria-hidden="true"> </i>
                                </button>
                                <button type="button" className="btn btn-outline-danger" data-bs-toggle="modal" data-bs-target="#modal-delete-user" aria-label="Delete Elena Weber">
                                  <i className="bi bi-trash" aria-hidden="true"> </i>
                                </button>
                              </div>
                            </td>
                          </tr>
{/* ---------------------------------------------------------------------------------------------------*/}                          
                        </tbody>
                      </table>
                    </div>
                  </div>
                  <GridPagination/>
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

export default UsersPage;