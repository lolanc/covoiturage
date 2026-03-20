import {
  HttpEvent,
  HttpHandler,
  HttpInterceptor,
  HttpRequest,
} from '@angular/common/http';
import { Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { environnement } from '../../../environnements/environnements';

@Injectable()
export class IntercepteurRequete implements HttpInterceptor {
  intercept(
    requeteInitiale: HttpRequest<unknown>,
    suivant: HttpHandler,
  ): Observable<HttpEvent<unknown>> {
    if (!requeteInitiale.url.startsWith(environnement.backendUrl)) {
      return suivant.handle(requeteInitiale);
    }

    return suivant.handle(requeteInitiale.clone({ withCredentials: true }));
  }
}
