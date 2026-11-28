import { ComponentFixture, TestBed } from '@angular/core/testing';
import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { Libros } from './libros';

describe('Libros (pantalla 1)', () => {
  let fixture: ComponentFixture<Libros>;
  let component: Libros;
  let httpMock: HttpTestingController;

  const lista = [
    { id: 1, isbn: '978-1', titulo: 'Java', autor: 'Gosling', ejemplaresDisponibles: 3, estado: 'DISPONIBLE' },
    { id: 2, isbn: '978-2', titulo: 'Datos', autor: 'Autor', ejemplaresDisponibles: 0, estado: 'NO DISPONIBLE' },
  ];

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [Libros],
      providers: [provideHttpClient(), provideHttpClientTesting()],
    }).compileComponents();

    fixture = TestBed.createComponent(Libros);
    component = fixture.componentInstance;
    httpMock = TestBed.inject(HttpTestingController);
    fixture.detectChanges(); // ngOnInit → GET /api/libros
  });

  afterEach(() => httpMock.verify());

  it('muestra la lista de libros del backend con su estado', async () => {
    httpMock.expectOne('/api/libros').flush(lista);
    await fixture.whenStable();
    fixture.detectChanges();

    const filas = (fixture.nativeElement as HTMLElement).querySelectorAll('tbody tr');
    expect(filas.length).toBe(2);
    expect(filas[0].textContent).toContain('DISPONIBLE');
    expect(filas[1].textContent).toContain('NO DISPONIBLE');
  });

  it('el ISBN es obligatorio', () => {
    httpMock.expectOne('/api/libros').flush([]);
    component.isbn = '   ';
    component.titulo = 'Java';
    component.autor = 'Gosling';
    component.ejemplares = 1;

    expect(component.validar()).toEqual(['El ISBN es obligatorio']);
  });

  it('los ejemplares no pueden ser negativos', () => {
    httpMock.expectOne('/api/libros').flush([]);
    component.isbn = '978-1';
    component.titulo = 'Java';
    component.autor = 'Gosling';
    component.ejemplares = -1;

    expect(component.validar()).toEqual(['Los ejemplares no pueden ser negativos']);
  });

  it('no llama al backend si el formulario es inválido', () => {
    httpMock.expectOne('/api/libros').flush([]);
    component.isbn = '';

    component.registrar();

    expect(component.errores().length).toBeGreaterThan(0);
    httpMock.expectNone('/api/libros'); // no hubo POST
  });

  it('registra el libro (POST) cuando los datos son válidos y recarga la lista', () => {
    httpMock.expectOne('/api/libros').flush([]);
    component.isbn = '978-9';
    component.titulo = 'Nuevo';
    component.autor = 'Autor';
    component.ejemplares = 4;

    component.registrar();

    const post = httpMock.expectOne((r) => r.method === 'POST' && r.url === '/api/libros');
    expect(post.request.body).toEqual({ isbn: '978-9', titulo: 'Nuevo', autor: 'Autor', ejemplaresDisponibles: 4 });
    post.flush({ id: 9, isbn: '978-9', titulo: 'Nuevo', autor: 'Autor', ejemplaresDisponibles: 4, estado: 'DISPONIBLE' });

    expect(component.exito()).toBe(true);
    httpMock.expectOne((r) => r.method === 'GET' && r.url === '/api/libros').flush([]);
  });

  it('muestra el mensaje del backend cuando rechaza el libro (ISBN repetido)', () => {
    httpMock.expectOne('/api/libros').flush([]);
    component.isbn = '978-1';
    component.titulo = 'Java';
    component.autor = 'Gosling';
    component.ejemplares = 1;

    component.registrar();

    httpMock
      .expectOne((r) => r.method === 'POST')
      .flush(
        { status: 409, error: 'Conflict', mensaje: 'Ya existe un libro con el ISBN 978-1', detalles: [] },
        { status: 409, statusText: 'Conflict' },
      );

    expect(component.exito()).toBe(false);
    expect(component.mensaje()).toBe('Ya existe un libro con el ISBN 978-1');
  });
});
