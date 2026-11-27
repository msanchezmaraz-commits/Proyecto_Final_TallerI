export interface Autor {
  coda: number;
  nombre: string;
  ap: string | null;
  am: string | null;
  genero: string | null;   // F | M (en AUTORES el genero es opcional)
  estado: number;          // 1 = Activo, 0 = Anulado (de baja)
  nombreCompleto: string;  // "Apellidos y Nombres"
}

export interface AutorRequest {
  nombre: string;
  ap: string;
  am: string;
  genero: string;
}
