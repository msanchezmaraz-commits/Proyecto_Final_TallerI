export interface ApiErrorResponse {
  timestamp: string;
  status: number;
  mensaje?: string;
  errores?: Record<string, string>;
}

export interface AuthResponse {
  fecha: string;
  saludo: string;
  cedula: string;
  user: string;
  token: string;
  username: string;
  codper: number;
  foto: string | null;
  roles: string[];
}

export interface LoginRequest {
  login: string;
  password: string;
}

export interface OpcionMenu {
  nombre: string;
  url: string;
}

export interface GrupoMenu {
  nombreGrupo: string;
  opciones: OpcionMenu[];
}
