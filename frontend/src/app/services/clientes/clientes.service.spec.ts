import { provideHttpClient } from "@angular/common/http";
import {
  HttpTestingController,
  provideHttpClientTesting,
} from "@angular/common/http/testing";
import { TestBed } from "@angular/core/testing";
import { Cliente } from "../../models";
import { ClientesService } from "./clientes.service";

describe("ClientesService", () => {
  let service: ClientesService;
  let httpMock: HttpTestingController;
  const clienteId = "11111111-1111-1111-1111-111111111111";

  const cliente: Cliente = {
    clienteId,
    nombre: "Jose Lema",
    genero: "MASCULINO",
    edad: 35,
    identificacion: "1234567890",
    direccion: "Otavalo sn",
    telefono: "098254785",
    contrasena: "secret",
    estado: true,
  };

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [
        ClientesService,
        provideHttpClient(),
        provideHttpClientTesting(),
      ],
    });

    service = TestBed.inject(ClientesService);
    httpMock = TestBed.inject(HttpTestingController);
  });

  afterEach(() => {
    httpMock.verify();
  });

  it("lists clientes", () => {
    service.listClientes().subscribe((clientes) => {
      expect(clientes).toEqual([cliente]);
    });

    const req = httpMock.expectOne("/api/clientes");
    expect(req.request.method).toBe("GET");
    req.flush([cliente]);
  });

  it("creates a cliente without id", () => {
    const payload = { ...cliente, clienteId: undefined };

    service.saveCliente(payload).subscribe((created) => {
      expect(created).toEqual(cliente);
    });

    const req = httpMock.expectOne("/api/clientes");
    expect(req.request.method).toBe("POST");
    expect(req.request.body).toEqual(payload);
    req.flush(cliente);
  });

  it("updates a cliente with id", () => {
    service.saveCliente(cliente).subscribe((updated) => {
      expect(updated).toEqual(cliente);
    });

    const req = httpMock.expectOne(`/api/clientes/${clienteId}`);
    expect(req.request.method).toBe("PUT");
    expect(req.request.body).toEqual(cliente);
    req.flush(cliente);
  });

  it("deletes a cliente by id", () => {
    service.deleteCliente(clienteId).subscribe((response) => {
      expect(response).toBeNull();
    });

    const req = httpMock.expectOne(`/api/clientes/${clienteId}`);
    expect(req.request.method).toBe("DELETE");
    req.flush(null);
  });
});
