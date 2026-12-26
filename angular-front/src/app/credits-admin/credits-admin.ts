import { Component, computed, inject, OnInit, signal } from '@angular/core';
import { DatePipe, DecimalPipe } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { CreditService } from '../services/credit.service';
import { CreditResponse, CreditStatus } from '../model/credit.model';

@Component({
  selector: 'app-credits-admin',
  imports: [FormsModule, DecimalPipe, DatePipe],
  templateUrl: './credits-admin.html',
  styleUrl: './credits-admin.css'
})
export class CreditsAdmin implements OnInit {
  private readonly creditService = inject(CreditService);
  private messageTimer?: ReturnType<typeof setTimeout>;
  private errorTimer?: ReturnType<typeof setTimeout>;

  reason = '';

  protected readonly credits = signal<CreditResponse[]>([]);
  protected readonly statusFilter = signal<CreditStatus | 'ALL'>('ALL');
  protected readonly selected = signal<CreditResponse | null>(null);
  protected readonly sending = signal(false);
  protected readonly message = signal<string | null>(null);
  protected readonly error = signal<string | null>(null);

  protected readonly filteredCredits = computed(() => {
    const filter = this.statusFilter();
    return filter === 'ALL' ? this.credits() : this.credits().filter(c => c.status === filter);
  });

  ngOnInit() {
    this.loadCredits();
  }

  loadCredits() {
    this.creditService.getAllCredits().subscribe({
      next: data => this.credits.set(data),
      error: err => this.showError(err.error?.message ?? err.message)
    });
  }

  setFilter(value: string) {
    this.statusFilter.set(value as CreditStatus | 'ALL');
  }

  select(credit: CreditResponse) {
    this.selected.set(credit);
    this.reason = '';
    this.message.set(null);
    this.error.set(null);
  }

  closePanel() {
    this.selected.set(null);
    this.error.set(null);
  }

  decide(accept: boolean) {
    const credit = this.selected();
    if (!credit) {
      return;
    }
    if (!this.reason.trim()) {
      this.showError('Le motif est obligatoire');
      return;
    }
    this.sending.set(true);
    const request = accept
      ? this.creditService.acceptCredit(credit.reference, this.reason)
      : this.creditService.rejectCredit(credit.reference, this.reason);
    request.subscribe({
      next: result => {
        this.selected.set(null);
        this.sending.set(false);
        this.error.set(null);
        this.showMessage(`Demande ${result.reference} ${accept ? 'acceptée' : 'refusée'}`);
        this.loadCredits();
      },
      error: err => {
        this.sending.set(false);
        this.showError(err.error?.message ?? err.message);
      }
    });
  }

  // Les messages disparaissent apres 5 secondes
  private showMessage(text: string) {
    this.message.set(text);
    clearTimeout(this.messageTimer);
    this.messageTimer = setTimeout(() => this.message.set(null), 5000);
  }

  private showError(text: string) {
    this.error.set(text);
    clearTimeout(this.errorTimer);
    this.errorTimer = setTimeout(() => this.error.set(null), 5000);
  }

  statusLabel(status: CreditStatus): string {
    return { PENDING: 'En attente', ACCEPTED: 'Acceptée', REJECTED: 'Refusée' }[status];
  }

  statusClass(status: CreditStatus): string {
    return { PENDING: 'bg-warning text-dark', ACCEPTED: 'bg-success', REJECTED: 'bg-danger' }[status];
  }
}
