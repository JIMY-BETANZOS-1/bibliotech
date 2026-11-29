import { ComponentFixture, TestBed } from '@angular/core/testing';
import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { Prestamos } from './prestamos';

describe('Prestamos (pantalla 2)', () => {
  let fixture: ComponentFixture<Prestamos>;
  let component: Prestamos;
  let httpMock: HttpTestingController;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [Prestamos],
      providers: [provideHttpClient(), provideHttpClientTesting()],
    }).compileComponents();

    fixture = TestBed.createComponent(Prestamos);
    component = fixture.componentInstance;
    httpMock = TestBed.inject(HttpTestingController);
    fixture.detectChanges();
  });

  afterEach(() => httpMock.verify());

  it('registra un préstamo y muestra los ejemplares que quedan', () => {
    component.estudianteId = 1;
    component.libroId = 2;

    component.registrarPrestamo();

    const req = httpMock.expectOne((r) => r.method === 'POST' && r.url === '/api/prestamos');
    expect(req.request.params.get('estudianteId')).toBe('1');
    req.flush({
      id: 5,
      estado: 'ACTIVO',
      fechaPrestamo: '2026-11-28',
      estudiante: { id: 1, nombre: 'Juan', dni: '70000001', estado: 'ACTIVO' },
      libro: { id: 2, isbn: '978-2', titulo: 'Angular', autor: 'Equipo', ejemplaresDisponibles: 2 },
    });

    expect(component.exitoPrestamo()).toBe(true);
    expect(component.mensajePrestamo()).toContain('Ejemplares disponibles');
    expect(component.mensajePrestamo()).toContain('2');
  });

  it('muestra el mensaje de la regla RN-03 cuando el préstamo se rechaza', () => {
    component.estudianteId = 1;
    component.libroId = 3;

    component.registrarPrestamo();

    httpMock
      .expectOne((r) => r.method === 'POST')
      .flush(
        { status: 409, error: 'Conflict', mensaje: 'No hay ejemplares disponibles', detalles: [] },
        { status: 409, statusText: 'Conflict' },
      );

    expect(component.exitoPrestamo()).toBe(false);
    expect(component.mensajePrestamo()).toBe('No hay ejemplares disponibles');
  });

  it('pide los IDs si faltan, sin llamar al backend', () => {
    component.registrarPrestamo();
    component.devolverLibro();

    expect(component.exitoPrestamo()).toBe(false);
    expect(component.exitoDevolucion()).toBe(false);
    httpMock.expectNone(() => true);
  });

  it('devuelve un libro (RN-04) y muestra el resultado', () => {
    component.prestamoId = 5;

    component.devolverLibro();

    const req = httpMock.expectOne('/api/prestamos/5/devolucion');
    expect(req.request.method).toBe('PUT');
    req.flush({
      id: 5,
      estado: 'DEVUELTO',
      fechaPrestamo: '2026-11-28',
      estudiante: { id: 1, nombre: 'Juan', dni: '70000001', estado: 'ACTIVO' },
      libro: { id: 2, isbn: '978-2', titulo: 'Angular', autor: 'Equipo', ejemplaresDisponibles: 3 },
    });

    expect(component.exitoDevolucion()).toBe(true);
    expect(component.mensajeDevolucion()).toContain('devuelto');
  });

  it('muestra el mensaje del backend si el préstamo no existe (404)', () => {
    component.prestamoId = 999;

    component.devolverLibro();

    httpMock
      .expectOne('/api/prestamos/999/devolucion')
      .flush(
        { status: 404, error: 'Not Found', mensaje: 'El préstamo no existe', detalles: [] },
        { status: 404, statusText: 'Not Found' },
      );

    expect(component.mensajeDevolucion()).toBe('El préstamo no existe');
  });

  it('registra un estudiante y muestra su ID', () => {
    component.nombre = 'Ana';
    component.dni = '70000009';

    component.registrarEstudiante();

    httpMock
      .expectOne((r) => r.method === 'POST' && r.url === '/api/estudiantes')
      .flush({ id: 12, nombre: 'Ana', dni: '70000009', estado: 'ACTIVO' });

    expect(component.mensajeEstudiante()).toContain('ID 12');
  });
});
