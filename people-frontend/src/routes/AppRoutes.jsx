import { Routes, Route } from "react-router-dom";
import Layout from "../components/layouts/Layout";
import ProtectedRoute from "./ProtectedRoute";

import Login from "../pages/Login";
import Dashboard from "../pages/Dashboard";
import ContactsPage from "../pages/ContactsPage";
import UsersPage from "../pages/UsersPage";
import PageTeste from "../pages/PageTeste";
import Home from "../pages/Home";

function AppRoutes() {
  return (
    <Routes>
      {/* rota pública */}

      <Route path="/" element={
        <Layout>
          <Login />
        </Layout>
      } />

      <Route path="/login" element={
        <Layout>
          <Login />
        </Layout>
      } />

      <Route path="/home" element={
        <Layout>
          <Home />
        </Layout>
      } />      

      {/* rotas protegidas com layout */}
      <Route path="/dashboard" element={
          <ProtectedRoute>
            <Layout>
              <Dashboard />
            </Layout>
          </ProtectedRoute>
        }
      />

      <Route path="/contacts"element={
          <ProtectedRoute>
            <Layout>
              <ContactsPage />
            </Layout>
          </ProtectedRoute>
        }
      />

      <Route path="/users" element={
          <ProtectedRoute>
            <Layout>
              <UsersPage />
            </Layout>
          </ProtectedRoute>
        }
      />

      <Route path="/pageTeste" element={
          <ProtectedRoute>
            <Layout>
              <PageTeste />
            </Layout>
          </ProtectedRoute>
        }
      />

    </Routes>
  );
}

export default AppRoutes;