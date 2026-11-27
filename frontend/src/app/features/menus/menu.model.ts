export interface Proceso {
  codp: number;
  nombre: string;
  enlace: string;
  estado: number;
}

export interface MenuAdmin {
  codm: number;
  nombre: string;
  estado: number;
  procesos: Proceso[];
}

export interface MenuRequest {
  nombre: string;
  estado?: number;
  idsProcesos?: number[];
}
