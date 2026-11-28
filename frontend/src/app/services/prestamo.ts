import { Injectable } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';
import { PrestamoRegistro } from './modelos';

@Injectable({ providedIn: 'root' })
export class PrestamoService {
  private readonly apiUrl = '/api/prestamos';

  constructor(private http: HttpClient) {}

  registrar(estudianteId: number, libroId: number): Observable<PrestamoRegistro> {
    const params = new HttpParams().set('estudianteId', estudianteId).set('libroId', libroId);
    return this.http.post<PrestamoRegistro>(this.apiUrl, null, { params });
  }

  devolver(prestamoId: number): Observable<PrestamoRegistro> {
    return this.http.put<PrestamoRegistro>(`${this.apiUrl}/${prestamoId}/devolucion`, null);
  }
}
