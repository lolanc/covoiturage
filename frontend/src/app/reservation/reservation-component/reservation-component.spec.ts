import { ComponentFixture, TestBed } from '@angular/core/testing';
import { ReservationComponent } from './reservation-component';

/**
 * Suite de tests pour ReservationComponent.
 */
describe('ReservationComponent', () => {
  let component: ReservationComponent;
  let fixture: ComponentFixture<ReservationComponent>;

  // Configuration du module de test avant chaque test
  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [ReservationComponent]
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