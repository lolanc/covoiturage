import { ComponentFixture, TestBed } from '@angular/core/testing';

import { AnnonceModificationComponent } from './annonce-modification-component';

describe('AnnonceModificationComponent', () => {
  let component: AnnonceModificationComponent;
  let fixture: ComponentFixture<AnnonceModificationComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [AnnonceModificationComponent]
    })
    .compileComponents();

    fixture = TestBed.createComponent(AnnonceModificationComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
