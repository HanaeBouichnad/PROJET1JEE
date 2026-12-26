import { ActivatedRouteSnapshot, CanActivateFn, RouterStateSnapshot, UrlTree } from '@angular/router';
import { AuthGuardData, createAuthGuard } from 'keycloak-angular';

const isAccessAllowed = async (
  route: ActivatedRouteSnapshot,
  _: RouterStateSnapshot,
  authData: AuthGuardData
): Promise<boolean | UrlTree> => {
  const { authenticated, grantedRoles } = authData;
  const requiredRole = route.data['role'];
  if (!authenticated) {
    return false;
  }
  if (!requiredRole) {
    return true;
  }
  return grantedRoles.realmRoles.includes(requiredRole);
};

export const authGuard = createAuthGuard<CanActivateFn>(isAccessAllowed);
