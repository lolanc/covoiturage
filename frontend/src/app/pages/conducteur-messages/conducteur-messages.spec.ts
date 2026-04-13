

import { ComponentFixture, TestBed } from '@angular/core/testing';
import { provideHttpClientTesting } from '@angular/common/http/testing';
import { ConducteurMessagesComponent } from './conducteur-messages';
import { ReservationService } from '../../reservation/service/reservation-service';
import { MessageService } from '../../messagerie/service/message-service';
import { AuthentificationService } from '../../authentification/services/authentification.service';
import { MessageNotificationService } from '../../messagerie/service/message-notification-service';
import { provideHttpClient } from '@angular/common/http';



describe('ConducteurMessagesComponent', () => {
  let component: ConducteurMessagesComponent;
  let fixture: ComponentFixture<ConducteurMessagesComponent>;



  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [ConducteurMessagesComponent],
      providers: [
        ReservationService,
        MessageService,
        AuthentificationService,
        MessageNotificationService,
        provideHttpClientTesting(),
        provideHttpClient(),
      ],
    }).compileComponents();



    fixture = TestBed.createComponent(ConducteurMessagesComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
