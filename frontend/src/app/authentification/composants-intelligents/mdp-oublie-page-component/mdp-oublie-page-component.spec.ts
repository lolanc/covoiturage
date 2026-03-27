import { ComponentFixture, TestBed } from '@angular/core/testing';

import { MdpOubliePageComponent } from './mdp-oublie-page-component';

describe('MdpOubliePageComponent', () => {
  let component: MdpOubliePageComponent;
  let fixture: ComponentFixture<MdpOubliePageComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [MdpOubliePageComponent]
    })
    .compileComponents();

    fixture = TestBed.createComponent(MdpOubliePageComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
