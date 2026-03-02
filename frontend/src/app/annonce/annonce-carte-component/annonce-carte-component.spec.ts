import { ComponentFixture, TestBed } from '@angular/core/testing';

import { AnnonceCarteComponent } from './annonce-carte-component';

describe('AnnonceCarteComponent', () => {
  let component: AnnonceCarteComponent;
  let fixture: ComponentFixture<AnnonceCarteComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [AnnonceCarteComponent]
    })
    .compileComponents();

    fixture = TestBed.createComponent(AnnonceCarteComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
