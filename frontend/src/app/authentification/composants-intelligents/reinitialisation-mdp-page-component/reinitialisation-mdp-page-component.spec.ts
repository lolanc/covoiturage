import { ComponentFixture, TestBed } from '@angular/core/testing';

import { ReinitialisationMdpPageComponent } from './reinitialisation-mdp-page-component';

describe('ReinitialisationMdpPageComponent', () => {
  let component: ReinitialisationMdpPageComponent;
  let fixture: ComponentFixture<ReinitialisationMdpPageComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [ReinitialisationMdpPageComponent]
    })
    .compileComponents();

    fixture = TestBed.createComponent(ReinitialisationMdpPageComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
