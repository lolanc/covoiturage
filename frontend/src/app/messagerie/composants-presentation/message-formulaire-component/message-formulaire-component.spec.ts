import { ComponentFixture, TestBed } from '@angular/core/testing';

import { MessageFormulaireComponent } from './message-formulaire-component';
import { provideHttpClient } from '@angular/common/http';
import { provideHttpClientTesting } from '@angular/common/http/testing';

describe('MessageFormulaireComponent', () => {
  let component: MessageFormulaireComponent;
  let fixture: ComponentFixture<MessageFormulaireComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [MessageFormulaireComponent],
      providers: [provideHttpClient(), provideHttpClientTesting()],
    }).compileComponents();

    fixture = TestBed.createComponent(MessageFormulaireComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
