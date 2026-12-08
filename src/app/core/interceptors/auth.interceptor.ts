import { HttpInterceptorFn } from '@angular/common/http';
import { inject } from '@angular/core';
import { catchError, throwError } from 'rxjs';
import { AuthService } from '@core/auth/auth.service';

export const authInterceptor: HttpInterceptorFn = (req, next) => {
  const auth=inject(AuthService);
  const token = auth.token();
  if (!token || req.url.endsWith('/auth/login')) {
    return next(req);
  }
  return next(
    req.clone({
      setHeaders: { Authorization: `Bearer ${token}` },
    }),
  ).pipe(catchError(error=>{if(error.status===401 && auth.session())auth.reauthenticationRequired.set(true);return throwError(()=>error);}));
};
