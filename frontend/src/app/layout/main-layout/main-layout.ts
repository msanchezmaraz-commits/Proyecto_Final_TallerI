import { registerLocaleData } from '@angular/common';
import localeEs from '@angular/common/locales/es';
import { Component, OnInit, signal } from '@angular/core';
import { DatePipe } from '@angular/common';
import { Router, RouterLink, RouterOutlet } from '@angular/router';
import { AuthService } from '../../core/services/auth.service';
import { MenuService } from '../../core/services/menu.service';
import { FotoService } from '../../core/services/foto.service';
import { GrupoMenu } from '../../core/models/api-response.model';
import { LoginModal } from '../../shared/components/login-modal/login-modal';
import { FotoModal } from '../../shared/components/foto-modal/foto-modal';
registerLocaleData(localeEs);
@Component({
  selector: 'app-main-layout',
  standalone: true,
  imports: [RouterOutlet, RouterLink, DatePipe, LoginModal, FotoModal],
  templateUrl: './main-layout.html',
  styleUrl: './main-layout.css'
})
export class MainLayout implements OnInit {
  hoy = new Date();
  panelAbierto = signal(false);
  loginModalAbierto = signal(false);
  sidebarAbierto = signal(false);
  fotoModal = signal<'cambiar' | 'eliminar' | null>(null);

  roles = signal<string[]>([]);
  rolSeleccionado = signal<string>('');
  grupos = signal<GrupoMenu[]>([]);
  gruposAbiertos = signal<Set<string>>(new Set());

  constructor(
  public authService: AuthService,
  public fotoService: FotoService,
  private menuService: MenuService,
  private router: Router
) {}

  ngOnInit(): void {
    this.cargarSesion();
  }

  private cargarSesion(): void {
    if (!this.authService.isAuthenticated()) {
      this.roles.set([]);
      this.grupos.set([]);
      return;
    }

    // Los roles llegan del backend como "ROLE_ADMINISTRADOR" -> los limpiamos
    const rolesLimpios = (this.authService.currentUser()?.roles ?? []).map((r) =>
      r.replace('ROLE_', '')
    );
    this.roles.set(rolesLimpios);

    if (rolesLimpios.length > 0) {
      this.rolSeleccionado.set(rolesLimpios[0]);
      this.cargarMenu(rolesLimpios[0]);
    }
  }

  onCambioRol(nuevoRol: string): void {
    this.rolSeleccionado.set(nuevoRol);
    this.cargarMenu(nuevoRol);
    this.router.navigate(['/']); 
  }

  private cargarMenu(rol: string): void {
    this.menuService.obtenerPorRol(rol).subscribe({
      next: (data) => {
        this.grupos.set(data);
        // Al cargar, el primer grupo del menu (tipo acordeon) empieza expandido
        this.gruposAbiertos.set(data.length > 0 ? new Set([data[0].nombreGrupo]) : new Set());
      },
      error: () => this.grupos.set([])
    });
  }

  grupoAbierto(nombreGrupo: string): boolean {
    return this.gruposAbiertos().has(nombreGrupo);
  }

  toggleGrupo(nombreGrupo: string): void {
    const nuevo = new Set(this.gruposAbiertos());
    if (nuevo.has(nombreGrupo)) {
      nuevo.delete(nombreGrupo);
    } else {
      nuevo.add(nombreGrupo);
    }
    this.gruposAbiertos.set(nuevo);
  }

  toggleSidebar(): void {
    this.sidebarAbierto.update((v) => !v);
  }

  togglePanel(): void {
    this.panelAbierto.update((v) => !v);
  }

  cerrarPanel(): void {
    this.panelAbierto.set(false);
  }

  // Botones "Cambiar foto" / "Eliminar foto" del panel B-3
  abrirFoto(modo: 'cambiar' | 'eliminar'): void {
    this.panelAbierto.set(false);
    this.fotoModal.set(modo);
  }

  cerrarFoto(): void {
    this.fotoModal.set(null);
  }

  abrirLoginModal(): void {
    this.panelAbierto.set(false);
    this.loginModalAbierto.set(true);
  }

  cerrarLoginModal(): void {
    this.loginModalAbierto.set(false);
  }

  alLoginExitoso(): void {
    this.loginModalAbierto.set(false);
    this.cargarSesion();
  }

  desconectar(): void {
  this.authService.logout();
  this.panelAbierto.set(false);
  this.cargarSesion();
  this.router.navigate(['/']);      
  }
}
