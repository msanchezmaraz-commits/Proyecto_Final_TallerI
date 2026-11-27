import { Injectable, inject } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from '../../../environments/environment';
import { Page } from '../../core/models/page.model';

export type TipoAsignacion = 'menu-procesos' | 'rol-menus' | 'usuario-roles';
export type ModoAsignacion = 'SI' | 'NO' | 'TODOS';

export interface Principal {
  id: string;
  nombre: string;
}

export interface ItemAsignable {
  id: string;
  nombre: string;
  extra: string;
  asignado: boolean;
}

@Injectable({ providedIn: 'root' })
export class AsignacionService {
  private http = inject(HttpClient);
  private readonly baseUrl = `${environment.apiUrl}/admin/asignaciones`;

  principales(tipo: TipoAsignacion, filtro: string, page: number, size = 10): Observable<Page<Principal>> {
    let params = new HttpParams().set('page', page).set('size', size);
    if (filtro) params = params.set('filtro', filtro);
    return this.http.get<Page<Principal>>(`${this.baseUrl}/${tipo}/principales`, { params });
  }

  items(tipo: TipoAsignacion, id: string, filtro: string, modo: ModoAsignacion, page: number, size = 10): Observable<Page<ItemAsignable>> {
    let params = new HttpParams().set('page', page).set('size', size).set('modo', modo);
    if (filtro) params = params.set('filtro', filtro);
    return this.http.get<Page<ItemAsignable>>(`${this.baseUrl}/${tipo}/${encodeURIComponent(id)}/items`, { params });
  }

  // Marcar / desmarcar: se guarda internamente en MEPRO, ROLME o ROLUSU
  asignar(tipo: TipoAsignacion, id: string, itemId: string, asignado: boolean): Observable<void> {
    const params = new HttpParams().set('asignado', asignado);
    return this.http.put<void>(`${this.baseUrl}/${tipo}/${encodeURIComponent(id)}/items/${itemId}`, {}, { params });
  }
}
