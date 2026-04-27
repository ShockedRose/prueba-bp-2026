import { CurrencyPipe, DatePipe } from "@angular/common";
import { Component, inject, OnInit } from "@angular/core";
import {
  FormBuilder,
  FormsModule,
  ReactiveFormsModule,
  Validators,
} from "@angular/forms";
import { Cuenta, Movimiento, TipoMovimiento } from "../../models";
import { CuentasService } from "../../services/cuentas/cuentas.service";
import { MovimientosService } from "../../services/movimientos/movimientos.service";
import { matchesSearch } from "../../shared/crud-utils";

@Component({
  standalone: true,
  selector: "app-movimientos",
  imports: [CurrencyPipe, DatePipe, FormsModule, ReactiveFormsModule],
  templateUrl: "./movimientos.component.html",
  styleUrl: "./movimientos.component.scss",
})
export class MovimientosComponent implements OnInit {
  movimientos: Movimiento[] = [];
  cuentas: Cuenta[] = [];
  search = "";
  message = "";
  isDialogOpen = false;
  dialogMode: "create" | "edit" = "create";

  private readonly cuentasService = inject(CuentasService);
  private readonly movimientosService = inject(MovimientosService);
  private readonly fb = inject(FormBuilder);

  readonly form = this.fb.nonNullable.group({
    id: [undefined as number | undefined],
    cuentaId: [0, Validators.min(1)],
    tipoMovimiento: ["CREDITO" as TipoMovimiento],
    valor: [0, [Validators.required, Validators.min(0.01)]],
  });

  ngOnInit(): void {
    this.load();
    this.cuentasService
      .listCuentas()
      .subscribe((cuentas) => (this.cuentas = cuentas));
  }

  filtered(): Movimiento[] {
    return this.movimientos.filter((movimiento) =>
      matchesSearch(movimiento, this.search),
    );
  }

  invalid(control: string): boolean {
    const field = this.form.get(control);
    return !!field && field.invalid && field.touched;
  }

  load(): void {
    this.movimientosService.listMovimientos().subscribe({
      next: (movimientos) => (this.movimientos = movimientos),
      error: (error) =>
        (this.message =
          error.error?.message ?? "No se pudo cargar movimientos"),
    });
  }

  save(): void {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }

    this.movimientosService
      .saveMovimiento(this.form.getRawValue() as Movimiento)
      .subscribe({
        next: () => {
          this.message = "Movimiento guardado";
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

  edit(movimiento: Movimiento): void {
    this.dialogMode = "edit";
    this.form.reset(movimiento);
    this.isDialogOpen = true;
  }

  remove(movimiento: Movimiento): void {
    if (!movimiento.id) return;

    this.movimientosService.deleteMovimiento(movimiento.id).subscribe({
      next: () => this.load(),
      error: (error) =>
        (this.message = error.error?.message ?? "No se pudo eliminar"),
    });
  }

  reset(): void {
    this.form.reset({
      id: undefined,
      cuentaId: 0,
      tipoMovimiento: "CREDITO",
      valor: 0,
    });
  }

  closeDialog(): void {
    this.isDialogOpen = false;
    this.reset();
  }
}
