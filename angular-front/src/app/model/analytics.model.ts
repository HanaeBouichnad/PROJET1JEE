export interface AccountStats {
  accountId: string;
  windowStart: number;
  windowEnd: number;
  count: number;
  totalDebit: number;
  totalCredit: number;
}
