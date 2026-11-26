import { getUsers } from "../../services/userService";
import BackofficeResourcePage from "./BackofficeResourcePage";

function GerenciarNotifificacoesPage() {
  return <BackofficeResourcePage title="Notificações" loadData={getUsers} />;
}

export default GerenciarNotifificacoesPage;