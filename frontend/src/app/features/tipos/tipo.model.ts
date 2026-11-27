export interface Tipo {
  codtipo: number;
  nombre: string;
  estado: number;          // 1 = Activo, 0 = Anulado (de baja)
  sw: number;              // 1 = "Con Documento" (requiere subir el libro digital), 0 = por defecto
}

export interface TipoRequest {
  nombre: string;
  sw: number;
}
