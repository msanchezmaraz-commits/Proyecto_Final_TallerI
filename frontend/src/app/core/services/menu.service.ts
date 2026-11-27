import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from '../../../environments/environment';
import { GrupoMenu } from '../models/api-response.model';

@Injectable({ providedIn: 'root' })
export class MenuService {
  constructor(private http: HttpClient) {}

  obtenerPorRol(nombreRol: string): Observable<GrupoMenu[]> {
    return this.http.get<GrupoMenu[]>(`${environment.apiUrl}/menus/${nombreRol}`);
  }
}
