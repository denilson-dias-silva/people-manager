import { useState } from "react";
import { Link, useSearchParams } from "react-router-dom";
import { updatePassword } from "../../services/resetPasswordService";

function UpdatePasswordPage() {
  const [searchParams] = useSearchParams();
  const token = searchParams.get("token");
  const [password, setPassword] = useState("");
  const [confirmPassword, setConfirmPassword] = useState("");
  const [error, setError] = useState("");
  const [message, setMessage] = useState("");
  const [isLoading, setIsLoading] = useState(false);

  const handleUpdatePassword = async (e) => {
    e.preventDefault();

    setError("");
    setMessage("");

    if (!token) {
      setError("O link de recuperação é inválido ou está incompleto.");
      return;
    }

    if (password !== confirmPassword) {
      setError("As senhas não conferem.");
      return;
    }

    setIsLoading(true);

    try {
      await updatePassword(token, { password });
      setMessage("Senha atualizada com sucesso.");
    } catch {
      setError("Não foi possível atualizar a senha. Verifique se o link ainda é válido.");
    } finally {
      setIsLoading(false);
    }
  };

  return (
    <div className="d-flex justify-content-center align-items-center bg-light" style={{ minHeight: "50vh" }}>
      <div className="card shadow-sm p-4" style={{ width: "400px" }}>
        <h2 className="text-center mb-4">Atualizar senha</h2>

        {error && <div className="alert alert-danger" role="alert">{error}</div>}
        {message && <div className="alert alert-success" role="status">{message}</div>}

        <form onSubmit={handleUpdatePassword}>
          <div className="mb-3">
            <label htmlFor="password" className="form-label">Nova senha</label>
            <input
              type="password"
              className="form-control"
              id="password"
              autoComplete="new-password"
              value={password}
              onChange={(e) => setPassword(e.target.value)}
              required
            />
          </div>

          <div className="mb-3">
            <label htmlFor="confirmPassword" className="form-label">Confirme a nova senha</label>
            <input
              type="password"
              className="form-control"
              id="confirmPassword"
              autoComplete="new-password"
              value={confirmPassword}
              onChange={(e) => setConfirmPassword(e.target.value)}
              required
            />
            </div>

          <div className="d-grid">
            <button
              type="submit"
              className="btn btn-primary"
              disabled={isLoading || !token}
            >{isLoading ? "Atualizando..." : "Atualizar senha"}</button>
          </div>
        </form>

        <p className="mt-3 mb-0">
          <Link to="/login">Voltar ao login</Link>
        </p>
      </div>
    </div>
  );
}

export default UpdatePasswordPage;