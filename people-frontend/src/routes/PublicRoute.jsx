import { Navigate } from "react-router-dom";
import { getToken } from "../services/authService";

function PublicRoute({ children }) {
  const token = getToken();

  if (token) {
    return <Navigate to="/dashboard" />;
  }

  return children;
}

export default PublicRoute;