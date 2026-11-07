const formatQuantity = (quantity, singular, plural) =>
  `${quantity} ${quantity === 1 ? singular : plural}`;

export function formatRelativeTime(dateTime, now = Date.now()) {
  const timestamp = new Date(dateTime).getTime();

  if (Number.isNaN(timestamp)) {
    return "Data inválida";
  }

  const differenceInMinutes = Math.floor(Math.abs(now - timestamp) / 60000);
  const isPast = timestamp <= now;
  const prefix = isPast ? "há " : "em ";

  if (differenceInMinutes < 1) {
    return isPast ? "agora" : "em instantes";
  }

  if (differenceInMinutes < 60) {
    return `${prefix}${formatQuantity(differenceInMinutes, "minuto", "minutos")}`;
  }

  const hours = Math.floor(differenceInMinutes / 60);
  const minutes = differenceInMinutes % 60;

  if (hours < 24) {
    const elapsed = [
      formatQuantity(hours, "hora", "horas"),
      ...(minutes > 0 ? [formatQuantity(minutes, "minuto", "minutos")] : []),
    ].join(" e ");

    return `${prefix}${elapsed}`;
  }

  const days = Math.floor(hours / 24);
  return `${prefix}${formatQuantity(days, "dia", "dias")}`;
}

export function formatRelativeTimeShort(dateTime, now = Date.now()) {
  const timestamp = new Date(dateTime).getTime();

  if (Number.isNaN(timestamp)) {
    return "Invalid date";
  }

  const differenceInMinutes = Math.floor(Math.abs(now - timestamp) / 60000);

  if (differenceInMinutes < 60) {
    return `${differenceInMinutes} min${differenceInMinutes === 1 ? "" : "s"}`;
  }

  const hours = Math.floor(differenceInMinutes / 60);

  if (hours < 24) {
    return `${hours} hour${hours === 1 ? "" : "s"}`;
  }

  const days = Math.floor(hours / 24);
  return `${days} day${days === 1 ? "" : "s"}`;
}
