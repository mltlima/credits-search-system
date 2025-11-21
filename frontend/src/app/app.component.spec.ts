import { TestBed } from '@angular/core/testing';
import { NoopAnimationsModule } from '@angular/platform-browser/animations';
import { of } from 'rxjs';

import { AppComponent } from './app.component';
import { CreditoService } from './services/credito.service';

describe('AppComponent', () => {
  beforeEach(async () => {
    const serviceSpy = jasmine.createSpyObj('CreditoService', [
      'buscarPorNfse',
      'buscarPorNumeroCredito',
    ]);
    serviceSpy.buscarPorNfse.and.returnValue(of([]));
    serviceSpy.buscarPorNumeroCredito.and.returnValue(of());

    await TestBed.configureTestingModule({
      imports: [AppComponent, NoopAnimationsModule],
      providers: [{ provide: CreditoService, useValue: serviceSpy }],
    }).compileComponents();
  });

  it('should create the app', () => {
    const fixture = TestBed.createComponent(AppComponent);
    const app = fixture.componentInstance;
    expect(app).toBeTruthy();
  });

  it('should include consulta component', () => {
    const fixture = TestBed.createComponent(AppComponent);
    fixture.detectChanges();
    const compiled = fixture.nativeElement as HTMLElement;
    expect(compiled.querySelector('app-consulta-creditos')).toBeTruthy();
  });
});
