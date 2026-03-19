import { ComponentFixture, TestBed } from '@angular/core/testing';
import { provideHttpClient } from '@angular/common/http';
import { ActivatedRoute, provideRouter } from '@angular/router';

import { GererAnnonceComponent } from './gerer-annonce-component';

describe('GererAnnonceComponent', () => {
  let component: GererAnnonceComponent;
  let fixture: ComponentFixture<GererAnnonceComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [GererAnnonceComponent],
      providers: [
        provideHttpClient(),
        provideRouter([]),
        {
          provide: ActivatedRoute,
          useValue: {
            snapshot: {
              paramMap: {
                get: (_key: string) => '1'
              }
            }
          }
        }
      ]
    }).compileComponents();

    fixture = TestBed.createComponent(GererAnnonceComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});