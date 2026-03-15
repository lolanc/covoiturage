import { ComponentFixture, TestBed } from '@angular/core/testing';
import { provideHttpClient } from '@angular/common/http';
import { provideHttpClientTesting } from '@angular/common/http/testing';

import { CreerCompteFormulaireComponent } from './creer-compte-formulaire-component';

describe('CreerCompteFormulaireComponent', () => {
  let component: CreerCompteFormulaireComponent;
  let fixture: ComponentFixture<CreerCompteFormulaireComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [CreerCompteFormulaireComponent],
      providers: [provideHttpClient(), provideHttpClientTesting()],
    }).compileComponents();

    fixture = TestBed.createComponent(CreerCompteFormulaireComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
