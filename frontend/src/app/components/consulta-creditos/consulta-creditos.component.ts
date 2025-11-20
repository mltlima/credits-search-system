import { Component } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';

import { MatToolbarModule } from '@angular/material/toolbar';
import { MatIconModule } from '@angular/material/icon';
import { MatProgressBarModule } from '@angular/material/progress-bar';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatButtonModule } from '@angular/material/button';
import { MatTableModule } from '@angular/material/table';
import { MatSelectModule } from '@angular/material/select';
import { MatCardModule } from '@angular/material/card';
import { MatSnackBar, MatSnackBarModule } from '@angular/material/snack-bar';

import { Credito } from '../../models/credito';
import { CreditoService } from '../../services/credito.service';

@Component({
  selector: 'app-consulta-creditos',
  standalone: true,
  imports: [
    CommonModule,
    FormsModule,
    MatToolbarModule,
    MatIconModule,
    MatProgressBarModule,
    MatFormFieldModule,
    MatInputModule,
    MatButtonModule,
    MatTableModule,
    MatSelectModule,
    MatCardModule,
    MatSnackBarModule,
  ],
  templateUrl: './consulta-creditos.component.html',
  styleUrl: './consulta-creditos.component.scss',
})
export class ConsultaCreditosComponent {
  tipoBusca: string = 'nfse';
  valorBusca: string = '';
  creditos: Credito[] = [];
  isLoading: boolean = false;

  displayedColumns: string[] = [
    'numeroCredito',
    'numeroNfse',
    'tipoCredito',
    'valorIssqn',
    'simplesNacional',
    'dataConstituicao',
  ];

  constructor(private service: CreditoService, private snackBar: MatSnackBar) {}

  pesquisar() {
    if (!this.valorBusca) return;

    this.creditos = [];
    this.isLoading = true;

    setTimeout(() => {
      if (this.tipoBusca === 'nfse') {
        this.buscarPorNfse();
      } else {
        this.buscarPorCredito();
      }
    }, 500);
  }

  private buscarPorNfse() {
    this.service.buscarPorNfse(this.valorBusca).subscribe({
      next: (dados: Credito[]) => {
        this.creditos = dados;
        this.verificarResultados();
        this.isLoading = false;
      },
      error: (erro: any) => {
        this.tratarErro(erro);
        this.isLoading = false;
      },
    });
  }

  private buscarPorCredito() {
    this.service.buscarPorNumeroCredito(this.valorBusca).subscribe({
      next: (dado: Credito) => {
        this.creditos = [dado];
        this.verificarResultados();
        this.isLoading = false;
      },
      error: (erro: any) => {
        this.tratarErro(erro);
        this.isLoading = false;
      },
    });
  }

  private verificarResultados() {
    if (this.creditos.length === 0) {
      this.snackBar.open('Nenhum registro encontrado.', 'Fechar', {
        duration: 3000,
      });
    }
  }

  private tratarErro(erro: any) {
    console.error(erro);
    this.snackBar.open(
      'Erro ao buscar dados. Verifique o número digitado.',
      'Fechar',
      { duration: 3000 }
    );
  }
}
