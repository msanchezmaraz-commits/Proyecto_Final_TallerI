import { Component, OnInit, inject, signal } from '@angular/core';
import { Router } from '@angular/router';
import { Paginador } from '../../shared/components/paginador/paginador';
import { AuthService } from '../../core/services/auth.service';
import { mensajeErrorHttp } from '../../core/utils/http-error';
import { mostrarFecha } from '../../core/utils/fechas';
import { BusquedaService } from './busqueda.service';
import { FiltrosPublicos, TextoDigital } from './busqueda.model';

/**
 * Pantalla B-20 Gestion Busquedas de Ejemplares Digitales (PDF pag. 60). Es la pantalla por defecto /
 * presentacion del sitio (no necesita login). Todos los parametros son opcionales. Muestra las
 * [Cantidades encontradas] y cada resultado es un enlace que abre el visor B-20.1.
 */
@Component({
  selector: 'app-busqueda',
  standalone: true,
  imports: [Paginador],
  templateUrl: './busqueda.html'
})
export class Busqueda implements OnInit {
  private service = inject(BusquedaService);
  private router = inject(Router);
  authService = inject(AuthService);

  readonly mostrarFecha = mostrarFecha;

  filtros = signal<FiltrosPublicos>({ areas: [], editoriales: [], tipos: [] });

  titulo = signal('');
  autor = signal('');
  areaSel = signal<number | null>(null);
  editorialSel = signal<number | null>(null);
  tipoSel = signal<number | null>(null);

  resultados = signal<TextoDigital[]>([]);
  cargando = signal(true);
  error = signal<string | null>(null);
  pagina = signal(0);
  totalPaginas = signal(1);
  totalElementos = signal(0);

  ngOnInit(): void {
    this.service.filtros().subscribe({
      next: (f) => this.filtros.set(f),
      error: (e) => this.error.set(mensajeErrorHttp(e))
    });
    this.buscar();
  }

  buscar(): void {
    this.cargando.set(true);
    const f = {
      titulo: this.titulo(),
      autor: this.autor(),
      coda: this.areaSel(),
      code: this.editorialSel(),
      codtipo: this.tipoSel()
    };
    this.service.buscar(f, this.pagina(), 10).subscribe({
      next: (data) => {
        this.resultados.set(data.content);
        this.totalPaginas.set(Math.max(data.totalPages, 1));
        this.totalElementos.set(data.totalElements);
        this.cargando.set(false);
      },
      error: (e) => {
        this.cargando.set(false);
        this.error.set(mensajeErrorHttp(e));
      }
    });
  }

  nuevaBusqueda(): void {
    this.pagina.set(0);
    this.buscar();
  }

  private aNumero(v: string): number | null {
    return v ? Number(v) : null;
  }
  onArea(v: string): void {
    this.areaSel.set(this.aNumero(v));
    this.nuevaBusqueda();
  }
  onEditorial(v: string): void {
    this.editorialSel.set(this.aNumero(v));
    this.nuevaBusqueda();
  }
  onTipo(v: string): void {
    this.tipoSel.set(this.aNumero(v));
    this.nuevaBusqueda();
  }

  limpiar(): void {
    this.titulo.set('');
    this.autor.set('');
    this.areaSel.set(null);
    this.editorialSel.set(null);
    this.tipoSel.set(null);
    this.nuevaBusqueda();
  }

  irAPagina(p: number): void {
    if (p < 0 || p >= this.totalPaginas()) return;
    this.pagina.set(p);
    this.buscar();
  }

  // B-20.1: abre el visor del ejemplar seleccionado
  abrir(t: TextoDigital): void {
    this.router.navigate(['/ejemplar', t.codt]);
  }
}
