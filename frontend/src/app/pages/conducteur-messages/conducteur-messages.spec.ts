import { ComponentFixture, TestBed } from '@angular/core/testing';

import { ConducteurMessages } from './conducteur-messages';

describe('ConducteurMessages', () => {
  let component: ConducteurMessages;
  let fixture: ComponentFixture<ConducteurMessages>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [ConducteurMessages]
    })
      .compileComponents();

    fixture = TestBed.createComponent(ConducteurMessages);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
