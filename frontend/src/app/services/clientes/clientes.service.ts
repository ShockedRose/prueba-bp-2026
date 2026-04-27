import { HttpClient } from "@angular/common/http";
import { inject, Injectable } from "@angular/core";
import { Observable } from "rxjs";
import { Cliente } from "../../models";

@Injectable({ providedIn: "root" })
export class ClientesService {
  private readonly baseUrl = "/api/clientes";
  private readonly http = inject(HttpClient);

  listClientes(): Observable<Cliente[]> {
    return this.http.get<Cliente[]>(this.baseUrl);
  }

  saveCliente(cliente: Cliente): Observable<Cliente> {
    return cliente.clienteId
      ? this.http.put<Cliente>(`${this.baseUrl}/${cliente.clienteId}`, cliente)
      : this.http.post<Cliente>(this.baseUrl, cliente);
  }

  deleteCliente(clienteId: string): Observable<void> {
    return this.http.delete<void>(`${this.baseUrl}/${clienteId}`);
  }
}
