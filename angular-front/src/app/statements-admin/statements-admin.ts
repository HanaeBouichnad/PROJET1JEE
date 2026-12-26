import { Component, inject, OnInit, signal } from '@angular/core';
import { DatePipe, DecimalPipe } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { StatementService } from '../services/statement.service';
import { Statement } from '../model/statement.model';

@Component({
  selector: 'app-statements-admin',
  imports: [FormsModule, DecimalPipe, DatePipe],
  templateUrl: './statements-admin.html',
  styleUrl: './statements-admin.css'
})
export class StatementsAdmin implements OnInit {
  private readonly statementService = inject(StatementService);
  private messageTimer?: ReturnType<typeof setTimeout>;
  private errorTimer?: ReturnType<typeof setTimeout>;

  month = new Date().toISOString().substring(0, 7);

  protected readonly statements = signal<Statement[]>([]);
  protected readonly generating = signal(false);
  protected readonly message = signal<string | null>(null);
  protected readonly error = signal<string | null>(null);

  ngOnInit() {
    this.loadStatements();
  }

  loadStatements() {
    this.statementService.getAll().subscribe({
      next: data => this.statements.set(data),
      error: err => this.showError(err.error?.message ?? err.message)
    });
  }

  generate() {
    this.generating.set(true);
    this.statementService.generate(this.month).subscribe({
      next: () => {
        this.generating.set(false);
        this.showMessage(`Relevés générés pour ${this.month}`);
        this.loadStatements();
      },
      error: err => {
        this.generating.set(false);
        this.showError(err.error?.message ?? err.message);
      }
    });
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
}
