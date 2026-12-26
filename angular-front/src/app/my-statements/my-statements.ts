import { Component, inject, OnInit, signal } from '@angular/core';
import { DatePipe, DecimalPipe } from '@angular/common';
import { StatementService } from '../services/statement.service';
import { Statement } from '../model/statement.model';

@Component({
  selector: 'app-my-statements',
  imports: [DecimalPipe, DatePipe],
  templateUrl: './my-statements.html',
  styleUrl: './my-statements.css'
})
export class MyStatements implements OnInit {
  private readonly statementService = inject(StatementService);
  private errorTimer?: ReturnType<typeof setTimeout>;

  protected readonly statements = signal<Statement[]>([]);
  protected readonly selected = signal<Statement | null>(null);
  protected readonly error = signal<string | null>(null);

  ngOnInit() {
    this.loadStatements();
  }

  loadStatements() {
    this.statementService.getMine().subscribe({
      next: data => this.statements.set(data),
      error: err => this.showError(err.error?.message ?? err.message)
    });
  }

  select(statement: Statement) {
    this.selected.set(this.selected()?.id === statement.id ? null : statement);
  }

  download(statement: Statement) {
    this.statementService.downloadPdf(statement.id).subscribe({
      next: blob => {
        const url = window.URL.createObjectURL(blob);
        const link = document.createElement('a');
        link.href = url;
        link.download = `releve-${statement.accountId}-${statement.month}.pdf`;
        link.click();
        window.URL.revokeObjectURL(url);
      },
      error: err => this.showError(err.error?.message ?? err.message)
    });
  }

  private showError(text: string) {
    this.error.set(text);
    clearTimeout(this.errorTimer);
    this.errorTimer = setTimeout(() => this.error.set(null), 5000);
  }
}
