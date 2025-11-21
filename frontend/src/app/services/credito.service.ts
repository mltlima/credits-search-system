import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { Credito } from '../models/credito';

@Injectable({
  providedIn: 'root',
})
export class CreditoService {
  private readonly API_URL = '/api/creditos';

  constructor(private http: HttpClient) {}

  buscarPorNfse(numeroNfse: string): Observable<Credito[]> {
    return this.http.post<Credito[]>(`${this.API_URL}/consulta`, {
      numeroNfse,
    });
  }

  buscarPorNumeroCredito(numeroCredito: string): Observable<Credito> {
    return this.http.get<Credito>(`${this.API_URL}/credito/${numeroCredito}`);
  }
}
