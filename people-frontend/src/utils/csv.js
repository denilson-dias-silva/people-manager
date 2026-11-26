function formatCsvValue(value) {
  if (value === null || value === undefined) return "";

  const text = Array.isArray(value) || typeof value === "object"
    ? JSON.stringify(value)
    : String(value);
  const safeText = /^[\t\r ]*[=+\-@]/.test(text) ? `'${text}` : text;

  return `"${safeText.replaceAll('"', '""')}"`;
}

export function ExportarCsv(lista, nomeArquivo = "exportacao.csv") {
  if (!Array.isArray(lista) || lista.length === 0) {
    throw new Error("Informe uma lista com pelo menos um registro para exportar.");
  }
  
  if (lista.some((item) => item === null || typeof item !== "object" || Array.isArray(item))) {
    throw new Error("Cada registro da lista deve ser um objeto.");
  }

  const colunas = [...new Set(lista.flatMap((item) => Object.keys(item)))];
  if (colunas.length === 0) {
    throw new Error("Os registros não possuem campos para exportar.");
  }

  const linhas = [
    colunas.map(formatCsvValue).join(","),
    ...lista.map((item) =>
      colunas.map((coluna) => formatCsvValue(item[coluna])).join(","),
    ),
  ];
  const conteudo = `\uFEFF${linhas.join("\r\n")}`;
  const arquivo = new Blob([conteudo], { type: "text/csv;charset=utf-8;" });
  const url = URL.createObjectURL(arquivo);
  const link = document.createElement("a");

  link.href = url;
  link.download = nomeArquivo.toLowerCase().endsWith(".csv")
    ? nomeArquivo
    : `${nomeArquivo}.csv`;
  document.body.appendChild(link);
  link.click();
  link.remove();
  window.setTimeout(() => URL.revokeObjectURL(url), 0);
}