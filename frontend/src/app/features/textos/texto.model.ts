export interface Combo {
  id: number;
  nombre: string;
  sw: number | null;       // solo en TIPOS: 1 = requiere subir documento digital
}

export interface AutorMini {
  coda: number;
  nombre: string;
}

export interface Texto {
  codt: number;
  titulo: string;
  resumen: string | null;
  isbn: string | null;
  edicion: number | null;
  fechapub: string | null;     // aaaa-mm-dd
  estado: number;              // 1 = Activo, 0 = De baja
  coda: number;
  area: string;
  code: number;
  editorial: string;
  codtipo: number | null;
  tipo: string | null;
  sw: number | null;
  documento: string | null;    // nombre del documento digital (TIPOTEX.DOCUM)
  autores: AutorMini[];
}

export interface TextoRequest {
  titulo: string;
  resumen: string;
  isbn: string;
  edicion: number | null;
  fechapub: string | null;
  coda: number;
  code: number;
  codtipo: number;
  idsAutores: number[];
}

export interface TextoFiltros {
  filtro: string;
  code: number | null;
  coda: number | null;
  codtipo: number | null;
  estado: '' | '1' | '0';
}
