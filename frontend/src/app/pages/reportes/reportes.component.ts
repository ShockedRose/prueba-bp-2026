import { CurrencyPipe, DatePipe } from "@angular/common";
import { Component, inject, OnInit } from "@angular/core";
import { FormBuilder, ReactiveFormsModule, Validators } from "@angular/forms";
import { Cliente, ReporteResponse } from "../../models";
import { ClientesService } from "../../services/clientes/clientes.service";
import { ReportesService } from "../../services/reportes/reportes.service";
import { downloadBase64Pdf } from "../../shared/crud-utils";

@Component({
  standalone: true,
  selector: "app-reportes",
  imports: [CurrencyPipe, DatePipe, ReactiveFormsModule],
  templateUrl: "./reportes.component.html",
  styleUrl: "./reportes.component.scss",
})
export class ReportesComponent implements OnInit {
  clientes: Cliente[] = [];
  report?: ReporteResponse;
  message = "";

  private readonly clientesService = inject(ClientesService);
  private readonly reportesService = inject(ReportesService);
  private readonly fb = inject(FormBuilder);

  readonly form = this.fb.nonNullable.group({
    clienteId: ["", Validators.required],
    fechaInicio: ["", Validators.required],
    fechaFin: ["", Validators.required],
  });

  ngOnInit(): void {
    this.clientesService
      .listClientes()
      .subscribe((clientes) => (this.clientes = clientes));
  }

  generate(): void {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }

    const value = this.form.getRawValue();
    this.reportesService
      .reporte(value.clienteId, value.fechaInicio, value.fechaFin)
      .subscribe({
        next: (report) => {
          this.report = report;
          this.message = "";
        },
        error: (error) =>
          (this.message = error.error?.message ?? "No se pudo generar reporte"),
      });
  }

  download(): void {
    if (this.report?.pdfBase64) {
      downloadBase64Pdf(this.report.pdfBase64, this.filename(this.report));
    }
  }

  private filename(report: ReporteResponse): string {
    const firstMovement = report.movimientos[0];
    return firstMovement
      ? `estado-cuenta-${firstMovement.numeroCuenta}-${firstMovement.tipo}.pdf`
      : "estado-cuenta.pdf";
  }
}
