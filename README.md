# Banco API + Frontend

Solucion separada en dos proyectos:

- `backend/`: API REST Spring Boot, JPA, PostgreSQL, excepciones, reglas de movimientos y reportes JSON/PDF Base64.
- `frontend/`: Angular sin librerias de componentes, Jest, CRUDs, Buscar, validaciones y reportes.

## Docker

```bash
docker compose up --build
```

- Frontend: http://localhost:4200
- Backend: http://localhost:8080/api
- PostgreSQL: localhost:5432

## Endpoints

- `GET|POST|PUT|PATCH|DELETE /api/clientes`
- `GET|POST|PUT|PATCH|DELETE /api/cuentas`
- `GET|POST|PUT|PATCH|DELETE /api/movimientos`
- `GET /api/reportes?clienteId=uuid&fechaInicio=2022-02-01&fechaFin=2022-02-28`
- `GET /api/reportes/pdf?clienteId=uuid&fechaInicio=2022-02-01&fechaFin=2022-02-28`

## Pruebas

```bash
cd backend && ./gradlew test
cd frontend && npm install && npm test
```

## Oportunidades de mejora

- Paginación de páginas y solicitudes
- Indicadores de carga
- CI que utilice los comandos de lint para mantener formatos de código
- CI que corra los tests para prevenir la build en caso de que fallen
- Implementar lógica de recálculo de saldo al editar y eliminar movimientos y cuentas.
- Utilizar el campo de estado para decidir lógica de búsqueda y procesamiento de movimientos
- Agregar logging para mejorar la observabilidad del backend