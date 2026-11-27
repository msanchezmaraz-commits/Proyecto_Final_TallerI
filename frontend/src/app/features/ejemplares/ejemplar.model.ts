export interface Ejemplar {
  codinv: number;
  disponible: number;     // 1 = Libre, 0 = Ocupado (prestado)
  estado: number;         // 1 = Activo, 0 = De baja
  codt: number;
  perResp: string;
  perAnula: string | null;
}
