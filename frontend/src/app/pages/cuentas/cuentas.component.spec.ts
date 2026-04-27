import { ComponentFixture, TestBed } from "@angular/core/testing";
import { of } from "rxjs";
import { Cliente, Cuenta } from "../../models";
import { ClientesService } from "../../services/clientes/clientes.service";
import { CuentasService } from "../../services/cuentas/cuentas.service";
import { CuentasComponent } from "./cuentas.component";

describe("CuentasComponent", () => {
  let component: CuentasComponent;
  let fixture: ComponentFixture<CuentasComponent>;
  let clientesService: jest.Mocked<Pick<ClientesService, "listClientes">>;
  let cuentasService: jest.Mocked<
    Pick<CuentasService, "listCuentas" | "saveCuenta" | "deleteCuenta">
  >;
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

  const cuenta: Cuenta = {
    id: 1,
    numeroCuenta: "478758",
    tipoCuenta: "AHORRO",
    saldoInicial: 2000,
    estado: true,
    clienteId,
    clienteNombre: "Jose Lema",
  };

  beforeEach(async () => {
    clientesService = {
      listClientes: jest.fn().mockReturnValue(of([cliente])),
    };
    cuentasService = {
      listCuentas: jest.fn().mockReturnValue(of([cuenta])),
      saveCuenta: jest.fn().mockReturnValue(of(cuenta)),
      deleteCuenta: jest.fn().mockReturnValue(of(void 0)),
    };

    await TestBed.configureTestingModule({
      imports: [CuentasComponent],
      providers: [
        { provide: ClientesService, useValue: clientesService },
        { provide: CuentasService, useValue: cuentasService },
      ],
    }).compileComponents();

    fixture = TestBed.createComponent(CuentasComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it("loads cuentas and clientes on init", () => {
    expect(cuentasService.listCuentas).toHaveBeenCalledTimes(1);
    expect(clientesService.listClientes).toHaveBeenCalledTimes(1);
    expect(component.cuentas).toEqual([cuenta]);
    expect(component.clientes).toEqual([cliente]);
  });

  it("saves a valid cuenta and reloads the list", () => {
    component.openCreate();
    component.form.patchValue({
      numeroCuenta: "225487",
      tipoCuenta: "CORRIENTE",
      saldoInicial: 100,
      estado: true,
      clienteId,
    });

    component.save();

    expect(cuentasService.saveCuenta).toHaveBeenCalledWith(
      expect.objectContaining({ numeroCuenta: "225487" }),
    );
    expect(component.message).toBe("Cuenta guardada");
    expect(component.isDialogOpen).toBe(false);
    expect(cuentasService.listCuentas).toHaveBeenCalledTimes(2);
  });

  it("opens the dialog for create and edit flows", () => {
    component.openCreate();

    expect(component.isDialogOpen).toBe(true);
    expect(component.dialogMode).toBe("create");

    component.edit(cuenta);

    expect(component.isDialogOpen).toBe(true);
    expect(component.dialogMode).toBe("edit");
    expect(component.form.value.numeroCuenta).toBe("478758");
  });

  it("deletes a cuenta with id and reloads the list", () => {
    component.remove(cuenta);

    expect(cuentasService.deleteCuenta).toHaveBeenCalledWith(1);
    expect(cuentasService.listCuentas).toHaveBeenCalledTimes(2);
  });
});
