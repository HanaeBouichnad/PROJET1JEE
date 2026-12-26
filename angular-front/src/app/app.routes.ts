import { Routes } from '@angular/router';
import { Accounts } from './accounts/accounts';
import { Customers } from './customers/customers';
import { BotUi } from './bot-ui/bot-ui';
import { MyCredits } from './my-credits/my-credits';
import { authGuard } from './guards/auth.guard';
import { homeGuard } from './guards/home.guard';
import { CreditsAdmin } from './credits-admin/credits-admin';
import { Dashboard } from './dashboard/dashboard';
import { MyStatements } from './my-statements/my-statements';
import { StatementsAdmin } from './statements-admin/statements-admin';

export const routes: Routes = [
  { path: "", canActivate: [homeGuard], children: [] },
  { path: "my-credits", component: MyCredits, canActivate: [authGuard], data: { role: 'CLIENT' } },
  { path: "my-statements", component: MyStatements, canActivate: [authGuard], data: { role: 'CLIENT' } },
  { path: "accounts", component: Accounts, canActivate: [authGuard], data: { role: 'CONSEILLER' } },
  { path: "customers", component: Customers, canActivate: [authGuard], data: { role: 'CONSEILLER' } },
  { path: "credits", component: CreditsAdmin, canActivate: [authGuard], data: { role: 'CONSEILLER' } },
  { path: "statements", component: StatementsAdmin, canActivate: [authGuard], data: { role: 'CONSEILLER' } },
  { path: "dashboard", component: Dashboard, canActivate: [authGuard], data: { role: 'CONSEILLER' } },
  { path: "bot", component: BotUi, canActivate: [authGuard], data: { role: 'CONSEILLER' } }
];
