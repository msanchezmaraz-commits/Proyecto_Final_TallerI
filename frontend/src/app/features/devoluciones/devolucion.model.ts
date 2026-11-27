export interface Devolucion {
  codd: number;
  fecha: string;
  codp: number;
  estudiante: string;
  estado: number;          // 1 = Activo, 0 = Anulado
}

export interface DetalleDevolucion {
  codinv: number;
  titulo: string;
}

export interface DevolucionFiltros {
  fechaIni: string;
  fechaFin: string;
  estudiante: string;
}
