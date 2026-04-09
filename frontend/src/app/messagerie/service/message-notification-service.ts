import { Injectable } from '@angular/core';
import { BehaviorSubject } from 'rxjs';

@Injectable({
  providedIn: 'root',
})
export class MessageNotificationService {
  private readonly unreadMessagesSubject = new BehaviorSubject<number>(0);

  unreadMessages$ = this.unreadMessagesSubject.asObservable();

  setUnreadMessagesCount(count: number): void {
    this.unreadMessagesSubject.next(count);
  }

  resetUnreadMessagesCount(): void {
    this.unreadMessagesSubject.next(0);
  }
}