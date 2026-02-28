import { ComponentFixture, TestBed } from '@angular/core/testing';
import { PageAnnonceComponent } from './page-annonce-component';
import { provideHttpClient } from '@angular/common/http';
import { provideHttpClientTesting } from '@angular/common/http/testing';

describe('PageAnnonceComponent', () => {
  let component: PageAnnonceComponent;
  let fixture: ComponentFixture<PageAnnonceComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [PageAnnonceComponent],
      providers: [provideHttpClient(), provideHttpClientTesting()],
    })
      .overrideComponent(PageAnnonceComponent, {
        set: { template: '<div>stub page annonce</div>' },
      })
      .compileComponents();

    fixture = TestBed.createComponent(PageAnnonceComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
