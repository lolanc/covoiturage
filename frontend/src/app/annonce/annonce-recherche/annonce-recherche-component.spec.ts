import { ComponentFixture, TestBed } from '@angular/core/testing';
import { AnnonceRechercheComponent } from '../annonce-recherche/annonce-recherche-component';
import { AnnonceCarteComponent } from '../composants-presentation/annonce-carte-component/annonce-carte-component';
import {provideHttpClientTesting } from '@angular/common/http/testing';
import { provideHttpClient } from '@angular/common/http';
import { provideRouter } from '@angular/router';

describe('AnnonceRechercheComponent', () => {
  let component: AnnonceRechercheComponent;
  let fixture: ComponentFixture<AnnonceRechercheComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [AnnonceRechercheComponent, AnnonceCarteComponent],
      providers: [
        provideHttpClient(),
        provideHttpClientTesting(),
        provideRouter([])
      ]
    }).compileComponents();
    

    fixture = TestBed.createComponent(AnnonceRechercheComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
