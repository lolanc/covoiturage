import { TestBed } from '@angular/core/testing';
import { CanActivateFn } from '@angular/router';

import { reinitialisationGuard } from './reinitialisation-guard';

describe('reinitialisationGuard', () => {
  const executeGuard: CanActivateFn = (...guardParameters) =>
    TestBed.runInInjectionContext(() =>
      reinitialisationGuard(...guardParameters),
    );

  beforeEach(() => {
    TestBed.configureTestingModule({});
  });

  it('should be created', () => {
    expect(executeGuard).toBeTruthy();
  });
});
