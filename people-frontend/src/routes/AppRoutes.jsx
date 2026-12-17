import { Routes, Route } from "react-router-dom";
import Layout from "../components/layouts/Layout";
import ProtectedRoute from "./ProtectedRoute";
import PublicRoute from "./PublicRoute";

import Login from "../pages/home/LoginPage";
import RecoverPasswordPage from "../pages/home/RecoverPasswordPage";
import UpdatePasswordPage from "../pages/home/UpdatePasswordPage";
import Home from "../pages/home/HomePage";
import PageTeste from "../pages/PageTeste";

import ContactsPage from "../pages/consultas/ContactsPage";
import UsersPage from    "../pages/consultas/UsersPage";

import GerenciarContatosPage from       "../pages/backoffice/GerenciarContatosPage";
import GerenciarMensagensPage from      "../pages/backoffice/GerenciarMensagensPage";
import GerenciarNotifificacoesPage from "../pages/backoffice/GerenciarNotifificacoesPage";
import GerenciarPerfilPage from         "../pages/backoffice/GerenciarPerfilPage";
import GerenciarPermissoesPage from     "../pages/backoffice/GerenciarPermissoesPage";
import GerenciarUsuariosPage from       "../pages/backoffice/GerenciarUsuariosPage";

import Dashboard from "../pages/dashboard/DashboardPage";

function AppRoutes() {
  return (
    <Routes>
{/* Rotas públicas sem o layout autenticado =====================================*/}
      <Route
        path="/"
        element={
          <PublicRoute>
            <Login />
          </PublicRoute>
        }
      />
      <Route
        path="/login"
        element={
          <PublicRoute>
            <Login />
          </PublicRoute>
        }
      />
      <Route
        path="/recuperar-senha"
        element={
          <PublicRoute>
            <RecoverPasswordPage />
          </PublicRoute>
        }
      />
      <Route
        path="/update-password"
        element={
          <PublicRoute>
            <UpdatePasswordPage />
          </PublicRoute>
        }
      />



{/* rotas protegidas com layout =================================================*/}
      {/*HOME--------------------------------------------------------------------*/}
      <Route
        path="/home"
        element={
          <ProtectedRoute>
            <Layout>
              <Home />
            </Layout>
          </ProtectedRoute>
        }
      />

      {/*DASH--------------------------------------------------------------------*/}
      <Route
        path="/dashboard/dashboard"
        element={
          <ProtectedRoute>
            <Layout>
              <Dashboard />
            </Layout>
          </ProtectedRoute>
        }
      />

      <Route
        path="/dashboard/pageTeste"
        element={
          <ProtectedRoute>
            <Layout>
              <PageTeste />
            </Layout>
          </ProtectedRoute>
        }
      />

      {/*CONSULTAS---------------------------------------------------------------*/}
      <Route
        path="/consultas/contacts"
        element={
          <ProtectedRoute>
            <Layout>
              <ContactsPage />
            </Layout>
          </ProtectedRoute>
        }
      />

      <Route
        path="/consultas/user"
        element={
          <ProtectedRoute>
            <Layout>
              <UsersPage />
            </Layout>
          </ProtectedRoute>
        }
      />

      {/*BACKOFFICE--------------------------------------------------------------*/}

      <Route
        path="/backoffice/contacts"
        element={
          <ProtectedRoute>
            <Layout>
              <GerenciarContatosPage />
            </Layout>
          </ProtectedRoute>
        }
      />

      <Route
        path="/backoffice/messages"
        element={
          <ProtectedRoute>
            <Layout>
              <GerenciarMensagensPage />
            </Layout>
          </ProtectedRoute>
        }
      />

      <Route
        path="/backoffice/notifications"
        element={
          <ProtectedRoute>
            <Layout>
              <GerenciarNotifificacoesPage />
            </Layout>
          </ProtectedRoute>
        }
      />

      <Route
        path="/backoffice/profile"
        element={
          <ProtectedRoute>
            <Layout>
              <GerenciarPerfilPage />
            </Layout>
          </ProtectedRoute>
        }
      />

      <Route
        path="/backoffice/permissions"
        element={
          <ProtectedRoute>
            <Layout>
              <GerenciarPermissoesPage />
            </Layout>
          </ProtectedRoute>
        }
      />

      <Route
        path="/backoffice/users"
        element={
          <ProtectedRoute>
            <Layout>
              <GerenciarUsuariosPage />
            </Layout>
          </ProtectedRoute>
        }
      />

    </Routes>
  );
}

export default AppRoutes;