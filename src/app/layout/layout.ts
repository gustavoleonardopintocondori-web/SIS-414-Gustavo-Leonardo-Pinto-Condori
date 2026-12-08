import { Component, DestroyRef, computed, inject, signal } from '@angular/core';
import { ActivatedRoute, Router, RouterOutlet } from '@angular/router';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { AuthService } from '@core/auth/auth.service';
import { LoginPage } from '../features/auth/pages/login-page/login-page';
import { AboutDialog } from './about-dialog/about-dialog';

interface MenuItem {
  label: string;
  mnemonic: number;
  slug?: string;
  action?: 'logout';
}

@Component({
  selector: 'app-layout',
  imports: [RouterOutlet, AboutDialog, LoginPage],
  templateUrl: './layout.html',
  styleUrl: './layout.scss',
})
export class Layout {
  private readonly auth = inject(AuthService);
  private readonly router = inject(Router);

  protected readonly session = this.auth.session;
  protected readonly loginNotice = this.auth.loginNotice;
  protected readonly reauthenticationRequired=this.auth.reauthenticationRequired;
  protected readonly sidebarOpen = signal(false);
  protected readonly aboutOpen = signal(false);
  protected readonly loginOpen = signal(false);
  protected readonly backupQuestion = signal(false);
  protected readonly exitQuestion = signal(false);
  protected readonly notice = signal('');
  protected finishExit(yes:boolean):void {this.exitQuestion.set(false);if(yes)this.logout();else this.notice.set('Salida cancelada.');}
  protected finishBackupQuestion(yes:boolean):void { this.backupQuestion.set(false); if(yes){this.active.set('Respaldos BD');void this.router.navigateByUrl('/home?module=respaldos');}else this.notice.set('Acceso a respaldos cancelado.'); }
  protected readonly active = signal<string | null>(null);
  protected readonly windowLocked = computed(() => !!this.active() || this.reauthenticationRequired() || this.aboutOpen() || this.loginOpen() || this.backupQuestion() || this.exitQuestion() || !!this.notice());

  private static readonly THEMES = [
    '1.PNG',
    '2.PNG',
    '3.PNG',
    '4.PNG',
    '5.PNG',
    '6.png',
    '7.PNG',
    '8.PNG',
    '9.PNG',
  ];

  protected readonly headerBackground = `url('assets/images/barravsiaf.jpg')`;

  protected readonly background = `url('assets/images/themes/${
    Layout.THEMES[Math.floor(Math.random() * Layout.THEMES.length)]
  }')`;

  protected readonly menu: MenuItem[] = [
    { label: 'Activos Fijos', mnemonic: 0, slug: 'activos' },
    { label: 'Grupos y Auxiliares', mnemonic: 0, slug: 'grupos' },
    { label: 'Oficinas y Responsables', mnemonic: 0, slug: 'oficinas' },
    { label: 'Generar Reportes', mnemonic: 8, slug: 'reportes' },
    { label: 'Administración de Reportes', mnemonic: 0, slug: 'admin-reportes' },
    { label: 'Administradores', mnemonic: 1, slug: 'administradores' },
    { label: 'Iniciar sesión', mnemonic: 0, action: 'logout' },
    { label: 'Respaldos BD', mnemonic: 10, slug: 'respaldos' },
    { label: 'Administrar Unidad', mnemonic: 1, slug: 'unidad' },
    { label: 'Localizacion BD', mnemonic: 0, slug: 'localizacion' },
  ];

  constructor() {
    inject(ActivatedRoute).queryParamMap.pipe(takeUntilDestroyed(inject(DestroyRef))).subscribe(params => {
      this.active.set(this.menu.find(item => item.slug === params.get('module'))?.label ?? null);
    });
  }

  protected toggleSidebar(): void {
    if(this.windowLocked())return;
    this.sidebarOpen.update((open) => !open);
  }

  protected canOpenWindow():boolean {
    return !this.windowLocked();
  }
  protected openAbout():void{if(this.canOpenWindow())this.aboutOpen.set(true);}
  protected requestExit():void{if(this.canOpenWindow())this.exitQuestion.set(true);}
  protected select(item: MenuItem): void {
    if(!this.canOpenWindow())return;
    this.loginNotice.set('');
    if (item.action === 'logout') {
      this.sidebarOpen.set(false); this.loginOpen.set(true);
      return;
    }
    if(item.slug === 'respaldos'){this.sidebarOpen.set(false);void this.router.navigateByUrl('/home');this.backupQuestion.set(true);return;}
    this.active.set(item.label);
    this.sidebarOpen.set(false);
    void this.router.navigateByUrl(`/home?module=${item.slug ?? 'activos'}`).then(ok=>{if(!ok)this.active.set(null);},()=>this.active.set(null));
  }

  protected dismissReauthentication():void {this.reauthenticationRequired.set(false);}
  protected logout(): void {
    this.auth.logout();
    this.router.navigateByUrl('/login');
  }
}
