import { TestBed } from '@angular/core/testing';
import { provideHttpClient } from '@angular/common/http';
import {
  provideHttpClientTesting,
  HttpTestingController,
} from '@angular/common/http/testing';
import { ReservationService } from './reservation-service';

describe('ReservationService', () => {
  let service: ReservationService;
  let httpMock: HttpTestingController;

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [
        ReservationService,
        provideHttpClient(),
        provideHttpClientTesting(),
      ],
    });

    service = TestBed.inject(ReservationService);
    httpMock = TestBed.inject(HttpTestingController);
  });

  afterEach(() => {
    httpMock.verify();
  });

  it('should be created', () => {
    expect(service).toBeTruthy();
  });

  it('should send a POST request to create a reservation', () => {
    const mockRequest = { idAnnonce: 1, utilisateurId: 1, nombrePlaces: 2 };
    const idAnnonce = 1;

    service.creerReservation(idAnnonce, mockRequest).subscribe();

    const req = httpMock.expectOne(
      `http://localhost:8080/api/reservations/${idAnnonce}/reserver`,
    );

    expect(req.request.method).toBe('POST');
    expect(req.request.body).toEqual(mockRequest);

    req.flush({ status: 'success' });
  });
});
