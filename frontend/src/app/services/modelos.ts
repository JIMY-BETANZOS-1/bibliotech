import { HttpErrorResponse } from '@angular/common/http';

export interface Libro {
  id?: number;
  isbn: string;
  titulo: string;
  autor: string;
  ejemplaresDisponibles: number;
  estado?: string;
}

export interface NuevoLibro {
  isbn: string;
  titulo: string;
  autor: string;
  ejemplaresDisponibles: number;
}

export interface Estudiante {
  id?: number;
  nombre: string;
  dni: string;
  estado?: string;
}

export interface NuevoEstudiante {
  nombre: string;
  dni: string;
}

export interface PrestamoRegistro {
  id: number;
  estado: string;
  fechaPrestamo: string;
  estudiante: Estudiante;
  libro: Libro;
}

/** Cuerpo de error uniforme que devuelve el backend. */
export interface ErrorApi {
  status: number;
  error: string;
  mensaje: string;
  detalles: string[];
}

/** Convierte un error HTTP en el mensaje que se muestra al usuario. */
export function mensajeDeError(err: unknown, porDefecto: string): string {
  if (err instanceof HttpErrorResponse) {
    const cuerpo = err.error as Partial<ErrorApi> | null;
    if (cuerpo && typeof cuerpo.mensaje === 'string') {
      const detalles = cuerpo.detalles && cuerpo.detalles.length > 0 ? ': ' + cuerpo.detalles.join(', ') : '';
      return cuerpo.mensaje + detalles;
    }
  }
  return porDefecto;
}
