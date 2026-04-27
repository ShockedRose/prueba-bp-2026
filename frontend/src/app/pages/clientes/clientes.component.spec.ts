import { ComponentFixture, TestBed } from "@angular/core/testing";
import { of } from "rxjs";
import { Cliente } from "../../models";
import { ClientesService } from "../../services/clientes/clientes.service";
import { ClientesComponent } from "./clientes.component";

describe("ClientesComponent", () => {
  let component: ClientesComponent;
  let fixture: ComponentFixture<ClientesComponent>;
  let clientesService: jest.Mocked<
    Pick<ClientesService, "listClientes" | "saveCliente" | "deleteCliente">
  >;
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

  beforeEach(async () => {
    clientesService = {
      listClientes: jest.fn().mockReturnValue(of([cliente])),
      saveCliente: jest.fn().mockReturnValue(of(cliente)),
      deleteCliente: jest.fn().mockReturnValue(of(void 0)),
    };

    await TestBed.configureTestingModule({
      imports: [ClientesComponent],
      providers: [{ provide: ClientesService, useValue: clientesService }],
    }).compileComponents();

    fixture = TestBed.createComponent(ClientesComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it("loads clientes on init", () => {
    expect(clientesService.listClientes).toHaveBeenCalledTimes(1);
    expect(component.clientes).toEqual([cliente]);
  });

  it("filters clientes by search term", () => {
    component.search = "lema";

    expect(component.filtered()).toEqual([cliente]);
  });

  it("saves a valid cliente and reloads the list", () => {
    component.openCreate();
    component.form.patchValue({
      nombre: "Maria Torres",
      genero: "FEMENINO",
      edad: 28,
      identificacion: "0999999999",
      direccion: "Quito",
      telefono: "099999999",
      contrasena: "secret",
      estado: true,
    });

    component.save();

    expect(clientesService.saveCliente).toHaveBeenCalledWith(
      expect.objectContaining({ nombre: "Maria Torres" }),
    );
    expect(component.message).toBe("Cliente guardado");
    expect(component.isDialogOpen).toBe(false);
    expect(clientesService.listClientes).toHaveBeenCalledTimes(2);
  });

  it("opens the dialog for create and edit flows", () => {
    component.openCreate();

    expect(component.isDialogOpen).toBe(true);
    expect(component.dialogMode).toBe("create");

    component.edit(cliente);

    expect(component.isDialogOpen).toBe(true);
    expect(component.dialogMode).toBe("edit");
    expect(component.form.value.nombre).toBe("Jose Lema");
  });

  it("deletes a cliente with id and reloads the list", () => {
    component.remove(cliente);

    expect(clientesService.deleteCliente).toHaveBeenCalledWith(clienteId);
    expect(clientesService.listClientes).toHaveBeenCalledTimes(2);
  });
});
