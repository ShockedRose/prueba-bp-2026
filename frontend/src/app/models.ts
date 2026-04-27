export type TipoCuenta = "AHORRO" | "CORRIENTE";
export type TipoMovimiento = "CREDITO" | "DEBITO";
export type Genero = "MASCULINO" | "FEMENINO";
export interface Cliente {
  clienteId?: string;
  nombre: string;
  genero: Genero;
  edad?: number;
  identificacion: string;
  direccion: string;
  telefono: string;
  contrasena: string;
  estado: boolean;
}
export interface Cuenta {
  id?: number;
  numeroCuenta: string;
  tipoCuenta: TipoCuenta;
  saldoInicial: number;
  estado: boolean;
  clienteId: string;
  clienteNombre?: string;
}
export interface Movimiento {
  id?: number;
  fecha?: string;
  tipoMovimiento: TipoMovimiento;
  valor: number;
  saldo?: number;
  cuentaId: number;
  numeroCuenta?: string;
  clienteNombre?: string;
}
export interface ReporteMovimiento {
  fecha: string;
  cliente: string;
  numeroCuenta: string;
  tipo: string;
  saldoInicial: number;
  estado: boolean;
  movimiento: number;
  saldoDisponible: number;
}
export interface ReporteResponse {
  clienteId: string;
  cliente: string;
  fechaInicio: string;
  fechaFin: string;
  totalCreditos: number;
  totalDebitos: number;
  movimientos: ReporteMovimiento[];
  pdfBase64: string;
}
