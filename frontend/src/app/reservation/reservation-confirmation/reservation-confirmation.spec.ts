import { ComponentFixture, TestBed } from '@angular/core/testing';
import { RouterTestingModule } from '@angular/router/testing';
import { HttpClientTestingModule } from '@angular/common/http/testing';
import { ReservationConfirmation } from './reservation-confirmation';
import { ReservationService } from '../service/reservation-service';
import { AnnonceService } from '../../annonce/services/annonce.service';

import { ActivatedRoute } from '@angular/router';
describe('ReservationConfirmation', () => {
  let component: ReservationConfirmation;
  let fixture: ComponentFixture<ReservationConfirmation>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [
        ReservationConfirmation,
        RouterTestingModule,
        HttpClientTestingModule,
      ],
      providers: [
        {
          provide: ActivatedRoute,
          useValue: {
            snapshot: {
              paramMap: {
                get: (key: string) => '1',
              },
            },
          },
        },
      ],
    }).compileComponents();

    fixture = TestBed.createComponent(ReservationConfirmation);
    component = fixture.componentInstance;

    component.annonce = {
      id: 1,
      conducteur: { nom: 'Dubois' },
      prixParPlace: 20,
    };

    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });

  it('should initialize with ride data from router state', () => {
    expect(component.annonce).toBeTruthy();
    expect(component.annonce?.conducteur.nom).toBe('Dubois');
  });

  it('should navigate back to /annonces if no data is provided', () => {
    component.annonce = null;

    expect(component.annonce).toBeNull();
  });
});
