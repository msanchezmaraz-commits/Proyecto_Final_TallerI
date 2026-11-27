export interface Area {
  coda: number;
  nombre: string;
  estado: number;          // 1 = Activo, 0 = Anulado (de baja)
}

export interface AreaRequest {
  nombre: string;
}
export interface Area { coda: number; nombre: string; estado: number; nivel: number; }
export interface AreaRequest { nombre: string; nivel: number; }