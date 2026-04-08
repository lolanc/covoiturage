import { ComponentFixture, TestBed } from '@angular/core/testing';
import { provideRouter } from '@angular/router';
import { Car, Info, LucideAngularModule } from 'lucide-angular';

import { LienInvalideComponent } from './lien-invalide-component';

describe('LienInvalideComponent', () => {
  let component: LienInvalideComponent;
  let fixture: ComponentFixture<LienInvalideComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [LienInvalideComponent, LucideAngularModule.pick({ Car, Info })],
      providers: [provideRouter([])],
    }).compileComponents();

    fixture = TestBed.createComponent(LienInvalideComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
