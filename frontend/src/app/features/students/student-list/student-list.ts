import { Component, effect, inject, signal } from '@angular/core';
import { RouterLink } from '@angular/router';
import { StudentService } from '../student.service';
import { Usuario } from '../student.model';
import { AuthService } from '../../../core/services/auth.service';

@Component({
  selector: 'app-student-list',
  standalone: true,
  imports: [RouterLink],
  templateUrl: './student-list.html',
  styleUrl: './student-list.css'
})
export class StudentList {
  usuarios = signal<Usuario[]>([]);
  cargando = signal(true);

  private authService = inject(AuthService);

  constructor(private studentService: StudentService) {
    // Se re-ejecuta automaticamente cada vez que cambia el estado de sesion
    // (ej: al loguearse desde el modal sin cambiar de ruta).
    effect(() => {
      if (this.authService.isAuthenticated()) {
        this.cargarUsuarios();
      } else {
        this.usuarios.set([]);
        this.cargando.set(false);
      }
    });
  }

  private cargarUsuarios(): void {
    this.cargando.set(true);
    this.studentService.listar().subscribe({
      next: (data) => {
        this.usuarios.set(data);
        this.cargando.set(false);
      },
      error: () => this.cargando.set(false)
    });
  }
}
