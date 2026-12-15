-- Flyway - Migracion inicial del esquema de control_stock
-- Generada a partir del volcado de estructura MySQL proporcionado.
-- No incluye INSERTs ni datos de prueba.
-- Compatible con MySQL 8.x.
SET NAMES utf8mb4;

-- Tabla: auditoria_eventos
CREATE TABLE `auditoria_eventos` (
`id` bigint NOT NULL AUTO_INCREMENT,
  `accion` varchar(60) COLLATE utf8mb4_unicode_ci NOT NULL,
  `detalle` varchar(500) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `entidad` varchar(80) COLLATE utf8mb4_unicode_ci NOT NULL,
  `fecha` datetime(6) NOT NULL,
  `referencia` varchar(80) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `usuario` varchar(80) COLLATE utf8mb4_unicode_ci NOT NULL,
  PRIMARY KEY (`id`),
  KEY `idx_auditoria_fecha` (`fecha`),
  KEY `idx_auditoria_entidad` (`entidad`),
  KEY `idx_auditoria_usuario` (`usuario`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Tabla: caja_sesiones
CREATE TABLE `caja_sesiones` (
`id` bigint NOT NULL AUTO_INCREMENT,
  `diferencia` decimal(14,2) DEFAULT NULL,
  `estado` enum('ABIERTA','CERRADA') COLLATE utf8mb4_unicode_ci NOT NULL,
  `fecha_apertura` datetime(6) NOT NULL,
  `fecha_cierre` datetime(6) DEFAULT NULL,
  `observaciones_cierre` varchar(500) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `saldo_esperado` decimal(14,2) DEFAULT NULL,
  `saldo_inicial` decimal(14,2) NOT NULL,
  `saldo_real` decimal(14,2) DEFAULT NULL,
  `usuario_apertura` varchar(80) COLLATE utf8mb4_unicode_ci NOT NULL,
  PRIMARY KEY (`id`),
  KEY `idx_caja_estado_usuario` (`usuario_apertura`,`estado`),
  KEY `idx_caja_apertura` (`fecha_apertura`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Tabla: categorias
CREATE TABLE `categorias` (
`id` bigint NOT NULL AUTO_INCREMENT,
  `descripcion` varchar(500) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `nombre` varchar(100) COLLATE utf8mb4_unicode_ci NOT NULL,
  `activo` tinyint(1) NOT NULL DEFAULT '1',
  PRIMARY KEY (`id`),
  UNIQUE KEY `UKqcog8b7hps1hioi9onqwjdt6y` (`nombre`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Tabla: clientes
CREATE TABLE `clientes` (
`id` bigint NOT NULL AUTO_INCREMENT,
  `activo` bit(1) NOT NULL,
  `direccion` varchar(220) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `documento` varchar(20) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `email` varchar(150) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `nombre` varchar(120) COLLATE utf8mb4_unicode_ci NOT NULL,
  `telefono` varchar(30) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `UK47fj0e5fbq2l3b80ij3rn1qss` (`documento`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Tabla: depositos
CREATE TABLE `depositos` (
`id` bigint NOT NULL AUTO_INCREMENT,
  `activo` bit(1) NOT NULL,
  `codigo` varchar(30) COLLATE utf8mb4_unicode_ci NOT NULL,
  `direccion` varchar(220) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `nombre` varchar(120) COLLATE utf8mb4_unicode_ci NOT NULL,
  `tipo` varchar(30) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `UKpe1rbfivuet2qf5a6fftdd4w2` (`codigo`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Tabla: gastos
CREATE TABLE `gastos` (
`id` bigint NOT NULL AUTO_INCREMENT,
  `categoria` varchar(60) COLLATE utf8mb4_unicode_ci NOT NULL,
  `comprobante` varchar(100) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `descripcion` varchar(180) COLLATE utf8mb4_unicode_ci NOT NULL,
  `fecha` date NOT NULL,
  `importe` decimal(14,2) NOT NULL,
  `medio_pago` varchar(30) COLLATE utf8mb4_unicode_ci NOT NULL,
  `observaciones` varchar(500) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `idx_gastos_fecha` (`fecha`),
  KEY `idx_gastos_categoria` (`categoria`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Tabla: proveedores
CREATE TABLE `proveedores` (
`id` bigint NOT NULL AUTO_INCREMENT,
  `activo` bit(1) NOT NULL,
  `cuit` varchar(30) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `direccion` varchar(220) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `email` varchar(150) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `razon_social` varchar(120) COLLATE utf8mb4_unicode_ci NOT NULL,
  `telefono` varchar(40) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `UKercly2jrt4i29dmat88guxoxw` (`cuit`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Tabla: usuarios
CREATE TABLE `usuarios` (
`id` bigint NOT NULL AUTO_INCREMENT,
  `activo` bit(1) NOT NULL,
  `email` varchar(150) COLLATE utf8mb4_unicode_ci NOT NULL,
  `nombre` varchar(80) COLLATE utf8mb4_unicode_ci NOT NULL,
  `password` varchar(255) COLLATE utf8mb4_unicode_ci NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `UKkfsp0s1tflm1cwlj8idhqsad0` (`email`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Tabla: caja_movimientos
CREATE TABLE `caja_movimientos` (
`id` bigint NOT NULL AUTO_INCREMENT,
  `concepto` varchar(120) COLLATE utf8mb4_unicode_ci NOT NULL,
  `fecha` datetime(6) NOT NULL,
  `importe` decimal(14,2) NOT NULL,
  `medio` varchar(30) COLLATE utf8mb4_unicode_ci NOT NULL,
  `tipo` enum('EGRESO','INGRESO') COLLATE utf8mb4_unicode_ci NOT NULL,
  `usuario` varchar(80) COLLATE utf8mb4_unicode_ci NOT NULL,
  `sesion_id` bigint NOT NULL,
  `origen_id` bigint DEFAULT NULL,
  `origen_tipo` varchar(30) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_caja_mov_origen` (`origen_tipo`,`origen_id`),
  KEY `idx_caja_mov_sesion` (`sesion_id`),
  KEY `idx_caja_mov_fecha` (`fecha`),
  CONSTRAINT `FKgvbod21ea0xivjsq3kqul5vw4` FOREIGN KEY (`sesion_id`) REFERENCES `caja_sesiones` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Tabla: productos
CREATE TABLE `productos` (
`id` bigint NOT NULL AUTO_INCREMENT,
  `activo` bit(1) NOT NULL,
  `codigo_barras` varchar(80) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `costo` decimal(14,2) NOT NULL,
  `descripcion` varchar(180) COLLATE utf8mb4_unicode_ci NOT NULL,
  `precio` decimal(14,2) NOT NULL,
  `sku` varchar(60) COLLATE utf8mb4_unicode_ci NOT NULL,
  `categoria_id` bigint DEFAULT NULL,
  `proveedor_id` bigint DEFAULT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `UK8bwvjlh8b1xi4cc4ar819q61y` (`sku`),
  UNIQUE KEY `UKb2vi4382tjm9b8q2sgfiox2ec` (`codigo_barras`),
  KEY `FK2fwq10nwymfv7fumctxt9vpgb` (`categoria_id`),
  KEY `FK4s80lxlx2fkci25fcx4r0nbex` (`proveedor_id`),
  CONSTRAINT `FK2fwq10nwymfv7fumctxt9vpgb` FOREIGN KEY (`categoria_id`) REFERENCES `categorias` (`id`),
  CONSTRAINT `FK4s80lxlx2fkci25fcx4r0nbex` FOREIGN KEY (`proveedor_id`) REFERENCES `proveedores` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Tabla: transferencias
CREATE TABLE `transferencias` (
`id` bigint NOT NULL AUTO_INCREMENT,
  `creada` datetime(6) NOT NULL,
  `enviada` datetime(6) DEFAULT NULL,
  `estado` enum('BORRADOR','CANCELADA','EN_TRANSITO','RECIBIDA') COLLATE utf8mb4_unicode_ci NOT NULL,
  `recibida` datetime(6) DEFAULT NULL,
  `deposito_destino_id` bigint NOT NULL,
  `deposito_origen_id` bigint NOT NULL,
  PRIMARY KEY (`id`),
  KEY `FKr64ffvpqpjvmaqefusfqnu1il` (`deposito_destino_id`),
  KEY `FK88kjfl9xiwto1mu9ilofmwbjf` (`deposito_origen_id`),
  CONSTRAINT `FK88kjfl9xiwto1mu9ilofmwbjf` FOREIGN KEY (`deposito_origen_id`) REFERENCES `depositos` (`id`),
  CONSTRAINT `FKr64ffvpqpjvmaqefusfqnu1il` FOREIGN KEY (`deposito_destino_id`) REFERENCES `depositos` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Tabla: usuario_roles
CREATE TABLE `usuario_roles` (
`usuario_id` bigint NOT NULL,
  `rol` enum('ADMINISTRADOR','COMPRAS','ENCARGADO_DEPOSITO','VENDEDOR') COLLATE utf8mb4_unicode_ci NOT NULL,
  PRIMARY KEY (`usuario_id`,`rol`),
  CONSTRAINT `FKuu9tea04xb29m2km5lwe46ua` FOREIGN KEY (`usuario_id`) REFERENCES `usuarios` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Tabla: compras
CREATE TABLE `compras` (
`id` bigint NOT NULL AUTO_INCREMENT,
  `cantidad` decimal(14,3) NOT NULL,
  `costo_unitario` decimal(14,2) NOT NULL,
  `creada` datetime(6) NOT NULL,
  `estado` enum('BORRADOR','RECIBIDA') COLLATE utf8mb4_unicode_ci NOT NULL,
  `numero_comprobante` varchar(100) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `observacion` varchar(500) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `recibida` datetime(6) DEFAULT NULL,
  `total` decimal(26,2) NOT NULL,
  `deposito_id` bigint NOT NULL,
  `producto_id` bigint NOT NULL,
  `proveedor_id` bigint NOT NULL,
  `a_credito` tinyint(1) NOT NULL DEFAULT '0',
  `fecha_vencimiento` date DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `FKj0qwcyukr71m83igm33sib9h9` (`deposito_id`),
  KEY `FKaa4hxtxd515jk59ete30aa3at` (`producto_id`),
  KEY `FKabfd3b61ss0f7ebhao6evn5ec` (`proveedor_id`),
  CONSTRAINT `FKaa4hxtxd515jk59ete30aa3at` FOREIGN KEY (`producto_id`) REFERENCES `productos` (`id`),
  CONSTRAINT `FKabfd3b61ss0f7ebhao6evn5ec` FOREIGN KEY (`proveedor_id`) REFERENCES `proveedores` (`id`),
  CONSTRAINT `FKj0qwcyukr71m83igm33sib9h9` FOREIGN KEY (`deposito_id`) REFERENCES `depositos` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Tabla: existencias
CREATE TABLE `existencias` (
`id` bigint NOT NULL AUTO_INCREMENT,
  `cantidad` decimal(14,3) NOT NULL,
  `stock_minimo` decimal(14,3) NOT NULL,
  `version` bigint DEFAULT NULL,
  `deposito_id` bigint NOT NULL,
  `producto_id` bigint NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `UKcv10s4ojnxjr5y529xnhsxved` (`producto_id`,`deposito_id`),
  KEY `FKs9xgljea558d0ogh28vtg04i6` (`deposito_id`),
  CONSTRAINT `FKj6eybk5ynmkg36nw5i7cej2sy` FOREIGN KEY (`producto_id`) REFERENCES `productos` (`id`),
  CONSTRAINT `FKs9xgljea558d0ogh28vtg04i6` FOREIGN KEY (`deposito_id`) REFERENCES `depositos` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Tabla: movimientos_stock
CREATE TABLE `movimientos_stock` (
`id` bigint NOT NULL AUTO_INCREMENT,
  `cantidad` decimal(14,3) NOT NULL,
  `existencia_resultante` decimal(14,3) NOT NULL,
  `fecha` datetime(6) NOT NULL,
  `observacion` varchar(500) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `referencia` varchar(100) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `tipo` enum('AJUSTE_NEGATIVO','AJUSTE_POSITIVO','COMPRA','DEVOLUCION_CLIENTE','DEVOLUCION_PROVEEDOR','MERMA','TRANSFERENCIA_ENTRADA','TRANSFERENCIA_SALIDA','VENTA') COLLATE utf8mb4_unicode_ci NOT NULL,
  `deposito_id` bigint NOT NULL,
  `producto_id` bigint NOT NULL,
  `usuario_id` bigint DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `IDX4tkbq5wlerk3crd48owk4v7cv` (`fecha`),
  KEY `FKp88o0vggw0ywhmet98up207ov` (`deposito_id`),
  KEY `FK52bo6ht9yrbmkldis6p3c0we1` (`producto_id`),
  KEY `FK87w2mwdvdnah7bss0rr9hnbts` (`usuario_id`),
  CONSTRAINT `FK52bo6ht9yrbmkldis6p3c0we1` FOREIGN KEY (`producto_id`) REFERENCES `productos` (`id`),
  CONSTRAINT `FK87w2mwdvdnah7bss0rr9hnbts` FOREIGN KEY (`usuario_id`) REFERENCES `usuarios` (`id`),
  CONSTRAINT `FKp88o0vggw0ywhmet98up207ov` FOREIGN KEY (`deposito_id`) REFERENCES `depositos` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Tabla: transferencia_detalles
CREATE TABLE `transferencia_detalles` (
`id` bigint NOT NULL AUTO_INCREMENT,
  `cantidad` decimal(14,3) NOT NULL,
  `producto_id` bigint NOT NULL,
  `transferencia_id` bigint NOT NULL,
  PRIMARY KEY (`id`),
  KEY `FKd88rnlc3a671l667u96y1b45b` (`producto_id`),
  KEY `FK23w6um7vddcwsouqpm77snhch` (`transferencia_id`),
  CONSTRAINT `FK23w6um7vddcwsouqpm77snhch` FOREIGN KEY (`transferencia_id`) REFERENCES `transferencias` (`id`),
  CONSTRAINT `FKd88rnlc3a671l667u96y1b45b` FOREIGN KEY (`producto_id`) REFERENCES `productos` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Tabla: ventas
CREATE TABLE `ventas` (
`id` bigint NOT NULL AUTO_INCREMENT,
  `cantidad` decimal(14,3) NOT NULL,
  `confirmada` datetime(6) DEFAULT NULL,
  `creada` datetime(6) NOT NULL,
  `estado` enum('BORRADOR','CONFIRMADA') COLLATE utf8mb4_unicode_ci NOT NULL,
  `numero_comprobante` varchar(100) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `observacion` varchar(500) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `precio_unitario` decimal(14,2) NOT NULL,
  `total` decimal(26,2) NOT NULL,
  `deposito_id` bigint NOT NULL,
  `producto_id` bigint NOT NULL,
  `usuario_id` bigint DEFAULT NULL,
  `cliente_id` bigint DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `FK8vbjapbj3e8rnj2dbaf1un89k` (`deposito_id`),
  KEY `FKm2vj8hr3u07dh7lf45hq7tman` (`producto_id`),
  KEY `FKco9r9xjcdqtgd4nvnnolsr6ei` (`usuario_id`),
  KEY `FK4dgjhccl2uuo8swmxlxb4ipb5` (`cliente_id`),
  CONSTRAINT `FK4dgjhccl2uuo8swmxlxb4ipb5` FOREIGN KEY (`cliente_id`) REFERENCES `clientes` (`id`),
  CONSTRAINT `FK8vbjapbj3e8rnj2dbaf1un89k` FOREIGN KEY (`deposito_id`) REFERENCES `depositos` (`id`),
  CONSTRAINT `FKco9r9xjcdqtgd4nvnnolsr6ei` FOREIGN KEY (`usuario_id`) REFERENCES `usuarios` (`id`),
  CONSTRAINT `FKm2vj8hr3u07dh7lf45hq7tman` FOREIGN KEY (`producto_id`) REFERENCES `productos` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Tabla: compras_detalles
CREATE TABLE `compras_detalles` (
`id` bigint NOT NULL AUTO_INCREMENT,
  `cantidad` decimal(14,3) NOT NULL,
  `costo_unitario` decimal(14,2) NOT NULL,
  `subtotal` decimal(26,2) NOT NULL,
  `compra_id` bigint NOT NULL,
  `producto_id` bigint NOT NULL,
  PRIMARY KEY (`id`),
  KEY `FKnh214xmdog1hmmt03isq45l0i` (`compra_id`),
  KEY `FK3otvyak6obfnc1qt9fo03vqbl` (`producto_id`),
  CONSTRAINT `FK3otvyak6obfnc1qt9fo03vqbl` FOREIGN KEY (`producto_id`) REFERENCES `productos` (`id`),
  CONSTRAINT `FKnh214xmdog1hmmt03isq45l0i` FOREIGN KEY (`compra_id`) REFERENCES `compras` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Tabla: cuentas_corrientes_movimientos
CREATE TABLE `cuentas_corrientes_movimientos` (
`id` bigint NOT NULL AUTO_INCREMENT,
  `concepto` varchar(180) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `fecha` datetime(6) NOT NULL,
  `importe` decimal(14,2) NOT NULL,
  `medio_pago` varchar(30) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `referencia` varchar(100) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `tipo` enum('CARGO','PAGO') COLLATE utf8mb4_unicode_ci NOT NULL,
  `cliente_id` bigint NOT NULL,
  `venta_id` bigint DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `FKd90eghwwwufo42b1i5gmjhwh5` (`cliente_id`),
  KEY `FK2qmlsnkrsik2k29vsno2f6h9w` (`venta_id`),
  CONSTRAINT `FK2qmlsnkrsik2k29vsno2f6h9w` FOREIGN KEY (`venta_id`) REFERENCES `ventas` (`id`),
  CONSTRAINT `FKd90eghwwwufo42b1i5gmjhwh5` FOREIGN KEY (`cliente_id`) REFERENCES `clientes` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Tabla: cuentas_pagar_movimientos
CREATE TABLE `cuentas_pagar_movimientos` (
`id` bigint NOT NULL AUTO_INCREMENT,
  `concepto` varchar(180) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `fecha` datetime(6) NOT NULL,
  `importe` decimal(14,2) NOT NULL,
  `medio_pago` varchar(30) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `referencia` varchar(100) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `tipo` enum('CARGO','PAGO') COLLATE utf8mb4_unicode_ci NOT NULL,
  `compra_id` bigint DEFAULT NULL,
  `proveedor_id` bigint NOT NULL,
  PRIMARY KEY (`id`),
  KEY `FKca8evvcvvl993va8pat61yefx` (`compra_id`),
  KEY `FKcymgcw96cmj1jps2n6hexpnr1` (`proveedor_id`),
  CONSTRAINT `FKca8evvcvvl993va8pat61yefx` FOREIGN KEY (`compra_id`) REFERENCES `compras` (`id`),
  CONSTRAINT `FKcymgcw96cmj1jps2n6hexpnr1` FOREIGN KEY (`proveedor_id`) REFERENCES `proveedores` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Tabla: ventas_detalles
CREATE TABLE `ventas_detalles` (
`id` bigint NOT NULL AUTO_INCREMENT,
  `cantidad` decimal(14,3) NOT NULL,
  `precio_unitario` decimal(14,2) NOT NULL,
  `subtotal` decimal(26,2) NOT NULL,
  `producto_id` bigint NOT NULL,
  `venta_id` bigint NOT NULL,
  PRIMARY KEY (`id`),
  KEY `FKf0c4lggyj5vg4yn3igwojj1mm` (`producto_id`),
  KEY `FK4t081tfcwcj325jin7v4eppy0` (`venta_id`),
  CONSTRAINT `FK4t081tfcwcj325jin7v4eppy0` FOREIGN KEY (`venta_id`) REFERENCES `ventas` (`id`),
  CONSTRAINT `FKf0c4lggyj5vg4yn3igwojj1mm` FOREIGN KEY (`producto_id`) REFERENCES `productos` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Tabla: devoluciones
CREATE TABLE `devoluciones` (
`id` bigint NOT NULL AUTO_INCREMENT,
  `cantidad` decimal(14,3) NOT NULL,
  `creada` datetime(6) NOT NULL,
  `estado` enum('BORRADOR','PROCESADA') COLLATE utf8mb4_unicode_ci NOT NULL,
  `motivo` varchar(500) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `procesada` datetime(6) DEFAULT NULL,
  `tipo` enum('CLIENTE','PROVEEDOR') COLLATE utf8mb4_unicode_ci NOT NULL,
  `compra_id` bigint DEFAULT NULL,
  `usuario_id` bigint DEFAULT NULL,
  `venta_id` bigint DEFAULT NULL,
  `compra_detalle_id` bigint DEFAULT NULL,
  `venta_detalle_id` bigint DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `FKfy6ab48gj5w45cheljl49cxm1` (`compra_id`),
  KEY `FKk3rjrbkcqw2uww8remrng29as` (`usuario_id`),
  KEY `FKeyy4ck1vu9hjip1xk3gu8cs0q` (`venta_id`),
  KEY `FKabfm9k4ucytesg1k38q9gj1ue` (`compra_detalle_id`),
  KEY `FKjs133nki99b30jmvypcio86h` (`venta_detalle_id`),
  CONSTRAINT `FKabfm9k4ucytesg1k38q9gj1ue` FOREIGN KEY (`compra_detalle_id`) REFERENCES `compras_detalles` (`id`),
  CONSTRAINT `FKeyy4ck1vu9hjip1xk3gu8cs0q` FOREIGN KEY (`venta_id`) REFERENCES `ventas` (`id`),
  CONSTRAINT `FKfy6ab48gj5w45cheljl49cxm1` FOREIGN KEY (`compra_id`) REFERENCES `compras` (`id`),
  CONSTRAINT `FKjs133nki99b30jmvypcio86h` FOREIGN KEY (`venta_detalle_id`) REFERENCES `ventas_detalles` (`id`),
  CONSTRAINT `FKk3rjrbkcqw2uww8remrng29as` FOREIGN KEY (`usuario_id`) REFERENCES `usuarios` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
