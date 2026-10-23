import { useEffect, useState } from "react";
import { getUsers } from "../services/userService";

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
    <div className="container mt-5">
      <h1 className="mb-4">Dashboard</h1>

      <div className="card">
        <div className="card-header">
          <h5 className="mb-0">Usuários</h5>
        </div>
        <div className="card-body">
          {users.length > 0 ? (
            <ul className="list-group">
              {users.map((user, index) => (
                <li key={index} className="list-group-item">
                  {user.username}
                </li>
              ))}
            </ul>
          ) : (
            <p className="text-muted">Nenhum usuário encontrado.</p>
          )}
        </div>
      </div>
    </div>
  );
}

export default Dashboard;