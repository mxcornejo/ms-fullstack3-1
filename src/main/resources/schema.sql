-- ================================================================
-- DDL - Sistema de Gestión de Pedidos - Tienda en Línea
-- Oracle Autonomous Database (ATP)
-- Ejecutar este script ANTES del primer arranque de la aplicación
-- ================================================================

-- ── Secuencias para IDs automáticos ─────────────────────────────
CREATE SEQUENCE PRODUCTO_SEQ
    START WITH 1
    INCREMENT BY 1
    NOCACHE
    NOCYCLE;

CREATE SEQUENCE USUARIO_SEQ
    START WITH 1
    INCREMENT BY 1
    NOCACHE
    NOCYCLE;

CREATE SEQUENCE PEDIDO_SEQ
    START WITH 1
    INCREMENT BY 1
    NOCACHE
    NOCYCLE;

-- ── Tabla USUARIOS ───────────────────────────────────────────────
CREATE TABLE USUARIOS (
    ID       NUMBER(19)    NOT NULL,
    USERNAME VARCHAR2(100) NOT NULL,
    PASSWORD VARCHAR2(255) NOT NULL,
    ROL      VARCHAR2(50)  NOT NULL,   -- ROLE_ADMIN | ROLE_CLIENTE
    EMAIL    VARCHAR2(150) NOT NULL,
    CONSTRAINT PK_USUARIOS    PRIMARY KEY (ID),
    CONSTRAINT UQ_USERNAME    UNIQUE (USERNAME),
    CONSTRAINT UQ_EMAIL       UNIQUE (EMAIL)
);

-- ── Tabla PRODUCTOS ──────────────────────────────────────────────
CREATE TABLE PRODUCTOS (
    ID          NUMBER(19)     NOT NULL,
    NOMBRE      VARCHAR2(200)  NOT NULL,
    DESCRIPCION VARCHAR2(500)  NOT NULL,
    PRECIO      NUMBER(10, 2)  NOT NULL,
    STOCK       NUMBER(10)     NOT NULL,
    CATEGORIA   VARCHAR2(100)  NOT NULL,
    CONSTRAINT PK_PRODUCTOS PRIMARY KEY (ID)
);

-- ── Tabla PEDIDOS ────────────────────────────────────────────────
CREATE TABLE PEDIDOS (
    ID           NUMBER(19)     NOT NULL,
    USUARIO_ID   NUMBER(19)     NOT NULL,
    PRODUCTO_ID  NUMBER(19)     NOT NULL,
    CANTIDAD     NUMBER(10)     NOT NULL,
    TOTAL        NUMBER(10, 2)  NOT NULL,
    ESTADO       VARCHAR2(50)   NOT NULL,  -- PENDIENTE | PROCESANDO | ENVIADO | ENTREGADO | CANCELADO
    FECHA_PEDIDO TIMESTAMP      NOT NULL,
    CONSTRAINT PK_PEDIDOS         PRIMARY KEY (ID),
    CONSTRAINT FK_PEDIDO_USUARIO  FOREIGN KEY (USUARIO_ID)  REFERENCES USUARIOS(ID),
    CONSTRAINT FK_PEDIDO_PRODUCTO FOREIGN KEY (PRODUCTO_ID) REFERENCES PRODUCTOS(ID)
);

-- ================================================================
-- Los datos iniciales (usuarios y productos) se cargan
-- automáticamente al arrancar la aplicación mediante DataInitializer
-- ================================================================
