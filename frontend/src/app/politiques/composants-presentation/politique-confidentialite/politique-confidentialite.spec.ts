import { ComponentFixture, TestBed } from '@angular/core/testing';
import { provideHttpClient } from '@angular/common/http';
import { provideHttpClientTesting } from '@angular/common/http/testing';
import { PolitiqueConfidentialite } from './politique-confidentialite';
import { provideRouter } from '@angular/router';

describe('PolitiqueConfidentialite', () => {
  let component: PolitiqueConfidentialite;
  let fixture: ComponentFixture<PolitiqueConfidentialite>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [PolitiqueConfidentialite],
      providers: [
        provideHttpClient(),
        provideHttpClientTesting(),
        provideRouter([]),
      ],
    }).compileComponents();

    fixture = TestBed.createComponent(PolitiqueConfidentialite);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
