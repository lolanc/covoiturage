import { ComponentFixture, TestBed } from '@angular/core/testing';

import { MdpOublieFormulaire } from './mdp-oublie-formulaire';

describe('MdpOublieFormulaire', () => {
  let component: MdpOublieFormulaire;
  let fixture: ComponentFixture<MdpOublieFormulaire>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [MdpOublieFormulaire]
    })
    .compileComponents();

    fixture = TestBed.createComponent(MdpOublieFormulaire);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
