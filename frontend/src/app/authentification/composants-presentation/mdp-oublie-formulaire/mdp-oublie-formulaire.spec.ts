
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { LucideAngularModule, Mail } from 'lucide-angular';

import { MdpOublieFormulaire } from './mdp-oublie-formulaire';

describe('MdpOublieFormulaire', () => {
  let component: MdpOublieFormulaire;
  let fixture: ComponentFixture<MdpOublieFormulaire>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [MdpOublieFormulaire, LucideAngularModule.pick({ Mail })],
    }).compileComponents();

    fixture = TestBed.createComponent(MdpOublieFormulaire);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
