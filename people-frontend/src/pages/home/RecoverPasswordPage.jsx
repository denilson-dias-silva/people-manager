import { useState } from "react";
import { Link } from "react-router-dom";
import { resetPassword } from "../../services/resetPasswordService";

function RecoverPasswordPage() {
  const [username, setUsername] = useState("");
  const [error, setError] = useState("");
  const [message, setMessage] = useState("");
  const [isLoading, setIsLoading] = useState(false);


  const handleRecoverPassword = async (e) => {
    e.preventDefault();

    setError("");
    setMessage("");
    setIsLoading(true);

    try {
      await resetPassword(username);
      setMessage("Solicitação de recuperação processada.");

    } catch {
      setError("Não foi possível solicitar a recuperação da senha.");
    } finally {
      setIsLoading(false);
    }
  };



  return (
    <div className="d-flex justify-content-center align-items-center bg-light margin-top-5" style={{ minHeight: "50vh" }}>
      <div className="card shadow-sm p-4" style={{ width: "400px" }}>
        <h2 className="text-center mb-4">Recuperar Senha</h2>

        <p className="login-box-msg">
          Aqui você pode facilmente cadastrar uma nova senha.
        </p>

        {error && <div className="alert alert-danger" role="alert">{error}</div>}
        {message && <div className="alert alert-success" role="status">{message}</div>}

        <form method="get" onSubmit={handleRecoverPassword}>
          <label className="visually-hidden" for="forgotPassord">Username</label>
          <div className="input-group mb-3">

            <input 
              id="forgotPassord" 
              type="text" 
              className="form-control" 
              placeholder="Username"
              onChange={(e) => setUsername(e.target.value)}
            ></input>
            
            <div className="input-group-text">
              <span className="bi bi-person-vcard"></span>
            </div>

          </div>
          <div className="row">
            <div className="col-12">
              <div className="d-grid gap-2">

                <button 
                  type="submit" 
                  className="btn btn-primary"
                  disabled={isLoading}
                >{isLoading ? "Processando..." : "Criar Nova Senha"}</button>
                  
              </div>
            </div>
          </div>
        </form>

        <p className="mt-3 mb-1">
          <Link to="/login">Login</Link>
        </p>
      </div>
    </div>
  );

}

export default RecoverPasswordPage;