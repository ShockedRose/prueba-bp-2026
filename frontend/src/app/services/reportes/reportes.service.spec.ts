import { provideHttpClient } from "@angular/common/http";
import {
  HttpTestingController,
  provideHttpClientTesting,
} from "@angular/common/http/testing";
import { TestBed } from "@angular/core/testing";
import { ReporteResponse } from "../../models";
import { ReportesService } from "./reportes.service";

describe("ReportesService", () => {
  let service: ReportesService;
  let httpMock: HttpTestingController;
  const clienteId = "11111111-1111-1111-1111-111111111111";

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
        tipo: "CREDITO",
        saldoInicial: 2000,
        estado: true,
        movimiento: 100,
        saldoDisponible: 2100,
      },
    ],
  };

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [
        ReportesService,
        provideHttpClient(),
        provideHttpClientTesting(),
      ],
    });

    service = TestBed.inject(ReportesService);
    httpMock = TestBed.inject(HttpTestingController);
  });

  afterEach(() => {
    httpMock.verify();
  });

  it("requests a report with query params", () => {
    service
      .reporte(clienteId, "2026-04-01", "2026-04-30")
      .subscribe((response) => {
        expect(response).toEqual(reporte);
      });

    const req = httpMock.expectOne(
      (request) =>
        request.url === "/api/reportes" &&
        request.params.get("clienteId") === clienteId &&
        request.params.get("fechaInicio") === "2026-04-01" &&
        request.params.get("fechaFin") === "2026-04-30",
    );
    expect(req.request.method).toBe("GET");
    req.flush(reporte);
  });
});
