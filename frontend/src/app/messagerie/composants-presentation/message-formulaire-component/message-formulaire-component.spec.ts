import { ComponentFixture, TestBed } from '@angular/core/testing';

import { MessageFormulaireComponent } from './message-formulaire-component';

describe('MessageFormulaireComponent', () => {
  let component: MessageFormulaireComponent;
  let fixture: ComponentFixture<MessageFormulaireComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [MessageFormulaireComponent]
    })
    .compileComponents();

    fixture = TestBed.createComponent(MessageFormulaireComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
