import { ComponentFixture, TestBed } from '@angular/core/testing';

import { AnnonceCarteComponent } from './annonce-carte-component';

describe('AnnonceCarteComponent', () => {
  let component: AnnonceCarteComponent;
  let fixture: ComponentFixture<AnnonceCarteComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [AnnonceCarteComponent],
    }).compileComponents();

    fixture = TestBed.createComponent(AnnonceCarteComponent);
    component = fixture.componentInstance;

    //  mock object
    component.annonce = {
      id: 1,
      lieuDepart: 'Paris',
      lieuArrivee: 'Lyon',
      prixParPlace: 30,
      nombrePlacesRestantes: 2,
      nombrePlacesTotal: 4,
      description: 'Belle voiture, non fumeur',
      dateHeureDepart: new Date().toISOString(),
    };

    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
