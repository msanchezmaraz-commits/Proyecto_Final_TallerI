import { Component, OnInit, inject, signal } from '@angular/core';
import { ActivatedRoute } from '@angular/router';
import { Paginador } from '../../shared/components/paginador/paginador';
import { mensajeErrorHttp } from '../../core/utils/http-error';
import { AsignacionService, ItemAsignable, ModoAsignacion, Principal, TipoAsignacion } from './asignacion.service';

interface Configuracion {
  titulo: string;
  tituloIzq: string;
  tituloDer: string;
  encabIzq: string;
  encabDer: string;
  mostrarExtra: boolean;
  filtroIzq: string;
  filtroDer: string;
}

const CONFIGURACIONES: Record<TipoAsignacion, Configuracion> = {
  'menu-procesos': {
    titulo: 'Asignación Procesos a Menú',
    tituloIzq: 'Lista de Menús',
    tituloDer: 'Lista de Procesos',
    encabIzq: 'LISTA DE MENUS',
    encabDer: 'LISTA DE PROCESOS',
    mostrarExtra: true,
    filtroIzq: 'Filtro (nombre del menú)',
    filtroDer: 'Filtro (nombre del proceso)'
  },
  'rol-menus': {
    titulo: 'Asignación Menús a Rol',
    tituloIzq: 'Lista de Roles',
    tituloDer: 'Lista de Menús',
    encabIzq: 'LISTA DE ROLES',
    encabDer: 'LISTA DE MENUS',
    mostrarExtra: false,
    filtroIzq: 'Filtro (nombre del rol)',
    filtroDer: 'Filtro (nombre del menú)'
  },
  'usuario-roles': {
    titulo: 'Asignación Roles a Usuario',
    tituloIzq: 'Lista de Usuarios',
    tituloDer: 'Lista de Roles',
    encabIzq: 'LISTA DE USUARIOS',
    encabDer: 'LISTA DE ROLES',
    mostrarExtra: false,
    filtroIzq: 'Filtro (nombres y apellidos del usuario)',
    filtroDer: 'Filtro (nombre del rol)'
  }
};

/**
 * Pantallas B-17 (procesos a un menu), B-18 (menus a un rol) y B-19 (roles a un usuario) del PDF.
 * Misma estructura en las tres: lista de la izquierda con radio (solo se elige uno) y lista de la derecha con
 * checks. Cada vez que se marca o desmarca un check se guarda al instante en MEPRO, ROLME o ROLUSU.
 * El tipo se toma de la ruta (data.tipo). Ambas listas tienen paginador de 10 elementos.
 */
@Component({
  selector: 'app-asignacion',
  standalone: true,
  imports: [Paginador],
  templateUrl: './asignacion.html',
  styleUrl: './asignacion.css'
})
export class Asignacion implements OnInit {
  private service = inject(AsignacionService);
  private ruta = inject(ActivatedRoute);

  tipo: TipoAsignacion = 'menu-procesos';
  cfg: Configuracion = CONFIGURACIONES['menu-procesos'];

  error = signal<string | null>(null);

  // ---------- lista izquierda ----------
  filtroIzq = signal('');
  principales = signal<Principal[]>([]);
  paginaIzq = signal(0);
  totalPaginasIzq = signal(1);
  totalElementosIzq = signal(0);
  seleccionado = signal<Principal | null>(null);

  // ---------- lista derecha ----------
  filtroDer = signal('');
  modo = signal<ModoAsignacion>('TODOS');
  items = signal<ItemAsignable[]>([]);
  paginaDer = signal(0);
  totalPaginasDer = signal(1);
  totalElementosDer = signal(0);

  ngOnInit(): void {
    const tipo = this.ruta.snapshot.data['tipo'] as TipoAsignacion | undefined;
    if (tipo && CONFIGURACIONES[tipo]) {
      this.tipo = tipo;
      this.cfg = CONFIGURACIONES[tipo];
    }
    this.cargarIzq();
  }

  // ================= Izquierda =================

  cargarIzq(): void {
    this.service.principales(this.tipo, this.filtroIzq(), this.paginaIzq(), 10).subscribe({
      next: (data) => {
        this.principales.set(data.content);
        this.totalPaginasIzq.set(Math.max(data.totalPages, 1));
        this.totalElementosIzq.set(data.totalElements);
      },
      error: (e) => this.error.set(mensajeErrorHttp(e))
    });
  }

  onFiltroIzq(): void {
    this.paginaIzq.set(0);
    this.cargarIzq();
  }

  irAPaginaIzq(p: number): void {
    if (p < 0 || p >= this.totalPaginasIzq()) return;
    this.paginaIzq.set(p);
    this.cargarIzq();
  }

  // Radio: solo se puede seleccionar uno
  seleccionar(p: Principal): void {
    this.seleccionado.set(p);
    this.paginaDer.set(0);
    this.cargarDer();
  }

  // ================= Derecha =================

  cargarDer(): void {
    const s = this.seleccionado();
    if (!s) {
      this.items.set([]);
      return;
    }
    this.service.items(this.tipo, s.id, this.filtroDer(), this.modo(), this.paginaDer(), 10).subscribe({
      next: (data) => {
        if (data.content.length === 0 && this.paginaDer() > 0) {
          this.paginaDer.set(this.paginaDer() - 1);
          this.cargarDer();
          return;
        }
        this.items.set(data.content);
        this.totalPaginasDer.set(Math.max(data.totalPages, 1));
        this.totalElementosDer.set(data.totalElements);
      },
      error: (e) => this.error.set(mensajeErrorHttp(e))
    });
  }

  onFiltroDer(): void {
    this.paginaDer.set(0);
    this.cargarDer();
  }

  onCambioModo(m: ModoAsignacion): void {
    this.modo.set(m);
    this.paginaDer.set(0);
    this.cargarDer();
  }

  irAPaginaDer(p: number): void {
    if (p < 0 || p >= this.totalPaginasDer()) return;
    this.paginaDer.set(p);
    this.cargarDer();
  }

  // Check: al marcar o desmarcar se guarda internamente en la tabla intermedia
  alternar(item: ItemAsignable, marcado: boolean): void {
    const s = this.seleccionado();
    if (!s) return;
    this.error.set(null);
    this.service.asignar(this.tipo, s.id, item.id, marcado).subscribe({
      next: () => {
        // En los modos SI / NO el elemento cambia de lista, asi que se vuelve a consultar
        if (this.modo() === 'TODOS') {
          this.items.set(this.items().map((i) => (i.id === item.id ? { ...i, asignado: marcado } : i)));
        } else {
          this.cargarDer();
        }
      },
      error: (e) => {
        this.error.set(mensajeErrorHttp(e));
        this.cargarDer();   // vuelve a mostrar el estado real
      }
    });
  }
}
