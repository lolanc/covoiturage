import { ComponentFixture, TestBed } from '@angular/core/testing';

import { ModaleConfirmationEnvoi } from './modale-confirmation-envoi';

describe('ModaleConfirmationEnvoi', () => {
  let component: ModaleConfirmationEnvoi;
  let fixture: ComponentFixture<ModaleConfirmationEnvoi>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [ModaleConfirmationEnvoi]
    })
    .compileComponents();

    fixture = TestBed.createComponent(ModaleConfirmationEnvoi);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
