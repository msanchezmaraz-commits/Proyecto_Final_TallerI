import { Injectable, inject } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from '../../../environments/environment';
import { Page } from '../../core/models/page.model';
import { FiltrosPublicos, TextoDigital } from './busqueda.model';

/** API publica (sin login): B-20 busqueda y B-20.1 visor de ejemplares digitales. */
@Injectable({ providedIn: 'root' })
export class BusquedaService {
  private http = inject(HttpClient);
  private readonly baseUrl = `${environment.apiUrl}/publico`;

  filtros(): Observable<FiltrosPublicos> {
    return this.http.get<FiltrosPublicos>(`${this.baseUrl}/filtros`);
  }

  buscar(
    f: { titulo: string; autor: string; coda: number | null; code: number | null; codtipo: number | null },
    page: number,
    size = 10
  ): Observable<Page<TextoDigital>> {
    let params = new HttpParams().set('page', page).set('size', size);
    if (f.titulo) params = params.set('titulo', f.titulo);
    if (f.autor) params = params.set('autor', f.autor);
    if (f.coda !== null) params = params.set('coda', f.coda);
    if (f.code !== null) params = params.set('code', f.code);
    if (f.codtipo !== null) params = params.set('codtipo', f.codtipo);
    return this.http.get<Page<TextoDigital>>(`${this.baseUrl}/textos`, { params });
  }

  obtener(codt: number): Observable<TextoDigital> {
    return this.http.get<TextoDigital>(`${this.baseUrl}/textos/${codt}`);
  }

  urlDocumento(codt: number): string {
    return `${this.baseUrl}/documentos/${codt}`;
  }
}
