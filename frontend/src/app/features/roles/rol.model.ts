export interface MenuResumen {
  codm: number;
  nombre: string;
}

export interface Rol {
  codr: number;
  nombre: string;
  estado: number;          // 1 = Activo, 0 = De baja
  menus: MenuResumen[];
}

// Los menus de un rol se asignan en la pantalla B-18, por eso aqui solo se envia el nombre
export interface RolRequest {
  nombre: string;
  estado?: number;
  idsMenus?: number[];
}
