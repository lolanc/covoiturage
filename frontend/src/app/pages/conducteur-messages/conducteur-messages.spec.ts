import { ComponentFixture, TestBed } from '@angular/core/testing';

import { ConducteurMessagesComponent } from './conducteur-messages';

describe('ConducteurMessagesComponent', () => {
  let component: ConducteurMessagesComponent;
  let fixture: ComponentFixture<ConducteurMessagesComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [ConducteurMessagesComponent]
    })
      .compileComponents();

    fixture = TestBed.createComponent(ConducteurMessagesComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
