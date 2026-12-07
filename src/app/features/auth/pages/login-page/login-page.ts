import { HttpErrorResponse } from '@angular/common/http';
import { Component, inject, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { ActivatedRoute, Router } from '@angular/router';

declare const DEMO_MODE: boolean;
import { AuthService } from '@core/auth/auth.service';

@Component({
  selector: 'app-login-page',
  imports: [ReactiveFormsModule],
  templateUrl: './login-page.html',
  styleUrl: './login-page.scss',
})
export class LoginPage {
  private readonly fb = inject(FormBuilder);
  private readonly auth = inject(AuthService);
  private readonly router = inject(Router);
  private readonly route = inject(ActivatedRoute);
  protected readonly directAccess = typeof DEMO_MODE !== 'undefined' && DEMO_MODE && this.route.snapshot.queryParamMap.get('salir') !== '1';

  protected readonly error = signal<string | null>(null);
  protected readonly loading = signal(false);

  protected readonly form = this.fb.nonNullable.group({
    username: ['', Validators.required],
    password: ['', Validators.required],
  });

  constructor() {
    if (this.directAccess) {
      if (this.auth.isAuthenticated()) {
        void this.router.navigateByUrl('/home', { replaceUrl: true });
      } else {
        this.submitDemo();
      }
    }
  }

  protected submit(): void {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }
    const values = this.form.getRawValue();
    this.authenticate({
      username: values.username.trim(),
      password: values.password,
    });
  }

  // Este botón evita que el autocompletado del navegador envíe un usuario antiguo como "admin".
  protected submitDemo(): void {
    this.form.setValue({ username: 'demo', password: 'demo' });
    this.authenticate({ username: 'demo', password: 'demo' });
  }

  private authenticate(credentials: { username: string; password: string }): void {
    this.error.set(null);
    this.loading.set(true);
    this.auth.login(credentials).subscribe({
      next: () => this.router.navigateByUrl('/home', { replaceUrl: true }),
      error: (err: HttpErrorResponse) => {
        this.loading.set(false);
        const backendMessage =
          typeof err.error?.mensaje === 'string' ? err.error.mensaje :
          typeof err.error?.message === 'string' ? err.error.message : null;
        if (backendMessage) {
          this.error.set(`${backendMessage} (HTTP ${err.status})`);
        } else if (err.status === 401 || err.status === 403) {
          this.error.set('El servidor rechazó el acceso de demostración (HTTP ' + err.status + ').');
        } else {
          this.error.set('No se pudo conectar con el servidor (HTTP ' + err.status + ').');
        }
      },
    });
  }
}
