import { Component, inject, OnInit } from "@angular/core";
import {
  FormBuilder,
  FormsModule,
  ReactiveFormsModule,
  Validators,
} from "@angular/forms";
import { Cliente, Genero } from "../../models";
import { ClientesService } from "../../services/clientes/clientes.service";
import { matchesSearch } from "../../shared/crud-utils";

@Component({
  standalone: true,
  selector: "app-clientes",
  imports: [FormsModule, ReactiveFormsModule],
  templateUrl: "./clientes.component.html",
  styleUrl: "./clientes.component.scss",
})
export class ClientesComponent implements OnInit {
  clientes: Cliente[] = [];
  search = "";
  message = "";
  isDialogOpen = false;
  dialogMode: "create" | "edit" = "create";

  private readonly clientesService = inject(ClientesService);
  private readonly fb = inject(FormBuilder);

  readonly form = this.fb.nonNullable.group({
    clienteId: [undefined as string | undefined],
    nombre: ["", Validators.required],
    genero: ["" as Genero | "", Validators.required],
    edad: [0],
    identificacion: ["", Validators.required],
    direccion: ["", Validators.required],
    telefono: ["", Validators.required],
    contrasena: ["", Validators.required],
    estado: [true],
  });

  ngOnInit(): void {
    this.load();
  }

  filtered(): Cliente[] {
    return this.clientes.filter((cliente) =>
      matchesSearch(cliente, this.search),
    );
  }

  invalid(control: string): boolean {
    const field = this.form.get(control);
    return !!field && field.invalid && field.touched;
  }

  load(): void {
    this.clientesService.listClientes().subscribe({
      next: (clientes) => (this.clientes = clientes),
      error: (error) =>
        (this.message = error.error?.message ?? "No se pudo cargar clientes"),
    });
  }

  save(): void {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }

    this.clientesService
      .saveCliente(this.form.getRawValue() as Cliente)
      .subscribe({
        next: () => {
          this.message = "Cliente guardado";
          this.closeDialog();
          this.load();
        },
        error: (error) =>
          (this.message = error.error?.message ?? "No se pudo guardar"),
      });
  }

  openCreate(): void {
    this.dialogMode = "create";
    this.reset();
    this.isDialogOpen = true;
  }

  edit(cliente: Cliente): void {
    this.dialogMode = "edit";
    this.form.reset(cliente);
    this.isDialogOpen = true;
  }

  remove(cliente: Cliente): void {
    if (!cliente.clienteId) return;

    this.clientesService.deleteCliente(cliente.clienteId).subscribe({
      next: () => this.load(),
      error: (error) =>
        (this.message = error.error?.message ?? "No se pudo eliminar"),
    });
  }

  reset(): void {
    this.form.reset({
      clienteId: undefined,
      genero: "",
      estado: true,
      edad: 0,
    });
  }

  closeDialog(): void {
    this.isDialogOpen = false;
    this.reset();
  }
}
