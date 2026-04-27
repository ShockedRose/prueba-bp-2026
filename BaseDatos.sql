CREATE EXTENSION IF NOT EXISTS pgcrypto;
CREATE TABLE IF NOT EXISTS personas (
  id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
  nombre VARCHAR(120) NOT NULL,
  genero VARCHAR(20) NOT NULL CHECK (genero IN ('MASCULINO','FEMENINO')),
  edad INTEGER CHECK (edad IS NULL OR edad >= 0),
  identificacion VARCHAR(30) NOT NULL UNIQUE,
  direccion VARCHAR(200) NOT NULL,
  telefono VARCHAR(30) NOT NULL
);
CREATE TABLE IF NOT EXISTS clientes (
  cliente_id UUID PRIMARY KEY REFERENCES personas(id) ON DELETE CASCADE,
  contrasena VARCHAR(120) NOT NULL,
  estado BOOLEAN NOT NULL
);
CREATE TABLE IF NOT EXISTS cuentas (
  id BIGSERIAL PRIMARY KEY,
  numero_cuenta VARCHAR(30) NOT NULL UNIQUE,
  tipo_cuenta VARCHAR(20) NOT NULL CHECK (tipo_cuenta IN ('AHORRO','CORRIENTE')),
  saldo_inicial NUMERIC(14,2) NOT NULL CHECK (saldo_inicial >= 0),
  estado BOOLEAN NOT NULL,
  cliente_id UUID NOT NULL REFERENCES clientes(cliente_id)
);
CREATE TABLE IF NOT EXISTS movimientos (
  id BIGSERIAL PRIMARY KEY,
  fecha TIMESTAMP NOT NULL,
  tipo_movimiento VARCHAR(20) NOT NULL CHECK (tipo_movimiento IN ('CREDITO','DEBITO')),
  valor NUMERIC(14,2) NOT NULL,
  saldo NUMERIC(14,2) NOT NULL,
  cuenta_id BIGINT NOT NULL REFERENCES cuentas(id)
);
CREATE INDEX IF NOT EXISTS idx_movimientos_fecha ON movimientos(fecha);
CREATE INDEX IF NOT EXISTS idx_movimientos_cuenta_fecha ON movimientos(cuenta_id, fecha);
INSERT INTO personas (id, nombre, genero, edad, identificacion, direccion, telefono) VALUES
  ('11111111-1111-1111-1111-111111111111', 'Jose Lema', 'MASCULINO', 32, '1000000001', 'Otavalo sn y principal', '098254785'),
  ('22222222-2222-2222-2222-222222222222', 'Marianela Montalvo', 'FEMENINO', 29, '1000000002', 'Amazonas y NNUU', '097548965'),
  ('33333333-3333-3333-3333-333333333333', 'Juan Osorio', 'MASCULINO', 35, '1000000003', '13 de junio y Equinoccial', '098874587')
ON CONFLICT (identificacion) DO NOTHING;
INSERT INTO clientes (cliente_id, contrasena, estado) VALUES
  ('11111111-1111-1111-1111-111111111111', '1234', true),
  ('22222222-2222-2222-2222-222222222222', '5678', true),
  ('33333333-3333-3333-3333-333333333333', '1245', true)
ON CONFLICT (cliente_id) DO NOTHING;
INSERT INTO cuentas (numero_cuenta, tipo_cuenta, saldo_inicial, estado, cliente_id) VALUES
  ('478758', 'AHORRO', 2000, true, '11111111-1111-1111-1111-111111111111'),
  ('225487', 'CORRIENTE', 100, true, '22222222-2222-2222-2222-222222222222'),
  ('495878', 'AHORRO', 0, true, '33333333-3333-3333-3333-333333333333'),
  ('496825', 'AHORRO', 540, true, '22222222-2222-2222-2222-222222222222'),
  ('585545', 'CORRIENTE', 1000, true, '11111111-1111-1111-1111-111111111111')
ON CONFLICT (numero_cuenta) DO NOTHING;
