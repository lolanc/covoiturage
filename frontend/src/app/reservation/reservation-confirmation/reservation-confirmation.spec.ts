import { ComponentFixture, TestBed } from '@angular/core/testing';

import { ReservationConfirmation } from './reservation-confirmation';

describe('ReservationConfirmation', () => {
  let component: ReservationConfirmation;
  let fixture: ComponentFixture<ReservationConfirmation>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [ReservationConfirmation]
    })
    .compileComponents();

    fixture = TestBed.createComponent(ReservationConfirmation);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });


  it('should initialize with ride data from router state', () => {
    expect(component.annonceSelectionnee).toBeTruthy();
    expect(component.annonceSelectionnee?.conducteur.nom).toBe('Dubois');
  });


  it('should navigate back to /annonces if no data is provided', () => {
  
    component.annonceSelectionnee = null;
    component.ngOnInit();
    
  });

});
