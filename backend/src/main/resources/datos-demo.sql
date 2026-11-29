-- Datos de demostración (solo perfil dev). Sin IDs fijos: la clave natural evita duplicados.
INSERT INTO estudiantes (nombre, dni, estado) VALUES
    ('Juan Perez', '70000001', 'ACTIVO'),
    ('Maria Quispe', '70000002', 'ACTIVO'),
    ('Carlos Mamani', '70000003', 'INACTIVO')
ON CONFLICT (dni) DO NOTHING;

INSERT INTO libros (isbn, titulo, autor, ejemplares_disponibles) VALUES
    ('978-0134685991', 'Programacion en Java', 'James Gosling', 5),
    ('978-1617294945', 'Desarrollo Web con Angular', 'Equipo Angular', 3),
    ('978-0132350884', 'Bases de Datos', 'Autor de prueba', 0)
ON CONFLICT (isbn) DO NOTHING;
