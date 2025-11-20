import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { Credito } from '../models/credito';

@Injectable({
  providedIn: 'root',
})
export class CreditoService {
  private readonly API_URL = 'http://127.0.0.1:8080/api/creditos';

  constructor(private http: HttpClient) {}

  buscarPorNfse(numeroNfse: string): Observable<Credito[]> {
    return this.http.get<Credito[]>(`${this.API_URL}/${numeroNfse}`);
  }

  buscarPorNumeroCredito(numeroCredito: string): Observable<Credito> {
    return this.http.get<Credito>(`${this.API_URL}/credito/${numeroCredito}`);
  }
}
