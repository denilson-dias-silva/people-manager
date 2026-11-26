import { getUsers } from "../../services/userService";
import BackofficeResourcePage from "./BackofficeResourcePage";

function GerenciarMensagensPage() {
  return <BackofficeResourcePage title="Mensagens" loadData={getUsers} />;
}

export default GerenciarMensagensPage;