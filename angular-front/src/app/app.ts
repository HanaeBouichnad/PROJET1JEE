import { Component, inject, signal } from '@angular/core';
import { RouterLink, RouterLinkActive, RouterOutlet } from '@angular/router';
import Keycloak from 'keycloak-js';

@Component({
  selector: 'app-root',
  imports: [RouterOutlet, RouterLink, RouterLinkActive],
  templateUrl: './app.html',
  styleUrl: './app.css'
})
export class App {
  private readonly keycloak = inject(Keycloak);

  protected readonly title = signal('angular-front');
  protected readonly username = signal<string>(this.keycloak.tokenParsed?.['preferred_username'] ?? '');
  protected readonly isClient = signal(this.keycloak.hasRealmRole('CLIENT'));
  protected readonly isConseiller = signal(this.keycloak.hasRealmRole('CONSEILLER'));

  logout() {
    this.keycloak.logout({ redirectUri: window.location.origin });
  }
}
