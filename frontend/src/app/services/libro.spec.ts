import { TestBed } from '@angular/core/testing';
import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { LibroService } from './libro';

describe('LibroService', () => {
  let service: LibroService;
  let httpMock: HttpTestingController;

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [provideHttpClient(), provideHttpClientTesting()],
    });
    service = TestBed.inject(LibroService);
    httpMock = TestBed.inject(HttpTestingController);
  });

  afterEach(() => httpMock.verify());

  it('GET /api/libros devuelve la lista con su estado', () => {
    const libros = [
      { id: 1, isbn: '978-1', titulo: 'Java', autor: 'Gosling', ejemplaresDisponibles: 3, estado: 'DISPONIBLE' },
    ];

    service.listar().subscribe((resultado) => expect(resultado).toEqual(libros));

    const req = httpMock.expectOne('/api/libros');
    expect(req.request.method).toBe('GET');
    req.flush(libros);
  });

  it('POST /api/libros envía el libro nuevo y devuelve el creado', () => {
    const nuevo = { isbn: '978-2', titulo: 'Angular', autor: 'Equipo', ejemplaresDisponibles: 2 };

    service.registrar(nuevo).subscribe((libro) => expect(libro.id).toBe(7));

    const req = httpMock.expectOne('/api/libros');
    expect(req.request.method).toBe('POST');
    expect(req.request.body).toEqual(nuevo);
    req.flush({ ...nuevo, id: 7, estado: 'DISPONIBLE' }, { status: 201, statusText: 'Created' });
  });
});
