import { provideHttpClient } from "@angular/common/http";
import {
  HttpTestingController,
  provideHttpClientTesting,
} from "@angular/common/http/testing";
import { TestBed } from "@angular/core/testing";
import { Movimiento } from "../../models";
import { MovimientosService } from "./movimientos.service";

describe("MovimientosService", () => {
  let service: MovimientosService;
  let httpMock: HttpTestingController;

  const movimiento: Movimiento = {
    id: 1,
    cuentaId: 1,
    numeroCuenta: "478758",
    clienteNombre: "Jose Lema",
    tipoMovimiento: "CREDITO",
    valor: 100,
    saldo: 2100,
    fecha: "2026-04-26T00:00:00",
  };

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [
        MovimientosService,
        provideHttpClient(),
        provideHttpClientTesting(),
      ],
    });

    service = TestBed.inject(MovimientosService);
    httpMock = TestBed.inject(HttpTestingController);
  });

  afterEach(() => {
    httpMock.verify();
  });

  it("lists movimientos", () => {
    service.listMovimientos().subscribe((movimientos) => {
      expect(movimientos).toEqual([movimiento]);
    });

    const req = httpMock.expectOne("/api/movimientos");
    expect(req.request.method).toBe("GET");
    req.flush([movimiento]);
  });

  it("creates a movimiento without id", () => {
    const payload = { ...movimiento, id: undefined };

    service.saveMovimiento(payload).subscribe((created) => {
      expect(created).toEqual(movimiento);
    });

    const req = httpMock.expectOne("/api/movimientos");
    expect(req.request.method).toBe("POST");
    expect(req.request.body).toEqual(payload);
    req.flush(movimiento);
  });

  it("updates a movimiento with id", () => {
    service.saveMovimiento(movimiento).subscribe((updated) => {
      expect(updated).toEqual(movimiento);
    });

    const req = httpMock.expectOne("/api/movimientos/1");
    expect(req.request.method).toBe("PUT");
    expect(req.request.body).toEqual(movimiento);
    req.flush(movimiento);
  });

  it("deletes a movimiento by id", () => {
    service.deleteMovimiento(1).subscribe((response) => {
      expect(response).toBeNull();
    });

    const req = httpMock.expectOne("/api/movimientos/1");
    expect(req.request.method).toBe("DELETE");
    req.flush(null);
  });
});
