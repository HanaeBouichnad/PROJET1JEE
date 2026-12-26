import { Component, inject, OnInit, signal } from '@angular/core';
import { DatePipe, DecimalPipe } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { CreditService } from '../services/credit.service';
import { CreditResponse, CreditStatus, LinkCode } from '../model/credit.model';

@Component({
  selector: 'app-my-credits',
  imports: [FormsModule, DecimalPipe, DatePipe],
  templateUrl: './my-credits.html',
  styleUrl: './my-credits.css'
})
export class MyCredits implements OnInit {
  private readonly creditService = inject(CreditService);
  protected readonly telegramLinked = signal(false);
  protected readonly linkCode = signal<LinkCode | null>(null);

  amount: number | null = null;
  durationMonths: number | null = null;
  private messageTimer?: ReturnType<typeof setTimeout>;

  protected readonly credits = signal<CreditResponse[]>([]);
  protected readonly confirming = signal(false);
  protected readonly sending = signal(false);
  protected readonly lastReference = signal<string | null>(null);
  protected readonly error = signal<string | null>(null);

  ngOnInit() {
    this.loadCredits();
    this.loadTelegramStatus();
  }

  loadCredits() {
    this.creditService.getMyCredits().subscribe({
      next: data => this.credits.set(data),
      error: err => this.error.set(err.error?.message ?? err.message)
    });
  }

  loadTelegramStatus() {
    this.creditService.getTelegramStatus().subscribe({
      next: status => {
        this.telegramLinked.set(status.linked);
        if (status.linked) {
          this.linkCode.set(null);
        }
      }
    });
  }

  generateTelegramCode() {
    this.creditService.generateTelegramCode().subscribe({
      next: code => this.linkCode.set(code),
      error: err => this.error.set(err.error?.message ?? err.message)
    });
  }

  // Etape 1 : afficher le recapitulatif
  prepare() {
    this.error.set(null);
    this.lastReference.set(null);
    if (!this.amount || this.amount <= 0 || !this.durationMonths || this.durationMonths <= 0) {
      this.error.set('Le montant et la durée doivent être positifs');
      return;
    }
    this.confirming.set(true);
  }

  // Etape 2 : le client confirme, la demande est envoyee
  confirm() {
    this.sending.set(true);
    this.creditService.addCredit({ amount: this.amount!, durationMonths: this.durationMonths! }).subscribe({
      next: credit => {
        this.lastReference.set(credit.reference);
        this.confirming.set(false);
        this.sending.set(false);
        this.amount = null;
        this.durationMonths = null;
        this.loadCredits();
        clearTimeout(this.messageTimer);
        this.messageTimer = setTimeout(() => this.lastReference.set(null), 5000);
      },
      error: err => {
        this.error.set(err.error?.message ?? err.message);
        this.sending.set(false);
      }
    });
  }

  cancel() {
    this.confirming.set(false);
  }

  statusLabel(status: CreditStatus): string {
    return { PENDING: 'En attente', ACCEPTED: 'Acceptée', REJECTED: 'Refusée' }[status];
  }

  statusClass(status: CreditStatus): string {
    return { PENDING: 'bg-warning text-dark', ACCEPTED: 'bg-success', REJECTED: 'bg-danger' }[status];
  }
}
