import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable, tap } from 'rxjs';
import { environment } from '../../../environments/environment';
import { Usuario } from './student.model';

@Injectable({ providedIn: 'root' })
export class StudentService {
  private readonly baseUrl = `${environment.apiUrl}/usuarios`;

  constructor(private http: HttpClient) {}

  listar(): Observable<Usuario[]> {
    return this.http.get<Usuario[]>(this.baseUrl).pipe(
      tap((data) => console.log('Respuesta del backend (GET /api/usuarios):', data))
    );
  }

  obtener(login: string): Observable<Usuario> {
    return this.http.get<Usuario>(`${this.baseUrl}/${login}`);
  }
}
