import { provideHttpClient } from "@angular/common/http";
import {
  HttpTestingController,
  provideHttpClientTesting,
} from "@angular/common/http/testing";
import { TestBed } from "@angular/core/testing";
import { Cuenta } from "../../models";
import { CuentasService } from "./cuentas.service";

describe("CuentasService", () => {
  let service: CuentasService;
  let httpMock: HttpTestingController;
  const clienteId = "11111111-1111-1111-1111-111111111111";

  const cuenta: Cuenta = {
    id: 1,
    numeroCuenta: "478758",
    tipoCuenta: "CORRIENTE",
    saldoInicial: 2000,
    estado: true,
    clienteId,
    clienteNombre: "Jose Lema",
  };

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [
        CuentasService,
        provideHttpClient(),
        provideHttpClientTesting(),
      ],
    });

    service = TestBed.inject(CuentasService);
    httpMock = TestBed.inject(HttpTestingController);
  });

  afterEach(() => {
    httpMock.verify();
  });

  it("lists cuentas", () => {
    service.listCuentas().subscribe((cuentas) => {
      expect(cuentas).toEqual([cuenta]);
    });

    const req = httpMock.expectOne("/api/cuentas");
    expect(req.request.method).toBe("GET");
    req.flush([cuenta]);
  });

  it("creates a cuenta without id", () => {
    const payload = { ...cuenta, id: undefined };

    service.saveCuenta(payload).subscribe((created) => {
      expect(created).toEqual(cuenta);
    });

    const req = httpMock.expectOne("/api/cuentas");
    expect(req.request.method).toBe("POST");
    expect(req.request.body).toEqual(payload);
    req.flush(cuenta);
  });

  it("updates a cuenta with id", () => {
    service.saveCuenta(cuenta).subscribe((updated) => {
      expect(updated).toEqual(cuenta);
    });

    const req = httpMock.expectOne("/api/cuentas/1");
    expect(req.request.method).toBe("PUT");
    expect(req.request.body).toEqual(cuenta);
    req.flush(cuenta);
  });

  it("deletes a cuenta by id", () => {
    service.deleteCuenta(1).subscribe((response) => {
      expect(response).toBeNull();
    });

    const req = httpMock.expectOne("/api/cuentas/1");
    expect(req.request.method).toBe("DELETE");
    req.flush(null);
  });
});
