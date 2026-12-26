import { inject } from '@angular/core';
import { CanActivateFn, Router } from '@angular/router';
import Keycloak from 'keycloak-js';

export const homeGuard: CanActivateFn = () => {
  const keycloak = inject(Keycloak);
  const router = inject(Router);
  return router.parseUrl(keycloak.hasRealmRole('CONSEILLER') ? '/credits' : '/my-credits');
};
