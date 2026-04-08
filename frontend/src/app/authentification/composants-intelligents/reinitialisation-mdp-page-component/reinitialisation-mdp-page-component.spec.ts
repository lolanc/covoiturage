import { ComponentFixture, TestBed } from '@angular/core/testing';
import { provideHttpClient } from '@angular/common/http';
import { provideHttpClientTesting } from '@angular/common/http/testing';
import { provideRouter } from '@angular/router';

import { ReinitialisationMdpPageComponent } from './reinitialisation-mdp-page-component';
import { LucideAngularModule, Lock } from 'lucide-angular';

describe('ReinitialisationMdpPageComponent', () => {
  let component: ReinitialisationMdpPageComponent;
  let fixture: ComponentFixture<ReinitialisationMdpPageComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [
        ReinitialisationMdpPageComponent,
        LucideAngularModule.pick({ Lock }),
      ],
      providers: [
        provideHttpClient(),
        provideHttpClientTesting(),
        provideRouter([]),
      ],
    }).compileComponents();

    fixture = TestBed.createComponent(ReinitialisationMdpPageComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
