import { Component, EventEmitter, Output, inject, signal } from '@angular/core';
import { ReactiveFormsModule, FormBuilder, Validators } from '@angular/forms';
import { AuthService } from '../../../core/services/auth.service';

@Component({
  selector: 'app-login-modal',
  standalone: true,
  imports: [ReactiveFormsModule],
  templateUrl: './login-modal.html',
  styleUrl: './login-modal.css'
})
export class LoginModal {
  private fb = inject(FormBuilder);
  private authService = inject(AuthService);

  @Output() loginExitoso = new EventEmitter<void>();
  @Output() cerrar = new EventEmitter<void>();

  form = this.fb.group({
    login: ['', Validators.required],
    password: ['', Validators.required]
  });

  cargando = signal(false);
  error = signal<string | null>(null);

  onSubmit(): void {
    if (this.form.invalid) return;

    this.cargando.set(true);
    this.error.set(null);

    this.authService.login({
      login: this.form.value.login!,
      password: this.form.value.password!
    }).subscribe({
      next: () => {
        this.cargando.set(false);
        this.loginExitoso.emit();
      },
      error: () => {
        this.cargando.set(false);
        this.error.set('Usuario o contraseña incorrectos');
      }
    });
  }

  onCancelar(): void {
    this.cerrar.emit();
  }
}
