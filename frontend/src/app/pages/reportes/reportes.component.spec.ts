import { ComponentFixture, TestBed } from "@angular/core/testing";
import { of } from "rxjs";
import { Cliente, ReporteResponse } from "../../models";
import { ClientesService } from "../../services/clientes/clientes.service";
import { ReportesService } from "../../services/reportes/reportes.service";
import * as crudUtils from "../../shared/crud-utils";
import { ReportesComponent } from "./reportes.component";

describe("ReportesComponent", () => {
  let component: ReportesComponent;
  let fixture: ComponentFixture<ReportesComponent>;
  let clientesService: jest.Mocked<Pick<ClientesService, "listClientes">>;
  let reportesService: jest.Mocked<Pick<ReportesService, "reporte">>;
  const clienteId = "11111111-1111-1111-1111-111111111111";

  const cliente: Cliente = {
    clienteId,
    nombre: "Jose Lema",
    identificacion: "1234567890",
    direccion: "Otavalo sn",
    telefono: "098254785",
    contrasena: "secret",
    genero: "MASCULINO",
    estado: true,
  };

  const reporte: ReporteResponse = {
    clienteId,
    cliente: "Jose Lema",
    fechaInicio: "2026-04-01",
    fechaFin: "2026-04-30",
    totalCreditos: 100,
    totalDebitos: 50,
    pdfBase64: "JVBERi0x",
    movimientos: [
      {
        fecha: "2026-04-26T00:00:00",
        cliente: "Jose Lema",
        numeroCuenta: "478758",
        tipo: "AHORRO",
        saldoInicial: 2000,
        estado: true,
        movimiento: 100,
        saldoDisponible: 2100,
      },
    ],
  };

  beforeEach(async () => {
    clientesService = {
      listClientes: jest.fn().mockReturnValue(of([cliente])),
    };
    reportesService = {
      reporte: jest.fn().mockReturnValue(of(reporte)),
    };

    await TestBed.configureTestingModule({
      imports: [ReportesComponent],
      providers: [
        { provide: ClientesService, useValue: clientesService },
        { provide: ReportesService, useValue: reportesService },
      ],
    }).compileComponents();

    fixture = TestBed.createComponent(ReportesComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it("loads clientes on init", () => {
    expect(clientesService.listClientes).toHaveBeenCalledTimes(1);
    expect(component.clientes).toEqual([cliente]);
  });

  it("generates a report with the selected filters", () => {
    component.form.setValue({
      clienteId,
      fechaInicio: "2026-04-01",
      fechaFin: "2026-04-30",
    });

    component.generate();

    expect(reportesService.reporte).toHaveBeenCalledWith(
      clienteId,
      "2026-04-01",
      "2026-04-30",
    );
    expect(component.report).toEqual(reporte);
    expect(component.message).toBe("");
  });

  it("does not generate a report when the form is invalid", () => {
    component.form.reset({ clienteId: "", fechaInicio: "", fechaFin: "" });

    component.generate();

    expect(reportesService.reporte).not.toHaveBeenCalled();
  });

  it("downloads the report with account and type in the filename", () => {
    const downloadSpy = jest
      .spyOn(crudUtils, "downloadBase64Pdf")
      .mockImplementation();
    component.report = reporte;

    component.download();

    expect(downloadSpy).toHaveBeenCalledWith(
      "JVBERi0x",
      "estado-cuenta-478758-AHORRO.pdf",
    );
    downloadSpy.mockRestore();
  });
});
