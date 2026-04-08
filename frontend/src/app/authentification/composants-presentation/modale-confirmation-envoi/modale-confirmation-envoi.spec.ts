import { ComponentFixture, TestBed } from '@angular/core/testing';
import { MAT_DIALOG_DATA, MatDialogRef } from '@angular/material/dialog';
import { provideHttpClient } from '@angular/common/http';
import { provideHttpClientTesting } from '@angular/common/http/testing';

import { ModaleConfirmationEnvoi } from './modale-confirmation-envoi';
import { LucideAngularModule, X, Send } from 'lucide-angular';

describe('ModaleConfirmationEnvoi', () => {
  let component: ModaleConfirmationEnvoi;
  let fixture: ComponentFixture<ModaleConfirmationEnvoi>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [ModaleConfirmationEnvoi, LucideAngularModule.pick({ X, Send })],
      providers: [
        { provide: MatDialogRef, useValue: { close: () => {} } },
        { provide: MAT_DIALOG_DATA, useValue: { courriel: 'test@mail.com' } },
        provideHttpClient(),
        provideHttpClientTesting(),
      ],
    }).compileComponents();

    fixture = TestBed.createComponent(ModaleConfirmationEnvoi);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
