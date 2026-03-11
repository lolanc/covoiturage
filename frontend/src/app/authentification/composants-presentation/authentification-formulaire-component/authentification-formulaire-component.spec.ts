import { ComponentFixture, TestBed } from '@angular/core/testing';

import { AuthentificationFormulaireComponent } from './authentification-formulaire-component';

describe('AuthentificationFormulaireComponent', () => {
  let component: AuthentificationFormulaireComponent;
  let fixture: ComponentFixture<AuthentificationFormulaireComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [AuthentificationFormulaireComponent]
    })
      .compileComponents();

    fixture = TestBed.createComponent(AuthentificationFormulaireComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
