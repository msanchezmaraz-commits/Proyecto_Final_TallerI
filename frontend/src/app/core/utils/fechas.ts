/** Fecha local en formato aaaa-mm-dd (el que usan <input type="date"> y el backend). */
export function aIso(d: Date): string {
  const mm = String(d.getMonth() + 1).padStart(2, '0');
  const dd = String(d.getDate()).padStart(2, '0');
  return `${d.getFullYear()}-${mm}-${dd}`;
}

export function hoyIso(): string {
  return aIso(new Date());
}

/** Suma (o resta) dias a una fecha aaaa-mm-dd. */
export function sumarDias(iso: string, dias: number): string {
  const [y, m, d] = iso.split('-').map(Number);
  const f = new Date(y, m - 1, d);
  f.setDate(f.getDate() + dias);
  return aIso(f);
}

/** aaaa-mm-dd -> dd/mm/aaaa para mostrar en pantalla. */
export function mostrarFecha(iso: string | null | undefined): string {
  if (!iso) return '';
  const [y, m, d] = iso.split('-');
  return `${d}/${m}/${y}`;
}
