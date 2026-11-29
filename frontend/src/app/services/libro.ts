import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { Libro, NuevoLibro } from './modelos';

@Injectable({ providedIn: 'root' })
export class LibroService {
  private readonly apiUrl = '/api/libros';

  constructor(private http: HttpClient) {}

  listar(): Observable<Libro[]> {
    return this.http.get<Libro[]>(this.apiUrl);
  }

  registrar(libro: NuevoLibro): Observable<Libro> {
    return this.http.post<Libro>(this.apiUrl, libro);
  }
}
