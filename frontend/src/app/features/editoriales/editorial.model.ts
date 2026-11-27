export interface Editorial {
  code: number;
  nombre: string;
  estado: number;          // 1 = Activo, 0 = Anulado (de baja)
}

export interface EditorialRequest {
  nombre: string;
}
