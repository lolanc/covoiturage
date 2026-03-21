import { ComponentFixture, TestBed } from '@angular/core/testing';
import { ReservationComponent } from './reservation-component';
import { provideHttpClient } from '@angular/common/http';
import { provideHttpClientTesting } from '@angular/common/http/testing';
import { provideRouter } from '@angular/router';

/**
 * Suite de tests pour ReservationComponent.
 */
describe('ReservationComponent', () => {
  let component: ReservationComponent;
  let fixture: ComponentFixture<ReservationComponent>;

  // Configuration du module de test avant chaque test
  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [ReservationComponent],
      providers: [provideHttpClient(), provideHttpClientTesting()
        ,provideRouter([])],
    }).compileComponents();

    fixture = TestBed.createComponent(ReservationComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  // Vérifie que le composant est créé correctement
  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
