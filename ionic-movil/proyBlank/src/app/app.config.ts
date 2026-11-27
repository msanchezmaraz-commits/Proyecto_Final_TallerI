import { ApplicationConfig } from '@angular/core';
import { provideRouter } from '@angular/router';
import { provideHttpClient, withInterceptors } from '@angular/common/http';
import { provideIonicAngular } from './ionic-imports';
import { routes } from './app.routes';
import { authInterceptor } from './core/auth.interceptor';

// Si tu proyecto ya tiene un app.config.ts (por ejemplo con provideZonelessChangeDetection),
// conserva lo que tenga y solo agrega provideHttpClient(withInterceptors([authInterceptor])).
export const appConfig: ApplicationConfig = {
  providers: [
    provideIonicAngular(),
    provideRouter(routes),
    provideHttpClient(withInterceptors([authInterceptor]))
  ]
};
