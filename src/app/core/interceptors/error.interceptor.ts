import { HttpErrorResponse, HttpInterceptorFn } from '@angular/common/http';
import { catchError, throwError, retry, timer } from 'rxjs';

export const errorInterceptor: HttpInterceptorFn = (req, next) =>
  next(req).pipe(
    retry({ count: req.method === 'GET' ? 1 : 0, delay: (error: HttpErrorResponse) => [0,502,503,504].includes(error.status) ? timer(2000) : throwError(() => error) }),
    catchError((error: HttpErrorResponse) => {
      console.error(`[HTTP ${error.status}] ${req.method} ${req.url}`);
      return throwError(() => error);
    }),
  );
