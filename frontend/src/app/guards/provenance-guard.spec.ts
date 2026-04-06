import { TestBed } from '@angular/core/testing';
import { CanActivateFn } from '@angular/router';

import { provenanceGuard } from './provenance-guard';

describe('provenanceGuard', () => {
  const executeGuard: CanActivateFn = (...guardParameters) => 
      TestBed.runInInjectionContext(() => provenanceGuard(...guardParameters));

  beforeEach(() => {
    TestBed.configureTestingModule({});
  });

  it('should be created', () => {
    expect(executeGuard).toBeTruthy();
  });
});
