import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { Estudiante, NuevoEstudiante } from './modelos';

@Injectable({ providedIn: 'root' })
export class EstudianteService {
  private readonly apiUrl = '/api/estudiantes';

  constructor(private http: HttpClient) {}

  registrar(estudiante: NuevoEstudiante): Observable<Estudiante> {
    return this.http.post<Estudiante>(this.apiUrl, estudiante);
  }
}
