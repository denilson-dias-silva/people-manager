import { useState } from "react";
import { useAuth } from "../../context/AuthContext";
import { useMessaging } from "../../context/MessagingContext";
import { logout } from "../../services/authService";
import { severityStatus } from "../../constants/messagingSeverityStatus";
import { notificationsType } from "../../constants/messagingNotificationType";
import { formatRelativeTime } from "../../utils/formatRelativeTime";
import { formatRelativeTimeShort } from "../../utils/formatRelativeTime";
import "./Header.css";

function Header() {
  const { user } = useAuth();
  const { summary, loading, error } = useMessaging();
  
  /*Dados de mensagens e notificação*/
  const messages = summary?.messages?.items ?? [];
  const notifications = summary?.notifications?.items ?? [];

  /*Totalizadores de messages e notifications*/
  const messageCount = summary?.messages?.unreadCount ?? 0;
  const notificationCount = summary?.notifications?.unreadCount ?? 0;
  const hasReadMessages = (summary?.messages?.totalCount ?? 0) > messageCount;
  const hasReadnotifications = (summary?.notifications?.totalCount ?? 0) > notificationCount;

  return (
    <nav className="app-header navbar navbar-expand bg-body">
      <div className="container-fluid">
        
        <ul className="navbar-nav">
{/* Mostrar/Ocultar  menu ------------------------------------------------------------*/}
          <li className="nav-item">
            <button
              className="nav-link"
              type="button"
              data-lte-toggle="sidebar"
              aria-controls="app-sidebar"
              aria-label="Abrir ou fechar o menu lateral"
            >
              <i className="bi bi-list" aria-hidden="true" />
            </button>
          </li>
        </ul>

        <ul className="navbar-nav ms-auto align-items-center">          
{/* Mensagens ------------------------------------------------------------------------*/}
          <li className="nav-item dropdown">
            <button
              className="nav-link"
              type="button"
              data-bs-toggle="dropdown"
              aria-label={`Mensagens: ${messageCount} não lidas`}
              aria-expanded="false"
            >

              <i className="bi bi-chat-text" aria-hidden="true" />
                {messageCount > 0 && (
                  <span className="badge rounded-pill bg-danger header-badge-msg">
                    {messageCount}
                  </span>
                )}
            </button>

            <div className="dropdown-menu dropdown-menu-lg dropdown-menu-end">
              {loading ? (
                <span className="dropdown-item">Carregando mensagens...</span>
              ) : error ? (
                <span className="dropdown-item text-danger" role="alert">
                  {error}
                </span>
              ) : messages.length === 0 ? (
                <span className="dropdown-item">Nenhuma mensagem.</span>
              ) : (
                messages.map((message, index) => {
                  const severityConfig = severityStatus(message.severity);

                  return (
                  <div key={`${message.sender?.username}-${message.dateTimeMessage}-${index}`}>
                    <a href="#" className="dropdown-item">      
                      <div className="d-flex">
                        <div className="flex-shrink-0">
                          <img src="./assets/img/user1-128x128.jpg" alt="" className="img-size-50 rounded-circle me-3"></img>
                        </div>
                        <div className="flex-grow-1">
                          <p className="dropdown-item-title">{message.sender?.name}
                            <span className={`float-end fs-7 ${severityConfig.badgeClass}`}>
                              <i className={severityConfig.icon} aria-hidden="true"></i>
                            </span>
                          </p>
                          <p className="fs-7">{message.title}</p>
                          <p className="fs-7 text-secondary">
                            <i className="bi bi-clock-fill me-1"></i>
                            {formatRelativeTime(message.dateTimeMessage)}
                          </p>
                        </div>
                      </div>
                    </a>
                    {index < messages.length - 1 && (
                      <div className="dropdown-divider" />
                    )}
                  </div>
                  );
                })
              )}

              {hasReadMessages && (
                <>
                  <div className="dropdown-divider"></div>
                  <a href="#" className="dropdown-item dropdown-footer">
                    See All Messages
                  </a>
                </>
              )}

            </div>
          </li>
{/* Notifacações ---------------------------------------------------------------------*/}
          <li className="nav-item dropdown">
            <button
              className="nav-link"
              type="button"
              data-bs-toggle="dropdown"
              aria-label={`Notificações: ${notificationCount} não lidas`}
              aria-expanded="false"
            >

              <i className="bi bi-bell" aria-hidden="true" />
                {notificationCount > 0 && (
                  <span className="badge rounded-pill bg-warning header-badge-alert">
                    {notificationCount}
                  </span>
                )}
            </button>

            <div className="dropdown-menu dropdown-menu-lg dropdown-menu-end">
              <span className="dropdown-item dropdown-header">15 Notifications</span>
              <div className="dropdown-divider" />
              {loading ? (
                <span className="dropdown-item">Carregando notificações...</span>
              ) : error ? (
                <span className="dropdown-item text-danger" role="alert">
                  {error}
                </span>
              ) : notifications.length === 0 ? (
                <span className="dropdown-item">Nenhuma notificação.</span>
              ) : (
                notifications.map((notification, index) => {
                  return (
                  <div>
                    <a href="#" className="dropdown-item">
                      <i className="bi bi-envelope me-2"></i>{notification.title}
                      <span className="float-end text-secondary fs-7">{formatRelativeTimeShort(notification.dateTimeNotification)}</span>
                    </a>

                    {index < notifications.length - 1 && (
                      <div className="dropdown-divider" />
                    )}
                  </div>
                  );
                })
              )}

              {hasReadnotifications && (
                <>
                  <div className="dropdown-divider"></div>
                  <a href="#" className="dropdown-item dropdown-footer">
                    See All Messages
                  </a>
                </>
              )}

            </div>

          </li>
{/* Traduzir -------------------------------------------------------------------------*/}
          <li className="nav-item dropdown">
            <button
              className="nav-link"
              type="button"
              data-bs-toggle="dropdown"
              aria-label="Translate"
              aria-expanded="false"
            >
              <i className="bi bi-translate" aria-hidden="true" />
            </button>

            <ul className="dropdown-menu dropdown-menu-end" aria-labelledby="language-menu">
              <li><a className="dropdown-item active" href="#" hreflang="pt-br" aria-current="true">Português
                <i className="bi bi-check-lg ms-2" aria-hidden="true"></i></a>
              </li>
              <li><a className="dropdown-item" href="#" hreflang="en">English</a></li>
              <li><a className="dropdown-item" href="#" hreflang="es">Español</a></li>
            </ul>
          
          </li>

{/* full screen ----------------------------------------------------------------------*/}
          <li className="nav-item dropdown">
            <button
              className="nav-link"
              type="button"
              data-lte-toggle="fullscreen"
              aria-label="Toggle fullscreen"
              aria-expanded="false"
            >
              <i data-lte-icon="maximize" className="bi bi-arrows-fullscreen"></i>
              <i data-lte-icon="minimize" className="bi bi-fullscreen-exit d-none"></i>
            </button>
          </li>

{/* Modo claro/escuro ----------------------------------------------------------------*/}
          <li className="nav-item dropdown">
            <button
              className="nav-link"
              type="button"
              data-bs-toggle="dropdown"
              aria-label="Tema claro"
              aria-expanded="false"
            >
              <i className="bi bi-sun-fill" data-lte-theme-icon="light"></i>
              <i className="bi bi-moon-fill d-none" data-lte-theme-icon="dark"></i>
              <i className="bi bi-circle-half d-none" data-lte-theme-icon="auto"></i>
            </button>

            <ul className="dropdown-menu dropdown-menu-end" aria-labelledby="bd-theme">
              <li>
                <button type="button" className="dropdown-item d-flex align-items-center active" data-bs-theme-value="light" aria-pressed="true">
                  <i className="bi bi-sun-fill me-2"></i>Light<i className="bi bi-check-lg ms-auto"></i>
                </button>
              </li>
              <li>
                <button type="button" className="dropdown-item d-flex align-items-center" data-bs-theme-value="dark" aria-pressed="false">
                  <i className="bi bi-moon-fill me-2"></i>Dark<i className="bi bi-check-lg ms-auto d-none"></i>
                </button>
              </li>
              <li>
                <button type="button" className="dropdown-item d-flex align-items-center" data-bs-theme-value="auto" aria-pressed="false">
                  <i className="bi bi-circle-half me-2"></i>Auto<i className="bi bi-check-lg ms-auto d-none"></i>
                </button>
              </li>
            </ul>
     
          </li>

{/* usuario logado -------------------------------------------------------------------*/}
          <li className="nav-item dropdown user-menu">
            <button
              className="nav-link d-flex align-items-center gap-2"
              type="button"
              data-bs-toggle="dropdown"
              aria-label="user"
              aria-expanded="false"
            >
              <i className="bi bi-person-circle fs-4" aria-hidden="true" />
              <span>{user?.name ?? "Anomino"}</span>
            </button>

            <ul className="dropdown-menu dropdown-menu-lg dropdown-menu-end">
              <li className="user-header text-bg-primary">
                {/*<img src="./assets/img/user2-160x160.jpg" className="rounded-circle shadow" alt="Alexander Pierce"></img>*/}
                <i className="bi bi-person-circle fs-1 rounded-circle shadow" aria-hidden="true"></i>
                <p>{user?.name ?? "Anomino"} - Web Developer<small>Member since Nov. 2023</small></p>
              </li>
              <li className="user-body">
                <div className="row">
                  <div className="col-4 text-center">
                    <a href="#">Followers</a>
                  </div>
                  <div className="col-4 text-center">
                    <a href="#">Sales</a>
                  </div>
                  <div className="col-4 text-center">
                    <a href="#">Friends</a>
                  </div>
                </div>
              </li>
              <li className="user-footer">
                <a href="#" className="btn btn-outline-secondary">Profile</a>
                <a href="#" className="btn btn-outline-danger float-end" onClick={logout}>Sign out</a>
              </li>
            </ul>


          </li>
        </ul>

      </div>
    </nav>
  );
}

export default Header;