import { HttpErrorResponse } from '@angular/common/http';
import { Component, HostBinding, Input, Output, EventEmitter, inject, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { Router } from '@angular/router';
import { AuthService } from '@core/auth/auth.service';

@Component({
  selector: 'app-login-page',
  imports: [ReactiveFormsModule],
  templateUrl: './login-page.html',
  styleUrl: './login-page.scss',
})
export class LoginPage {
  @Input() embedded = false;
  @Output() accepted = new EventEmitter<void>();
  @HostBinding('class.embedded') get isEmbedded(): boolean {return this.embedded;}
  private readonly fb = inject(FormBuilder);
  private readonly auth = inject(AuthService);
  private readonly router = inject(Router);

  protected readonly error = signal<string | null>(null);
  protected readonly loading = signal(false);
  protected readonly success = signal(false);
  protected completeLogin():void {this.success.set(false);if(this.embedded)this.accepted.emit();void this.router.navigateByUrl('/home');}

  protected readonly form = this.fb.nonNullable.group({
    username: ['', Validators.required],
    password: ['', Validators.required],
  });

  protected submit(): void {
    if (this.loading() || this.success()) return;
    if (this.form.invalid || !this.form.getRawValue().username.trim()) {
      this.form.markAllAsTouched();
      this.error.set('Debe ingresar el nombre del usuario y la contraseña.');
      return;
    }
    const values = this.form.getRawValue();
    this.authenticate({
      username: values.username.trim(),
      password: values.password,
    });
  }

  private authenticate(credentials: { username: string; password: string }): void {
    this.error.set(null);
    this.loading.set(true);
    this.auth.login(credentials).subscribe({
      next: () => {this.loading.set(false);this.success.set(true);},
      error: (err: HttpErrorResponse) => {
        this.loading.set(false);
        const backendMessage =
          typeof err.error?.mensaje === 'string' ? err.error.mensaje :
          typeof err.error?.message === 'string' ? err.error.message : null;
        if (err.status === 0 || [502,503,504].includes(err.status)) {
          this.error.set('El servidor de Render no respondió. Compruebe su conexión y vuelva a pulsar Aceptar.');
        } else if (backendMessage) {
          this.error.set(`${backendMessage} (HTTP ${err.status})`);
        } else if (err.status === 401 || err.status === 403) {
          this.error.set('Nombre de usuario o contraseña incorrectos. (HTTP ' + err.status + ').');
        } else {
          this.error.set('No se pudo conectar con el servidor (HTTP ' + err.status + ').');
        }
      },
    });
  }
}
