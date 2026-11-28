import { Component, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { EstudianteService } from '../services/estudiante';
import { PrestamoService } from '../services/prestamo';
import { mensajeDeError } from '../services/modelos';

@Component({
  selector: 'app-prestamos',
  imports: [FormsModule],
  templateUrl: './prestamos.html',
  styleUrl: './prestamos.css',
})
export class Prestamos {
  // Registrar estudiante (RN-02)
  nombre = '';
  dni = '';
  mensajeEstudiante = signal('');
  exitoEstudiante = signal<boolean | null>(null);

  // Registrar préstamo (RN-03)
  estudianteId: number | null = null;
  libroId: number | null = null;
  mensajePrestamo = signal('');
  exitoPrestamo = signal<boolean | null>(null);

  // Devolver libro (RN-04)
  prestamoId: number | null = null;
  mensajeDevolucion = signal('');
  exitoDevolucion = signal<boolean | null>(null);

  constructor(
    private estudianteService: EstudianteService,
    private prestamoService: PrestamoService,
  ) {}

  registrarEstudiante(): void {
    if (this.nombre.trim() === '' || this.dni.trim() === '') {
      this.exitoEstudiante.set(false);
      this.mensajeEstudiante.set('El nombre y el DNI son obligatorios');
      return;
    }
    this.estudianteService.registrar({ nombre: this.nombre.trim(), dni: this.dni.trim() }).subscribe({
      next: (estudiante) => {
        this.exitoEstudiante.set(true);
        this.mensajeEstudiante.set(
          `Estudiante registrado con ID ${estudiante.id} (estado ${estudiante.estado}).`,
        );
        this.nombre = '';
        this.dni = '';
      },
      error: (err) => {
        this.exitoEstudiante.set(false);
        this.mensajeEstudiante.set(mensajeDeError(err, 'No se pudo registrar el estudiante.'));
      },
    });
  }

  registrarPrestamo(): void {
    if (this.estudianteId === null || this.libroId === null) {
      this.exitoPrestamo.set(false);
      this.mensajePrestamo.set('Indique el ID del estudiante y el ID del libro');
      return;
    }
    this.prestamoService.registrar(this.estudianteId, this.libroId).subscribe({
      next: (prestamo) => {
        this.exitoPrestamo.set(true);
        this.mensajePrestamo.set(
          `Préstamo ${prestamo.id} registrado. Ejemplares disponibles de "${prestamo.libro.titulo}": ${prestamo.libro.ejemplaresDisponibles}`,
        );
      },
      error: (err) => {
        this.exitoPrestamo.set(false);
        this.mensajePrestamo.set(mensajeDeError(err, 'No se pudo registrar el préstamo.'));
      },
    });
  }

  devolverLibro(): void {
    if (this.prestamoId === null) {
      this.exitoDevolucion.set(false);
      this.mensajeDevolucion.set('Indique el ID del préstamo');
      return;
    }
    this.prestamoService.devolver(this.prestamoId).subscribe({
      next: (prestamo) => {
        this.exitoDevolucion.set(true);
        this.mensajeDevolucion.set(
          `Préstamo ${prestamo.id} devuelto. Ejemplares disponibles de "${prestamo.libro.titulo}": ${prestamo.libro.ejemplaresDisponibles}`,
        );
      },
      error: (err) => {
        this.exitoDevolucion.set(false);
        this.mensajeDevolucion.set(mensajeDeError(err, 'No se pudo devolver el libro.'));
      },
    });
  }
}
