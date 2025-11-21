import {
  ComponentFixture,
  TestBed,
  fakeAsync,
  tick,
} from '@angular/core/testing';
import { NoopAnimationsModule } from '@angular/platform-browser/animations';
import { of } from 'rxjs';
import { MatSnackBar } from '@angular/material/snack-bar';

import { ConsultaCreditosComponent } from './consulta-creditos.component';
import { CreditoService } from '../../services/credito.service';
import { Credito } from '../../models/credito';

describe('ConsultaCreditosComponent', () => {
  let component: ConsultaCreditosComponent;
  let fixture: ComponentFixture<ConsultaCreditosComponent>;
  let serviceSpy: jasmine.SpyObj<CreditoService>;
  let snackBarSpy: jasmine.SpyObj<MatSnackBar>;
  let consoleErrorSpy: jasmine.Spy;

  const mockCredito: Credito = {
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

  beforeEach(async () => {
    serviceSpy = jasmine.createSpyObj('CreditoService', [
      'buscarPorNfse',
      'buscarPorNumeroCredito',
    ]);

    snackBarSpy = jasmine.createSpyObj('MatSnackBar', ['open']);

    await TestBed.configureTestingModule({
      imports: [ConsultaCreditosComponent, NoopAnimationsModule],
      providers: [
        { provide: CreditoService, useValue: serviceSpy },
        { provide: MatSnackBar, useValue: snackBarSpy },
      ],
    }).compileComponents();

    fixture = TestBed.createComponent(ConsultaCreditosComponent);
    component = fixture.componentInstance;
    component['snackBar'] = snackBarSpy;
    consoleErrorSpy = spyOn(console, 'error');
  });

  it('deve buscar por NFS-e e preencher a tabela', fakeAsync(() => {
    serviceSpy.buscarPorNfse.and.returnValue(of([mockCredito]));

    component.tipoBusca = 'nfse';
    component.valorBusca = '789';

    component.pesquisar();
    tick(500);

    expect(serviceSpy.buscarPorNfse).toHaveBeenCalledWith('789');
    expect(component.creditos.length).toBe(1);
    expect(component.creditos[0].numeroCredito).toBe('123');
  }));

  it('deve exibir snackbar ao tratar erro', () => {
    component['tratarErro'](new Error('not found'));

    expect(consoleErrorSpy).toHaveBeenCalled();

    expect(snackBarSpy.open).toHaveBeenCalledWith(
      'Erro ao buscar dados. Verifique o número digitado.',
      'Fechar',
      { duration: 3000 }
    );
  });
});
