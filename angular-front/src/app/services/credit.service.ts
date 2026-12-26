import { inject, Injectable } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';
import { CreditRequest, CreditResponse, CreditStats, LinkCode, TelegramStatus } from '../model/credit.model';

@Injectable({ providedIn: 'root' })
export class CreditService {
  private readonly http = inject(HttpClient);
  private readonly baseUrl = 'http://localhost:8888/CREDIT-SERVICE/credits';
  private readonly telegramUrl = 'http://localhost:8888/CREDIT-SERVICE/telegram';

  addCredit(request: CreditRequest): Observable<CreditResponse> {
    return this.http.post<CreditResponse>(this.baseUrl, request);
  }

  getMyCredits(): Observable<CreditResponse[]> {
    return this.http.get<CreditResponse[]>(`${this.baseUrl}/mine`);
  }

  getAllCredits(): Observable<CreditResponse[]> {
    return this.http.get<CreditResponse[]>(this.baseUrl);
  }

  getStats(from?: string, to?: string): Observable<CreditStats> {
    let params = new HttpParams();
    if (from) {
      params = params.set('from', from);
    }
    if (to) {
      params = params.set('to', to);
    }
    return this.http.get<CreditStats>(`${this.baseUrl}/stats`, { params });
  }

  acceptCredit(reference: string, reason: string): Observable<CreditResponse> {
    return this.http.put<CreditResponse>(`${this.baseUrl}/${reference}/accept`, { reason });
  }

  rejectCredit(reference: string, reason: string): Observable<CreditResponse> {
    return this.http.put<CreditResponse>(`${this.baseUrl}/${reference}/reject`, { reason });
  }

  generateTelegramCode(): Observable<LinkCode> {
    return this.http.post<LinkCode>(`${this.telegramUrl}/link-code`, {});
  }

  getTelegramStatus(): Observable<TelegramStatus> {
    return this.http.get<TelegramStatus>(`${this.telegramUrl}/status`);
  }
}
