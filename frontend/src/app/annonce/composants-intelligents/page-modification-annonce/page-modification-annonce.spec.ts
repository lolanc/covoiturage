import { ComponentFixture, TestBed } from '@angular/core/testing';

import { PageModificationAnnonce } from './page-modification-annonce';

describe('PageModificationAnnonce', () => {
  let component: PageModificationAnnonce;
  let fixture: ComponentFixture<PageModificationAnnonce>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [PageModificationAnnonce]
    })
    .compileComponents();

    fixture = TestBed.createComponent(PageModificationAnnonce);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
