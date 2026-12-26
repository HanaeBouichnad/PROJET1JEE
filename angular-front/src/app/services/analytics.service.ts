import { inject, Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { AccountStats } from '../model/analytics.model';

@Injectable({ providedIn: 'root' })
export class AnalyticsService {
  private readonly http = inject(HttpClient);
  private readonly baseUrl = 'http://localhost:8888/ANALYTICS-SERVICE/analytics';

  getOperationsStats(minutes: number): Observable<AccountStats[]> {
    return this.http.get<AccountStats[]>(`${this.baseUrl}/operations`, { params: { minutes } });
  }
}
