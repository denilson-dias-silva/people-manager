import { useEffect, useState } from "react";
import Breadcrumb from "../../components/Breadcrumb";
import DataGrid from "../../components/DataGrid";
import Loading from "../../components/Loading";
import { getRoles } from "../../services/roleService";

function GerenciarPerfilPage() {
  const [roles, setRoles] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");

  useEffect(() => {
    let isCurrentRequest = true;

    getRoles()
      .then((data) => {
        if (isCurrentRequest) setRoles(data);
      })
      .catch((requestError) => {
        if (!isCurrentRequest) return;

        console.error("Erro ao carregar perfis:", requestError);
        setError("Não foi possível carregar os perfis.");
      })
      .finally(() => {
        if (isCurrentRequest) setLoading(false);
      });

    return () => {
      isCurrentRequest = false;
    };
  }, []);

  return (
    <div className="container-fluid">
      <Breadcrumb
        title="Gerenciamento de Perfil"
        items={[{ label: "Home", to: "/home" }]}
      />

      {loading ? (
        <Loading />
      ) : error ? (
        <div className="alert alert-danger" role="alert">
          {error}
        </div>
      ) : (
        <DataGrid
          title="Listagem de Perfis"
          footer={
            <div className="card-footer text-body-secondary">
              {roles.length} perfil(is) encontrado(s).
            </div>
          }
        >
          <table className="table table-hover align-middle m-0">
            <thead>
              <tr>
                <th scope="col">ID</th>
                <th scope="col">Nome</th>
              </tr>
            </thead>
            <tbody>
              {roles.length === 0 ? (
                <tr>
                  <td colSpan="2" className="text-center py-4 text-muted">
                    Nenhum perfil cadastrado.
                  </td>
                </tr>
              ) : (
                roles.map((role) => (
                  <tr key={role.id}>
                    <td>{role.id}</td>
                    <td className="fw-semibold">{role.name}</td>
                  </tr>
                ))
              )}
            </tbody>
          </table>
        </DataGrid>
      )}
    </div>
  );
}

export default GerenciarPerfilPage;
