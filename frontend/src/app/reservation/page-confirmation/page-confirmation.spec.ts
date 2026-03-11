import { ComponentFixture, TestBed } from '@angular/core/testing';

import { PageConfirmation } from './page-confirmation';
import { ActivatedRoute, RouterLink } from '@angular/router';
import { ReservationConfirmation } from '../reservation-confirmation/reservation-confirmation';
import { RouterTestingModule } from '@angular/router/testing';
import { HttpClientTestingModule } from '@angular/common/http/testing';

describe('PageConfirmation', () => {
  let component: PageConfirmation;
  let fixture: ComponentFixture<PageConfirmation>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      //Modules
      imports: [
        ReservationConfirmation,
        RouterTestingModule,
        HttpClientTestingModule,
      ],
      //Services and Mocks
      providers: [
        {
          provide: ActivatedRoute,
          useValue: {
            snapshot: {
              paramMap: {
                get: (key: string) => '1',
              },
            },
          },
        },
      ],
    }).compileComponents();

    fixture = TestBed.createComponent(PageConfirmation);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
