import { HttpClient, HttpParams } from "@angular/common/http";
import { inject, Injectable } from "@angular/core";
import { Observable } from "rxjs";
import { ReporteResponse } from "../../models";

@Injectable({ providedIn: "root" })
export class ReportesService {
  private readonly baseUrl = "/api/reportes";
  private readonly http = inject(HttpClient);

  reporte(
    clienteId: string,
    fechaInicio: string,
    fechaFin: string,
  ): Observable<ReporteResponse> {
    const params = new HttpParams()
      .set("clienteId", clienteId)
      .set("fechaInicio", fechaInicio)
      .set("fechaFin", fechaFin);

    return this.http.get<ReporteResponse>(this.baseUrl, { params });
  }
}
