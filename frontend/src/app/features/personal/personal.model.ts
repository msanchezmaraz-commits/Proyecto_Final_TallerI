export interface Persona {
  codper: number;
  nombre: string;
  ap: string | null;
  am: string | null;
  genero: string;          // F | M
  estado: number;          // 1 = Activo, 0 = Anulado (de baja)
  tipoper: string;         // A = administrativo, P = publico
  foto: string | null;
  ci: string;
  nombreCompleto: string;
  telefonos: string[];
  tieneAcceso: boolean;    // columna K del PDF: ya tiene login/password?
  loginAsignado: string | null;
}

export interface PersonaRequest {
  nombre: string;
  ap: string;
  am: string;
  genero: string;
  tipoper: string;
  ci: string;
  estado: number;
  telefonos: { numero: string }[];
}

export interface PersonaPage {
  content: Persona[];
  page: number;
  size: number;
  totalElements: number;
  totalPages: number;
}

export interface AccesoRequest {
  login: string;
  password: string;
  repetirPassword: string;
}

export interface PasswordRequest {
  password: string;
  repetirPassword: string;
}
