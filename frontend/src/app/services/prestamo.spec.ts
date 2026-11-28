import { TestBed } from '@angular/core/testing';
import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { PrestamoService } from './prestamo';
import { EstudianteService } from './estudiante';

describe('PrestamoService y EstudianteService', () => {
  let prestamos: PrestamoService;
  let estudiantes: EstudianteService;
  let httpMock: HttpTestingController;

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [provideHttpClient(), provideHttpClientTesting()],
    });
    prestamos = TestBed.inject(PrestamoService);
    estudiantes = TestBed.inject(EstudianteService);
    httpMock = TestBed.inject(HttpTestingController);
  });

  afterEach(() => httpMock.verify());

  it('POST /api/prestamos envía estudianteId y libroId como parámetros', () => {
    prestamos.registrar(1, 2).subscribe((p) => expect(p.id).toBe(10));

    const req = httpMock.expectOne(
      (r) => r.url === '/api/prestamos' && r.params.get('estudianteId') === '1' && r.params.get('libroId') === '2',
    );
    expect(req.request.method).toBe('POST');
    req.flush({ id: 10, estado: 'ACTIVO' });
  });

  it('PUT /api/prestamos/{id}/devolucion devuelve el libro', () => {
    prestamos.devolver(10).subscribe((p) => expect(p.estado).toBe('DEVUELTO'));

    const req = httpMock.expectOne('/api/prestamos/10/devolucion');
    expect(req.request.method).toBe('PUT');
    req.flush({ id: 10, estado: 'DEVUELTO' });
  });

  it('POST /api/estudiantes registra un estudiante', () => {
    estudiantes.registrar({ nombre: 'Juan', dni: '70000001' }).subscribe((e) => expect(e.estado).toBe('ACTIVO'));

    const req = httpMock.expectOne('/api/estudiantes');
    expect(req.request.method).toBe('POST');
    req.flush({ id: 1, nombre: 'Juan', dni: '70000001', estado: 'ACTIVO' });
  });
});
