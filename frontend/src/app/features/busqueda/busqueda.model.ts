import { Combo } from '../textos/texto.model';

export interface TextoDigital {
  codt: number;
  titulo: string;
  autores: string | null;
  editorial: string;
  fecha: string | null;
  area: string;
  tipo: string;
}

export interface FiltrosPublicos {
  areas: Combo[];
  editoriales: Combo[];
  tipos: Combo[];
}
