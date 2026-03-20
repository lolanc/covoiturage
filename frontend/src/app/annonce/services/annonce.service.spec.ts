import { TestBed } from '@angular/core/testing';
import { AnnonceService } from './annonce.service';
import { provideHttpClient } from '@angular/common/http';
import { provideHttpClientTesting } from '@angular/common/http/testing';
import { provideRouter } from '@angular/router';

describe('AnnonceService', () => {
  let service: AnnonceService;

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [
        AnnonceService,
        provideHttpClient(),
        provideHttpClientTesting(),
        provideRouter([])
      ],
    });
    service = TestBed.inject(AnnonceService);
  });

  it('should be created', () => {
    expect(service).toBeTruthy();
  });
});
