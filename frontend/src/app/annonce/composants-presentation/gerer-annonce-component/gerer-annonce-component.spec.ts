import { ComponentFixture, TestBed } from '@angular/core/testing';

import { GererAnnonceComponent } from './gerer-annonce-component';

describe('GererAnnonceComponent', () => {
  let component: GererAnnonceComponent;
  let fixture: ComponentFixture<GererAnnonceComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [GererAnnonceComponent]
    })
      .compileComponents();

    fixture = TestBed.createComponent(GererAnnonceComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
