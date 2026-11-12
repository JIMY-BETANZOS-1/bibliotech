import { Component, OnInit, inject, signal } from '@angular/core';
import { HttpClient, HttpErrorResponse } from '@angular/common/http';

interface Student { id: number; name: string; suspended: boolean; }
interface Book { id: number; title: string; availableCopies: number; }
interface Loan { id: number; studentId: number; bookId: number; loanDate: string; dueDate: string; returned: boolean; }

type Feedback = { kind: 'ok' | 'error'; text: string } | null;

@Component({
  selector: 'app-root',
  imports: [],
  templateUrl: './app.html',
  styleUrl: './app.css'
})
export class App implements OnInit {
  private readonly http = inject(HttpClient);

  // Las rutas /api/... las reenvía Nginx al contenedor backend.
  private readonly api = '/api';

  protected readonly students = signal<Student[]>([]);
  protected readonly books = signal<Book[]>([]);
  protected readonly loans = signal<Loan[]>([]);
  protected readonly selectedStudent = signal<number | null>(null);
  protected readonly selectedBook = signal<number | null>(null);
  protected readonly feedback = signal<Feedback>(null);
  protected readonly loading = signal(true);

  ngOnInit(): void {
    this.refresh();
  }

  protected refresh(): void {
    this.loading.set(true);
    this.http.get<Student[]>(`${this.api}/students`).subscribe({
      next: (data) => this.students.set(data),
      error: () => this.fail('No se pudo cargar la lista de estudiantes (¿backend en ejecución?).'),
    });
    this.http.get<Book[]>(`${this.api}/books`).subscribe({
      next: (data) => this.books.set(data),
      error: () => this.fail('No se pudo cargar el catálogo de libros.'),
    });
    this.http.get<Loan[]>(`${this.api}/loans`).subscribe({
      next: (data) => {
        this.loans.set(data);
        this.loading.set(false);
      },
      error: () => this.fail('No se pudo cargar la lista de préstamos.'),
    });
  }

  protected onStudent(event: Event): void {
    const value = (event.target as HTMLSelectElement).value;
    this.selectedStudent.set(value ? Number(value) : null);
  }

  protected onBook(event: Event): void {
    const value = (event.target as HTMLSelectElement).value;
    this.selectedBook.set(value ? Number(value) : null);
  }

  protected requestLoan(): void {
    const studentId = this.selectedStudent();
    const bookId = this.selectedBook();
    if (studentId === null || bookId === null) {
      this.feedback.set({ kind: 'error', text: 'Elige un estudiante y un libro.' });
      return;
    }
    this.http.post<Loan>(`${this.api}/loans`, { studentId, bookId }).subscribe({
      next: (loan) => {
        this.feedback.set({ kind: 'ok', text: `Préstamo #${loan.id} registrado. Vence el ${loan.dueDate}.` });
        this.refresh();
      },
      error: (err: HttpErrorResponse) => {
        const text = err.error?.error ?? 'No se pudo registrar el préstamo.';
        this.feedback.set({ kind: 'error', text });
      },
    });
  }

  protected studentName(id: number): string {
    return this.students().find((s) => s.id === id)?.name ?? `#${id}`;
  }

  protected bookTitle(id: number): string {
    return this.books().find((b) => b.id === id)?.title ?? `#${id}`;
  }

  private fail(text: string): void {
    this.loading.set(false);
    this.feedback.set({ kind: 'error', text });
  }
}
