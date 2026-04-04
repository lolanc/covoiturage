import { ComponentFixture, TestBed } from '@angular/core/testing';
import { provideHttpClient } from '@angular/common/http';
import { provideHttpClientTesting } from '@angular/common/http/testing';

import { MdpOubliePageComponent } from './mdp-oublie-page-component';
import { LucideAngularModule, Mail } from 'lucide-angular';

describe('MdpOubliePageComponent', () => {
  let component: MdpOubliePageComponent;
  let fixture: ComponentFixture<MdpOubliePageComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [MdpOubliePageComponent, LucideAngularModule.pick({ Mail })],
      providers: [provideHttpClient(), provideHttpClientTesting()],
    }).compileComponents();

    fixture = TestBed.createComponent(MdpOubliePageComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
