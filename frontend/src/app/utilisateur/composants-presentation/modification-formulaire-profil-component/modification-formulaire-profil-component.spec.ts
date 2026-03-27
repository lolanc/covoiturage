import { ComponentFixture, TestBed } from '@angular/core/testing';

import { ModificationFormulaireProfilComponent } from './modification-formulaire-profil-component';

describe('ModificationFormulaireProfilComponent', () => {
  let component: ModificationFormulaireProfilComponent;
  let fixture: ComponentFixture<ModificationFormulaireProfilComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [ModificationFormulaireProfilComponent]
    })
    .compileComponents();

    fixture = TestBed.createComponent(ModificationFormulaireProfilComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
