import { ComponentFixture, TestBed } from '@angular/core/testing';

import { PageDetailsTrajetComponent } from './page-details-trajet-component';

describe('PageDetailsTrajetComponent', () => {
  let component: PageDetailsTrajetComponent;
  let fixture: ComponentFixture<PageDetailsTrajetComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [PageDetailsTrajetComponent]
    })
      .compileComponents();

    fixture = TestBed.createComponent(PageDetailsTrajetComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
