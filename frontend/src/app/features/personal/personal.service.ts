import { Injectable } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable, tap } from 'rxjs';
import { environment } from '../../../environments/environment';
import { AccesoRequest, PasswordRequest, Persona, PersonaPage, PersonaRequest } from './personal.model';

@Injectable({ providedIn: 'root' })
export class PersonalService {
  private readonly baseUrl = `${environment.apiUrl}/admin/personas`;

  constructor(private http: HttpClient) {}

  // filtro=texto libre, estado=1|0|undefined(todos), tipoper=A|P|undefined(todos)
  listar(filtro: string, estado: string, tipoper: string, page: number, size = 15): Observable<PersonaPage> {
    let params = new HttpParams().set('page', page).set('size', size);
    if (filtro) params = params.set('filtro', filtro);
    if (estado) params = params.set('estado', estado);
    if (tipoper) params = params.set('tipoper', tipoper);

    return this.http.get<PersonaPage>(this.baseUrl, { params }).pipe(
      tap((data) => console.log('Respuesta del backend (GET /api/admin/personas):', data))
    );
  }

  crear(body: PersonaRequest): Observable<Persona> {
    return this.http.post<Persona>(this.baseUrl, body);
  }

  actualizar(codper: number, body: PersonaRequest): Observable<Persona> {
    return this.http.put<Persona>(`${this.baseUrl}/${codper}`, body);
  }

  anular(codper: number): Observable<void> {
    return this.http.delete<void>(`${this.baseUrl}/${codper}`);
  }

  habilitar(codper: number): Observable<void> {
    return this.http.put<void>(`${this.baseUrl}/${codper}/habilitar`, {});
  }

  asignarAcceso(codper: number, body: AccesoRequest): Observable<Persona> {
    return this.http.post<Persona>(`${this.baseUrl}/${codper}/acceso`, body);
  }

  modificarAcceso(codper: number, body: PasswordRequest): Observable<Persona> {
    return this.http.put<Persona>(`${this.baseUrl}/${codper}/acceso`, body);
  }
}
