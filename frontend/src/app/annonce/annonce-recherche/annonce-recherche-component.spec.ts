import { ComponentFixture, TestBed } from '@angular/core/testing';
import { AnnonceRechercheComponent } from '../annonce-recherche/annonce-recherche-component';
import { HttpClientTestingModule } from '@angular/common/http/testing';
import { AnnonceCarteComponent } from '../composants-presentation/annonce-carte-component/annonce-carte-component';

describe('AnnonceRechercheComponent', () => {
  let component: AnnonceRechercheComponent;
  let fixture: ComponentFixture<AnnonceRechercheComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [
        AnnonceRechercheComponent,
        HttpClientTestingModule,
        AnnonceCarteComponent,
      ],
    }).compileComponents();

    fixture = TestBed.createComponent(AnnonceRechercheComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
