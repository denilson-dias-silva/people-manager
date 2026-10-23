import { Link } from "react-router-dom";
import { logout } from "../../services/authService";

function Navbar() {
  return (
    <nav className="navbar navbar-expand-lg navbar-dark bg-dark shadow-sm">
      <div className="container-fluid">
{/*Home*/}        
        <Link className="navbar-brand fw-bold" to="/home">Home</Link>
        
        <button className="navbar-toggler" type="button" data-bs-toggle="collapse" data-bs-target="#navbarSupportedContent" aria-controls="navbarSupportedContent" aria-expanded="false" aria-label="Toggle navigation">
          <span className="navbar-toggler-icon"></span>
        </button>

        <div className="collapse navbar-collapse" id="navbarSupportedContent">
          <ul className="navbar-nav me-auto mb-2 mb-lg-0">

{/*Consultas */}
            <li className="nav-item dropdown">
              <a className="nav-link dropdown-toggle" href="#" id="navbarDropdownConsultas" role="button" data-bs-toggle="dropdown" aria-expanded="false">Consultas</a>
              <ul className="dropdown-menu" aria-labelledby="navbarDropdownConsultas">
                
                <li>
                  <Link className="dropdown-item" to="/users">Usuários</Link>
                </li>
                
                <li>
                  <Link className="dropdown-item" to="/contacts">Contatos</Link>
                </li>

                <li>
                  <Link className="dropdown-item" to="/pageTeste">Page Teste</Link>
                </li>
                                              
              </ul>
            </li>
{/*Usuarios*/}
            <li className="nav-item dropdown">
              <a className="nav-link dropdown-toggle" href="#" id="navbarDropdownUser" role="button" data-bs-toggle="dropdown" aria-expanded="false">Usuário</a>
              <ul className="dropdown-menu" aria-labelledby="navbarDropdownUser">
                <li>
                  <Link className="dropdown-item" to="/profile">Perfil</Link>
                </li>
                <li><hr className="dropdown-divider" /></li>
                <li>
                  <button className="dropdown-item text-danger" onClick={logout}>Sair</button>
                </li>
              </ul>
            </li>
{/*Dashboard*/}
            <li className="nav-item">
              <Link className="nav-link" to="/dashboard">Dashboard</Link>
            </li>
{/*Permições*/}
            <li className="nav-item">
              <span className="nav-link disabled" tabIndex="-1" aria-disabled="true">Permissões</span>
            </li>
            
          </ul>
        </div>
      </div>
    </nav>
  );
}

export default Navbar;