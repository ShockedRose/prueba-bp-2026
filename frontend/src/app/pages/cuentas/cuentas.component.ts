import { CurrencyPipe } from "@angular/common";
import { Component, inject, OnInit } from "@angular/core";
import {
  FormBuilder,
  FormsModule,
  ReactiveFormsModule,
  Validators,
} from "@angular/forms";
import { Cliente, Cuenta, TipoCuenta } from "../../models";
import { ClientesService } from "../../services/clientes/clientes.service";
import { CuentasService } from "../../services/cuentas/cuentas.service";
import { matchesSearch } from "../../shared/crud-utils";

@Component({
  standalone: true,
  selector: "app-cuentas",
  imports: [CurrencyPipe, FormsModule, ReactiveFormsModule],
  templateUrl: "./cuentas.component.html",
  styleUrl: "./cuentas.component.scss",
})
export class CuentasComponent implements OnInit {
  cuentas: Cuenta[] = [];
  clientes: Cliente[] = [];
  search = "";
  message = "";
  isDialogOpen = false;
  dialogMode: "create" | "edit" = "create";

  private readonly clientesService = inject(ClientesService);
  private readonly cuentasService = inject(CuentasService);
  private readonly fb = inject(FormBuilder);

  readonly form = this.fb.nonNullable.group({
    id: [undefined as number | undefined],
    numeroCuenta: ["", Validators.required],
    tipoCuenta: ["AHORRO" as TipoCuenta],
    saldoInicial: [0, [Validators.required, Validators.min(0)]],
    estado: [true],
    clienteId: ["", Validators.required],
  });

  ngOnInit(): void {
    this.load();
    this.clientesService
      .listClientes()
      .subscribe((clientes) => (this.clientes = clientes));
  }

  filtered(): Cuenta[] {
    return this.cuentas.filter((cuenta) => matchesSearch(cuenta, this.search));
  }

  invalid(control: string): boolean {
    const field = this.form.get(control);
    return !!field && field.invalid && field.touched;
  }

  load(): void {
    this.cuentasService.listCuentas().subscribe({
      next: (cuentas) => (this.cuentas = cuentas),
      error: (error) =>
        (this.message = error.error?.message ?? "No se pudo cargar cuentas"),
    });
  }

  save(): void {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }

    this.cuentasService
      .saveCuenta(this.form.getRawValue() as Cuenta)
      .subscribe({
        next: () => {
          this.message = "Cuenta guardada";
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

  edit(cuenta: Cuenta): void {
    this.dialogMode = "edit";
    this.form.reset(cuenta);
    this.isDialogOpen = true;
  }

  remove(cuenta: Cuenta): void {
    if (!cuenta.id) return;

    this.cuentasService.deleteCuenta(cuenta.id).subscribe({
      next: () => this.load(),
      error: (error) =>
        (this.message = error.error?.message ?? "No se pudo eliminar"),
    });
  }

  reset(): void {
    this.form.reset({
      id: undefined,
      numeroCuenta: "",
      tipoCuenta: "AHORRO",
      saldoInicial: 0,
      estado: true,
      clienteId: "",
    });
  }

  closeDialog(): void {
    this.isDialogOpen = false;
    this.reset();
  }
}
