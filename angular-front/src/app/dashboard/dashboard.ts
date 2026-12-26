import { Component, computed, DestroyRef, inject, OnInit, signal } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { DatePipe, DecimalPipe } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { interval, startWith, switchMap } from 'rxjs';
import { CreditService } from '../services/credit.service';
import { AnalyticsService } from '../services/analytics.service';
import { CreditStats } from '../model/credit.model';
import { AccountStats } from '../model/analytics.model';

@Component({
  selector: 'app-dashboard',
  imports: [FormsModule, DecimalPipe, DatePipe],
  templateUrl: './dashboard.html',
  styleUrl: './dashboard.css'
})
export class Dashboard implements OnInit {
  private readonly creditService = inject(CreditService);
  private readonly analyticsService = inject(AnalyticsService);
  private readonly destroyRef = inject(DestroyRef);

  from = '';
  to = '';

  protected readonly stats = signal<CreditStats | null>(null);
  protected readonly error = signal<string | null>(null);

  // Statistiques Kafka Streams
  protected readonly operationsStats = signal<AccountStats[]>([]);
  protected readonly operationsError = signal<string | null>(null);
  protected readonly lastUpdate = signal<Date | null>(null);

  protected readonly totals = computed(() => {
    const rows = this.operationsStats();
    return {
      count: rows.reduce((sum, row) => sum + row.count, 0),
      debit: rows.reduce((sum, row) => sum + row.totalDebit, 0),
      credit: rows.reduce((sum, row) => sum + row.totalCredit, 0)
    };
  });

  ngOnInit() {
    this.loadStats();
    this.startOperationsRefresh();
  }

  loadStats() {
    this.error.set(null);
    this.creditService.getStats(this.from, this.to).subscribe({
      next: data => this.stats.set(data),
      error: err => this.error.set(err.error?.message ?? err.message)
    });
  }

  reset() {
    this.from = '';
    this.to = '';
    this.loadStats();
  }

  // Interroge analytics-service toutes les 3 secondes, tant que la page est ouverte
  private startOperationsRefresh() {
    interval(3000).pipe(
      startWith(0),
      switchMap(() => this.analyticsService.getOperationsStats(60)),
      takeUntilDestroyed(this.destroyRef)
    ).subscribe({
      next: data => {
        this.operationsStats.set(data);
        this.operationsError.set(null);
        this.lastUpdate.set(new Date());
      },
      error: err => this.operationsError.set(err.error?.message ?? err.message)
    });
  }

  formatDelay(minutes: number | null): string {
    if (minutes === null) {
      return '-';
    }
    if (minutes < 60) {
      return `${Math.round(minutes)} min`;
    }
    const hours = Math.floor(minutes / 60);
    if (hours < 24) {
      return `${hours} h ${Math.round(minutes % 60)} min`;
    }
    return `${Math.floor(hours / 24)} j ${hours % 24} h`;
  }
}
