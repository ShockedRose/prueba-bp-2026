export function matchesSearch<T extends object>(row: T, term: string): boolean {
  const normalized = term.trim().toLowerCase();
  if (!normalized) return true;
  return Object.values(row).some((value) =>
    String(value ?? "")
      .toLowerCase()
      .includes(normalized),
  );
}
export function downloadBase64Pdf(base64: string, filename: string): void {
  const link = document.createElement("a");
  link.href = `data:application/pdf;base64,${base64}`;
  link.download = filename;
  link.click();
}
