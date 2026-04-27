import { ComponentFixture, TestBed } from "@angular/core/testing";
import { of } from "rxjs";
import { Cuenta, Movimiento } from "../../models";
import { CuentasService } from "../../services/cuentas/cuentas.service";
import { MovimientosService } from "../../services/movimientos/movimientos.service";
import { MovimientosComponent } from "./movimientos.component";

describe("MovimientosComponent", () => {
  let component: MovimientosComponent;
  let fixture: ComponentFixture<MovimientosComponent>;
  let cuentasService: jest.Mocked<Pick<CuentasService, "listCuentas">>;
  let movimientosService: jest.Mocked<
    Pick<
      MovimientosService,
      "listMovimientos" | "saveMovimiento" | "deleteMovimiento"
    >
  >;
  const clienteId = "11111111-1111-1111-1111-111111111111";

  const cuenta: Cuenta = {
    id: 1,
    numeroCuenta: "478758",
    tipoCuenta: "AHORRO",
    saldoInicial: 2000,
    estado: true,
    clienteId,
    clienteNombre: "Jose Lema",
  };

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

  beforeEach(async () => {
    cuentasService = {
      listCuentas: jest.fn().mockReturnValue(of([cuenta])),
    };
    movimientosService = {
      listMovimientos: jest.fn().mockReturnValue(of([movimiento])),
      saveMovimiento: jest.fn().mockReturnValue(of(movimiento)),
      deleteMovimiento: jest.fn().mockReturnValue(of(void 0)),
    };

    await TestBed.configureTestingModule({
      imports: [MovimientosComponent],
      providers: [
        { provide: CuentasService, useValue: cuentasService },
        { provide: MovimientosService, useValue: movimientosService },
      ],
    }).compileComponents();

    fixture = TestBed.createComponent(MovimientosComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it("loads movimientos and cuentas on init", () => {
    expect(movimientosService.listMovimientos).toHaveBeenCalledTimes(1);
    expect(cuentasService.listCuentas).toHaveBeenCalledTimes(1);
    expect(component.movimientos).toEqual([movimiento]);
    expect(component.cuentas).toEqual([cuenta]);
  });

  it("saves a valid movimiento and reloads the list", () => {
    component.openCreate();
    component.form.patchValue({
      cuentaId: 1,
      tipoMovimiento: "DEBITO",
      valor: 50,
    });

    component.save();

    expect(movimientosService.saveMovimiento).toHaveBeenCalledWith(
      expect.objectContaining({ cuentaId: 1, tipoMovimiento: "DEBITO" }),
    );
    expect(component.message).toBe("Movimiento guardado");
    expect(component.isDialogOpen).toBe(false);
    expect(movimientosService.listMovimientos).toHaveBeenCalledTimes(2);
  });

  it("opens the dialog for create and edit flows", () => {
    component.openCreate();

    expect(component.isDialogOpen).toBe(true);
    expect(component.dialogMode).toBe("create");

    component.edit(movimiento);

    expect(component.isDialogOpen).toBe(true);
    expect(component.dialogMode).toBe("edit");
    expect(component.form.value.cuentaId).toBe(1);
  });

  it("deletes a movimiento with id and reloads the list", () => {
    component.remove(movimiento);

    expect(movimientosService.deleteMovimiento).toHaveBeenCalledWith(1);
    expect(movimientosService.listMovimientos).toHaveBeenCalledTimes(2);
  });
});
