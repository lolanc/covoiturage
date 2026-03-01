import { ComponentFixture, TestBed } from '@angular/core/testing';

import { PageConfirmation } from './page-confirmation';

describe('PageConfirmation', () => {
  let component: PageConfirmation;
  let fixture: ComponentFixture<PageConfirmation>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [PageConfirmation]
    })
    .compileComponents();

    fixture = TestBed.createComponent(PageConfirmation);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
