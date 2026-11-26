import { useEffect, useState } from "react";
import Breadcrumb from "../../components/Breadcrumb";
import Loading from "../../components/Loading";

function BackofficeResourcePage({ title, loadData }) {
  const [data, setData] = useState(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");

  useEffect(() => {
    let isCurrentRequest = true;

    loadData()
      .then((result) => {
        if (isCurrentRequest) setData(result);
      })
      .catch((requestError) => {
        if (!isCurrentRequest) return;

        console.error(`Erro ao carregar ${title.toLowerCase()}:`, requestError);
        setError(`Não foi possível carregar ${title.toLowerCase()}.`);
      })
      .finally(() => {
        if (isCurrentRequest) setLoading(false);
      });

    return () => {
      isCurrentRequest = false;
    };
  }, [loadData, title]);

  const total = Array.isArray(data)
    ? data.length
    : data?.totalElements;

  return (
    <div className="container-fluid">
      <Breadcrumb title={title} items={[{ label: "Home", to: "/home" }]} />

      {loading ? (
        <Loading />
      ) : error ? (
        <div className="alert alert-danger" role="alert">
          {error}
        </div>
      ) : (
        <div className="card">
          <div className="card-body">
            {typeof total === "number"
              ? `${total} registro(s) encontrado(s).`
              : "Dados carregados com sucesso."}
          </div>
        </div>
      )}
    </div>
  );
}

export default BackofficeResourcePage;
