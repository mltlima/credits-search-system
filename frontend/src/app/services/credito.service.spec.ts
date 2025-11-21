import { TestBed } from '@angular/core/testing';
import {
  HttpClientTestingModule,
  HttpTestingController,
} from '@angular/common/http/testing';

import { CreditoService } from './credito.service';
import { Credito } from '../models/credito';

describe('CreditoService', () => {
  let service: CreditoService;
  let httpMock: HttpTestingController;

  beforeEach(() => {
    TestBed.configureTestingModule({
      imports: [HttpClientTestingModule],
    });
    service = TestBed.inject(CreditoService);
    httpMock = TestBed.inject(HttpTestingController);
  });

  afterEach(() => {
    httpMock.verify();
  });

  it('deve buscar créditos por NFS-e', () => {
    const resposta: Credito[] = [
      {
        numeroCredito: '123',
        numeroNfse: '789',
        dataConstituicao: '2024-02-25',
        valorIssqn: 100,
        tipoCredito: 'ISSQN',
        simplesNacional: 'Sim',
        aliquota: 5,
        valorFaturado: 1000,
        valorDeducao: 0,
        baseCalculo: 1000,
      },
    ];

    service.buscarPorNfse('789').subscribe((dados) => {
      expect(dados).toEqual(resposta);
    });

    const req = httpMock.expectOne('/api/creditos/consulta');
    expect(req.request.method).toBe('POST');
    expect(req.request.body).toEqual({ numeroNfse: '789' });
    req.flush(resposta);
  });

  it('deve buscar crédito pelo número', () => {
    const resposta: Credito = {
      numeroCredito: '123',
      numeroNfse: '789',
      dataConstituicao: '2024-02-25',
      valorIssqn: 100,
      tipoCredito: 'ISSQN',
      simplesNacional: 'Sim',
      aliquota: 5,
      valorFaturado: 1000,
      valorDeducao: 0,
      baseCalculo: 1000,
    };

    service.buscarPorNumeroCredito('123').subscribe((dado) => {
      expect(dado).toEqual(resposta);
    });

    const req = httpMock.expectOne('/api/creditos/credito/123');
    expect(req.request.method).toBe('GET');
    req.flush(resposta);
  });
});
