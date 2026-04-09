import { ComponentFixture, TestBed } from '@angular/core/testing';
import { LucideAngularModule, Lock } from 'lucide-angular';

import { ReinitialisationMdpFormulaire } from './reinitialisation-mdp-formulaire';

describe('ReinitialisationMdpFormulaire', () => {
  let component: ReinitialisationMdpFormulaire;
  let fixture: ComponentFixture<ReinitialisationMdpFormulaire>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [
        ReinitialisationMdpFormulaire,
        LucideAngularModule.pick({ Lock }),
      ],
    }).compileComponents();

    fixture = TestBed.createComponent(ReinitialisationMdpFormulaire);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
