import { Component, OnInit, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { LibroService } from '../services/libro';
import { Libro, mensajeDeError } from '../services/modelos';

@Component({
  selector: 'app-libros',
  imports: [FormsModule],
  templateUrl: './libros.html',
  styleUrl: './libros.css',
})
export class Libros implements OnInit {
  libros = signal<Libro[]>([]);
  errores = signal<string[]>([]);
  mensaje = signal('');
  exito = signal<boolean | null>(null);

  isbn = '';
  titulo = '';
  autor = '';
  ejemplares: number | null = 0;

  constructor(private libroService: LibroService) {}

  ngOnInit(): void {
    this.cargar();
  }

  cargar(): void {
    this.libroService.listar().subscribe({
      next: (lista) => this.libros.set(lista),
      error: (err) => {
        this.exito.set(false);
        this.mensaje.set(mensajeDeError(err, 'No se pudo cargar el catálogo.'));
      },
    });
  }

  /** RN-01: ISBN, título y autor obligatorios; ejemplares no negativos. */
  validar(): string[] {
    const errores: string[] = [];
    if (this.isbn.trim() === '') {
      errores.push('El ISBN es obligatorio');
    }
    if (this.titulo.trim() === '') {
      errores.push('El título es obligatorio');
    }
    if (this.autor.trim() === '') {
      errores.push('El autor es obligatorio');
    }
    if (this.ejemplares === null || this.ejemplares === undefined) {
      errores.push('Los ejemplares son obligatorios');
    } else if (this.ejemplares < 0) {
      errores.push('Los ejemplares no pueden ser negativos');
    }
    return errores;
  }

  registrar(): void {
    this.mensaje.set('');
    this.exito.set(null);

    const errores = this.validar();
    this.errores.set(errores);
    if (errores.length > 0) {
      return;
    }

    this.libroService
      .registrar({
        isbn: this.isbn.trim(),
        titulo: this.titulo.trim(),
        autor: this.autor.trim(),
        ejemplaresDisponibles: this.ejemplares as number,
      })
      .subscribe({
        next: (libro) => {
          this.exito.set(true);
          this.mensaje.set(`Libro "${libro.titulo}" registrado correctamente.`);
          this.limpiarFormulario();
          this.cargar();
        },
        error: (err) => {
          this.exito.set(false);
          this.mensaje.set(mensajeDeError(err, 'No se pudo registrar el libro.'));
        },
      });
  }

  private limpiarFormulario(): void {
    this.isbn = '';
    this.titulo = '';
    this.autor = '';
    this.ejemplares = 0;
  }
}
