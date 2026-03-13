import { ComponentFixture, TestBed } from '@angular/core/testing';

import { AffichageDetailsTrajetComponent } from './affichage-details-trajet-component';

describe('AffichageDetailsTrajetComponent', () => {
  let component: AffichageDetailsTrajetComponent;
  let fixture: ComponentFixture<AffichageDetailsTrajetComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [AffichageDetailsTrajetComponent]
    })
      .compileComponents();

    fixture = TestBed.createComponent(AffichageDetailsTrajetComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
