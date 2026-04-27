import { HttpClient } from "@angular/common/http";
import { inject, Injectable } from "@angular/core";
import { Observable } from "rxjs";
import { Movimiento } from "../../models";

@Injectable({ providedIn: "root" })
export class MovimientosService {
  private readonly baseUrl = "/api/movimientos";
  private readonly http = inject(HttpClient);

  listMovimientos(): Observable<Movimiento[]> {
    return this.http.get<Movimiento[]>(this.baseUrl);
  }

  saveMovimiento(movimiento: Movimiento): Observable<Movimiento> {
    return movimiento.id
      ? this.http.put<Movimiento>(
          `${this.baseUrl}/${movimiento.id}`,
          movimiento,
        )
      : this.http.post<Movimiento>(this.baseUrl, movimiento);
  }

  deleteMovimiento(id: number): Observable<void> {
    return this.http.delete<void>(`${this.baseUrl}/${id}`);
  }
}
