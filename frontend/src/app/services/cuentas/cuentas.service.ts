import { HttpClient } from "@angular/common/http";
import { inject, Injectable } from "@angular/core";
import { Observable } from "rxjs";
import { Cuenta } from "../../models";

@Injectable({ providedIn: "root" })
export class CuentasService {
  private readonly baseUrl = "/api/cuentas";
  private readonly http = inject(HttpClient);

  listCuentas(): Observable<Cuenta[]> {
    return this.http.get<Cuenta[]>(this.baseUrl);
  }

  saveCuenta(cuenta: Cuenta): Observable<Cuenta> {
    return cuenta.id
      ? this.http.put<Cuenta>(`${this.baseUrl}/${cuenta.id}`, cuenta)
      : this.http.post<Cuenta>(this.baseUrl, cuenta);
  }

  deleteCuenta(id: number): Observable<void> {
    return this.http.delete<void>(`${this.baseUrl}/${id}`);
  }
}
