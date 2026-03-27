import { ComponentFixture, TestBed } from '@angular/core/testing';

import { ModificationProfilPageComponent } from './modification-profil-page-component';

describe('ModificationProfilPageComponent', () => {
  let component: ModificationProfilPageComponent;
  let fixture: ComponentFixture<ModificationProfilPageComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [ModificationProfilPageComponent]
    })
    .compileComponents();

    fixture = TestBed.createComponent(ModificationProfilPageComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
