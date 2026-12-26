export type CreditStatus = 'PENDING' | 'ACCEPTED' | 'REJECTED';
export type Channel = 'ANGULAR' | 'TELEGRAM';

export interface CreditRequest {
  amount: number;
  durationMonths: number;
}

export interface CreditResponse {
  reference: string;
  clientId: string;
  amount: number;
  durationMonths: number;
  status: CreditStatus;
  channel: Channel;
  decisionReason: string | null;
  createdAt: string;
  decidedAt: string | null;
}

export interface CreditStats {
  pending: number;
  accepted: number;
  rejected: number;
  averageDecisionMinutes: number | null;
}

export interface LinkCode {
  code: string;
  expiresAt: string;
}

export interface TelegramStatus {
  linked: boolean;
}
