import { useEffect, useState } from "react";
import { getUsers } from "../../services/userService";

function Dashboard() {
  const [users, setUsers] = useState([]);

  useEffect(() => {
    loadUsers();
  }, []);

  const loadUsers = async () => {
    try {
      const data = await getUsers();
      setUsers(data);
    } catch (err) {
      console.error("Erro ao buscar usuários", err);
    }
  };

  return (
    <div className="container-fluid">
      {/* Cabeçalho da página com título e botão de ação */}
      <div className="d-flex justify-content-between align-items-center mb-4">
        <h1 className="mb-0 fs-3">Dashboard</h1>
      </div>
    </div>
  );
}

export default Dashboard;