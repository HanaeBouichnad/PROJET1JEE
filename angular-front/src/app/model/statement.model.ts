export type OperationType = 'DEBIT' | 'CREDIT';

export interface StatementLine {
  operationId: number;
  type: OperationType;
  amount: number;
  operationDate: string;
}

export interface Statement {
  id: number;
  accountId: string;
  customerId: number;
  username: string | null;
  month: string;
  openingBalance: number;
  closingBalance: number;
  totalDebit: number;
  totalCredit: number;
  generatedAt: string;
  lines: StatementLine[];
}
