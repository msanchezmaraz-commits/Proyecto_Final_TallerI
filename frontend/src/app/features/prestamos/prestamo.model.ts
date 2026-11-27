export interface DetallePrestamo {
  codinv: number;
  titulo: string;
  estado: number;          // 1 = Prestado, 0 = Devuelto
}

export interface Prestamo {
  codp: number;
  fecha: string;           // aaaa-mm-dd
  ci: string;
  estudiante: string;
  fini: string;
  ffin: string;
  tipopres: number;        // 1 = Domicilio, 2 = En sala
  estado: number;          // 1 = Activo, 0 = De baja
  cantidad: number;
  pendientes: number;
  registradoPor: string;
  detalle: DetallePrestamo[] | null;
}

export interface PrestamoRequest {
  fecha: string;
  fini: string;
  ffin: string;
  tipopres: number;
  ci: string;
  codinvs: number[];
}

export interface Estudiante {
  ci: string;
  nombre: string;
}

export interface Libre {
  codinv: number;
  titulo: string;
}

export interface PrestamoFiltros {
  fechaIni: string;
  fechaFin: string;
  estudiante: string;
  estado: '' | '1' | '0';
}
