import { Injectable, inject } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from '../../../environments/environment';
import { Page } from '../../core/models/page.model';
import { Combo, Texto, TextoFiltros, TextoRequest } from './texto.model';

@Injectable({ providedIn: 'root' })
export class TextoService {
  private http = inject(HttpClient);
  private readonly baseUrl = `${environment.apiUrl}/biblioteca/textos`;
  private readonly combosUrl = `${environment.apiUrl}/biblioteca/combos`;

  listar(f: TextoFiltros, page: number, size = 15): Observable<Page<Texto>> {
    let params = new HttpParams().set('page', page).set('size', size);
    if (f.filtro) params = params.set('filtro', f.filtro);
    if (f.code !== null) params = params.set('code', f.code);
    if (f.coda !== null) params = params.set('coda', f.coda);
    if (f.codtipo !== null) params = params.set('codtipo', f.codtipo);
    if (f.estado) params = params.set('estado', f.estado);
    return this.http.get<Page<Texto>>(this.baseUrl, { params });
  }

  obtener(codt: number): Observable<Texto> {
    return this.http.get<Texto>(`${this.baseUrl}/${codt}`);
  }

  // Los datos viajan como JSON y el documento digital (opcional) como archivo: multipart/form-data
  crear(body: TextoRequest, archivo: File | null): Observable<Texto> {
    return this.http.post<Texto>(this.baseUrl, this.armar(body, archivo));
  }

  actualizar(codt: number, body: TextoRequest, archivo: File | null): Observable<Texto> {
    return this.http.put<Texto>(`${this.baseUrl}/${codt}`, this.armar(body, archivo));
  }

  anular(codt: number): Observable<void> {
    return this.http.delete<void>(`${this.baseUrl}/${codt}`);
  }

  habilitar(codt: number): Observable<void> {
    return this.http.put<void>(`${this.baseUrl}/${codt}/habilitar`, {});
  }

  // ---- listas desplegables ----
  areas(): Observable<Combo[]> {
    return this.http.get<Combo[]>(`${this.combosUrl}/areas`);
  }
  editoriales(): Observable<Combo[]> {
    return this.http.get<Combo[]>(`${this.combosUrl}/editoriales`);
  }
  tipos(): Observable<Combo[]> {
    return this.http.get<Combo[]>(`${this.combosUrl}/tipos`);
  }
  autores(): Observable<Combo[]> {
    return this.http.get<Combo[]>(`${this.combosUrl}/autores`);
  }

  private armar(body: TextoRequest, archivo: File | null): FormData {
    const fd = new FormData();
    fd.append('datos', new Blob([JSON.stringify(body)], { type: 'application/json' }));
    if (archivo) {
      fd.append('archivo', archivo, archivo.name);
    }
    return fd;
  }
}
