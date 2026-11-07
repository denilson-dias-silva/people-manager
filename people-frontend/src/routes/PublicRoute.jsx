import { Navigate } from "react-router-dom";
import { getToken } from "../services/authService";
import { useAuth } from "../context/AuthContext";

function PublicRoute({ children }) {
  const { ready } = useAuth();
  const token = getToken();

  if (!ready) {
    return null;
  }

  if (token) {
    return <Navigate to="/home" />;
  }

  return children;
}

export default PublicRoute;