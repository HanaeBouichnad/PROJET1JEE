import { inject, Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { Statement } from '../model/statement.model';

@Injectable({ providedIn: 'root' })
export class StatementService {
  private readonly http = inject(HttpClient);
  private readonly baseUrl = 'http://localhost:8888/STATEMENT-SERVICE/statements';

  getMine(): Observable<Statement[]> {
    return this.http.get<Statement[]>(`${this.baseUrl}/mine`);
  }

  getAll(): Observable<Statement[]> {
    return this.http.get<Statement[]>(this.baseUrl);
  }

  getById(id: number): Observable<Statement> {
    return this.http.get<Statement>(`${this.baseUrl}/${id}`);
  }

  generate(month: string): Observable<void> {
    return this.http.post<void>(`${this.baseUrl}/generate?month=${month}`, {});
  }

  downloadPdf(id: number): Observable<Blob> {
    return this.http.get(`${this.baseUrl}/${id}/pdf`, { responseType: 'blob' });
  }
}
