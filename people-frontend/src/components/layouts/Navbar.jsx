import { useState } from "react";
import { NavLink, useLocation } from "react-router-dom";
import { logout } from "../../services/authService";

const menuGroups = {
  consultas: ["/user", "/users", "/contacts"],
  dashboard: ["/dashboard", "/pageTeste"],
  backoffice: [
    "/backoffice/contacts",
    "/backoffice/users",
    "/backoffice/profile",
    "/backoffice/permissions",
    "/backoffice/messages",
    "/backoffice/notifications",
  ],
};

function MenuGroup({ id, label, icon, defaultExpanded, children }) {
  const [expanded, setExpanded] = useState(defaultExpanded);

  return (
    <li className={`nav-item${expanded ? " menu-open" : ""}`}>
      <button
        className={`nav-link w-100 border-0 text-start${expanded ? " active" : ""}`}
        type="button"
        aria-expanded={expanded}
        aria-controls={`${id}-submenu`}
        onClick={() => setExpanded((isExpanded) => !isExpanded)}
      >
        <i className={`nav-icon bi ${icon}`} aria-hidden="true" />
        <p>{label}</p>
        <i className="nav-arrow bi bi-chevron-right" aria-hidden="true" />
      </button>
      <ul
        id={`${id}-submenu`}
        className="nav nav-treeview"
        style={{ display: expanded ? "block" : "none" }}
      >
        {children}
      </ul>
    </li>
  );
}

function SubmenuLink({ to, children }) {
  return (
    <li className="nav-item">
      <NavLink to={to} end className="nav-link">
        <p>{children}</p>
      </NavLink>
    </li>
  );
}

function Navbar() {
  const { pathname } = useLocation();
  const activeGroup = Object.entries(menuGroups).find(([, paths]) =>
    paths.includes(pathname),
  )?.[0];

  return (
    <aside id="app-sidebar" className="app-sidebar bg-body-secondary shadow" data-bs-theme="dark">
      <div className="sidebar-brand">
        <NavLink className="brand-link" to="/home">
          <span className="brand-text fw-light">People Manager</span>
        </NavLink>
      </div>

      <div className="sidebar-wrapper">
        <nav id="navigation" className="mt-2" aria-label="Menu principal">
          <ul className="nav sidebar-menu flex-column" role="menu">
            <li className="nav-item">
              <NavLink to="/home" end className="nav-link">
                <i className="nav-icon bi bi-house-door" aria-hidden="true" />
                <p>Home</p>
              </NavLink>
            </li>

            <MenuGroup key={`consultas-${pathname}`} id="consultas" label="Consultas" icon="bi-search" defaultExpanded={activeGroup === "consultas"}>
              <SubmenuLink to="/consultas/user">Usuários</SubmenuLink>
              <SubmenuLink to="/consultas/contacts">Contatos</SubmenuLink>
            </MenuGroup>

            <MenuGroup key={`dashboard-${pathname}`} id="dashboard" label="Dashboard" icon="bi-pie-chart-fill" defaultExpanded={activeGroup === "dashboard"}>
              <SubmenuLink to="/dashboard/dashboard">Utilização</SubmenuLink>
              <SubmenuLink to="/dashboard/pageTeste">Page Teste</SubmenuLink>
            </MenuGroup>

            <MenuGroup key={`backoffice-${pathname}`} id="backoffice" label="Backoffice" icon="bi-person-fill-gear" defaultExpanded={activeGroup === "backoffice"}>
              <SubmenuLink to="/backoffice/contacts">Contatos</SubmenuLink>
              <SubmenuLink to="/backoffice/users">Usuários</SubmenuLink>
              <SubmenuLink to="/backoffice/profile">Perfil</SubmenuLink>
              <SubmenuLink to="/backoffice/permissions">Permissões</SubmenuLink>
              <SubmenuLink to="/backoffice/messages">Mensagens</SubmenuLink>
              <SubmenuLink to="/backoffice/notifications">Notificações</SubmenuLink>
            </MenuGroup>

            <li className="nav-item">
              <button className="nav-link w-100 border-0 bg-transparent text-start" type="button" onClick={logout}>
                <i className="nav-icon bi bi-box-arrow-right" aria-hidden="true" />
                <p>Sair</p>
              </button>
            </li>
            
          </ul>
        </nav>
      </div>
    </aside>
  );
}

export default Navbar;
