import { ComponentFixture, TestBed } from '@angular/core/testing';
import { ActivatedRoute } from '@angular/router';
import { AnnonceModificationComponent } from './annonce-modification-component';
import { provideHttpClient } from '@angular/common/http';

describe('AnnonceModificationComponent', () => {
  let component: AnnonceModificationComponent;
  let fixture: ComponentFixture<AnnonceModificationComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [AnnonceModificationComponent],
      providers: [
        provideHttpClient(),
        {
          provide: ActivatedRoute,
          useValue: {
            snapshot: {
              paramMap: {
                get: (key: string) => '1'
              }
            }
          }
        }
      ]
    }).compileComponents();

    fixture = TestBed.createComponent(AnnonceModificationComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
