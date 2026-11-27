import { Routes } from '@angular/router';
import { authGuard } from './core/guards/auth.guard';

export const routes: Routes = [
  {
    path: '',
    loadComponent: () =>
      import('./layout/main-layout/main-layout').then((m) => m.MainLayout),
    children: [
      {
        path: '',
        pathMatch: 'full',
        // B-20: busqueda de ejemplares digitales = pantalla por defecto del sitio (sin login)
        loadComponent: () =>
          import('./features/busqueda/busqueda').then((m) => m.Busqueda)
      },
      // B-20.1: visualizar un ejemplar digital (sin login)
      {
        path: 'ejemplar/:codt',
        loadComponent: () =>
          import('./features/busqueda/visor').then((m) => m.Visor)
      },

      // ---- Menu "Sistema": procesos Personal, Roles, Menus (CRUD) y Usuarios ----
      {
        path: 'personal',
        canActivate: [authGuard],
        loadComponent: () =>
          import('./features/personal/personal-crud/personal-crud').then((m) => m.PersonalCrud)
      },
      {
        path: 'roles',
        canActivate: [authGuard],
        loadComponent: () =>
          import('./features/roles/roles-crud/roles-crud').then((m) => m.RolesCrud)
      },
      {
        path: 'menus',
        canActivate: [authGuard],
        loadComponent: () =>
          import('./features/menus/menus-crud/menus-crud').then((m) => m.MenusCrud)
      },
      {
        path: 'usuarios',
        canActivate: [authGuard],
        loadComponent: () =>
          import('./features/students/student-list/student-list').then((m) => m.StudentList)
      },
      {
        path: 'usuarios/:codigo',
        canActivate: [authGuard],
        loadComponent: () =>
          import('./features/students/student-detail/student-detail').then((m) => m.StudentDetail)
      },

      // ---- Menu "Biblioteca" (Presentacion #4): Areas, Editoriales, Tipos y Autores ----
      {
        path: 'areas',
        canActivate: [authGuard],
        loadComponent: () =>
          import('./features/areas/areas-crud/areas-crud').then((m) => m.AreasCrud)
      },
      {
        path: 'editoriales',
        canActivate: [authGuard],
        loadComponent: () =>
          import('./features/editoriales/editoriales-crud/editoriales-crud').then((m) => m.EditorialesCrud)
      },
      {
        path: 'tipos',
        canActivate: [authGuard],
        loadComponent: () =>
          import('./features/tipos/tipos-crud/tipos-crud').then((m) => m.TiposCrud)
      },
      {
        path: 'autores',
        canActivate: [authGuard],
        loadComponent: () =>
          import('./features/autores/autores-crud/autores-crud').then((m) => m.AutoresCrud)
      },

      // ---- Menu "Biblioteca" (Proyecto final): Textos, Ejemplares, Prestamos y Devoluciones ----
      {
        path: 'textos',
        canActivate: [authGuard],
        loadComponent: () =>
          import('./features/textos/textos-crud').then((m) => m.TextosCrud)
      },
      {
        path: 'ejemplares',
        canActivate: [authGuard],
        loadComponent: () =>
          import('./features/ejemplares/ejemplares-crud').then((m) => m.EjemplaresCrud)
      },
      {
        path: 'prestamos',
        canActivate: [authGuard],
        loadComponent: () =>
          import('./features/prestamos/prestamos-crud').then((m) => m.PrestamosCrud)
      },
      {
        path: 'devoluciones',
        canActivate: [authGuard],
        loadComponent: () =>
          import('./features/devoluciones/devoluciones-crud').then((m) => m.DevolucionesCrud)
      },
      {
        path: 'anular-devoluciones',
        canActivate: [authGuard],
        loadComponent: () =>
          import('./features/devoluciones/anulacion-crud').then((m) => m.AnulacionCrud)
      },

      // ---- Menu "Sistema": asignaciones B-17, B-18 y B-19 (mismo componente, cambia data.tipo) ----
      {
        path: 'asignar-procesos',
        canActivate: [authGuard],
        data: { tipo: 'menu-procesos' },
        loadComponent: () =>
          import('./features/asignaciones/asignacion').then((m) => m.Asignacion)
      },
      {
        path: 'asignar-menus',
        canActivate: [authGuard],
        data: { tipo: 'rol-menus' },
        loadComponent: () =>
          import('./features/asignaciones/asignacion').then((m) => m.Asignacion)
      },
      {
        path: 'asignar-roles',
        canActivate: [authGuard],
        data: { tipo: 'usuario-roles' },
        loadComponent: () =>
          import('./features/asignaciones/asignacion').then((m) => m.Asignacion)
      },

      // Compatibilidad con enlaces viejos guardados en la tabla PROCESOS
      { path: 'estudiantes', redirectTo: 'usuarios', pathMatch: 'full' },
      { path: 'loans', redirectTo: 'prestamos', pathMatch: 'full' },

      {
        path: '**',
        loadComponent: () =>
          import('./shared/components/en-construccion/en-construccion').then((m) => m.EnConstruccion)
      }
    ]
  }
];
