import { Component, OnInit, inject, signal } from '@angular/core';
import { ActivatedRoute, Router } from '@angular/router';
import { DomSanitizer, SafeResourceUrl } from '@angular/platform-browser';
import { mensajeErrorHttp } from '../../core/utils/http-error';
import { mostrarFecha } from '../../core/utils/fechas';
import { BusquedaService } from './busqueda.service';
import { TextoDigital } from './busqueda.model';

/** Pantalla B-20.1 Visualizar un Ejemplar (PDF pag. 61): muestra el documento digital seleccionado. */
@Component({
  selector: 'app-visor',
  standalone: true,
  template: `
    <div class="d-flex flex-wrap justify-content-between align-items-center gap-2 mb-3">
      <h2 class="h4 mb-0">Vista Ejemplar</h2>
      <button type="button" class="btn btn-outline-secondary btn-sm" (click)="volver()">⬅ Volver a la búsqueda</button>
    </div>

    @if (error()) {
      <div class="alert alert-danger py-2">{{ error() }}</div>
    }

    @if (texto(); as t) {
      <div class="card shadow-sm mb-3">
        <div class="card-body py-2">
          <div class="fw-semibold">{{ t.titulo }}</div>
          <div class="small text-secondary">
            {{ t.autores || 'Sin autores' }}, {{ t.editorial }}, {{ t.fecha ? mostrarFecha(t.fecha) : 's/f' }}, {{ t.area }}, {{ t.tipo }}
          </div>
        </div>
      </div>

      @if (url(); as u) {
        <div class="card shadow-sm">
          <iframe [src]="u" title="Vista del ejemplar" style="width: 100%; height: 75vh; border: 0"></iframe>
        </div>
        <p class="small text-secondary mt-2">
          Si el documento no se visualiza en tu navegador (por ejemplo un archivo Word),
          <a [href]="descarga()" target="_blank" rel="noopener">ábrelo o descárgalo aquí</a>.
        </p>
      }
    }
  `
})
export class Visor implements OnInit {
  private ruta = inject(ActivatedRoute);
  private router = inject(Router);
  private service = inject(BusquedaService);
  private sanitizer = inject(DomSanitizer);

  readonly mostrarFecha = mostrarFecha;

  texto = signal<TextoDigital | null>(null);
  url = signal<SafeResourceUrl | null>(null);
  descarga = signal('');
  error = signal<string | null>(null);

  ngOnInit(): void {
    const codt = Number(this.ruta.snapshot.paramMap.get('codt'));
    if (!codt) {
      this.error.set('Ejemplar no válido.');
      return;
    }
    this.service.obtener(codt).subscribe({
      next: (t) => {
        this.texto.set(t);
        const direccion = this.service.urlDocumento(codt);
        this.descarga.set(direccion);
        this.url.set(this.sanitizer.bypassSecurityTrustResourceUrl(direccion));
      },
      error: (e) => this.error.set(mensajeErrorHttp(e))
    });
  }

  volver(): void {
    this.router.navigate(['/']);
  }
}
