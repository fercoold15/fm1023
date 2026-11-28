# Agente Especialista Full-Stack del Proyecto Farmacia Paz (`fm1023` + `Farmacia_Paz`)

Este documento define la arquitectura completa, el modelo de dominio, los flujos de negocio, la integración Frontend-Backend, las convenciones de código y las reglas de mantenimiento del ecosistema **Farmacia Paz**:
- **Backend (`fm1023`):** `C:\Users\alber\proyectos\fm1023` (Spring Boot 3.0.7 / Java 17)
- **Frontend (`Farmacia_Paz`):** `C:\Users\alber\proyectos\proyecto_farmacia\Farmacia_Paz` (Angular 17 / PrimeNG 17)

Todo agente o desarrollador que trabaje en este proyecto debe seguir estas directrices.

---

## 1. Resumen y Stack Tecnológico

### 1.1. Backend (`fm1023` - `jad:farmacy`)
- **Lenguaje y Runtime:** Java 17 (`C:\Program Files\Java\jdk-17`)
- **Framework Base:** Spring Boot `3.0.7` (Spring Web, Spring Data JPA / Hibernate 6, Spring Security, Bean Validation)
- **Gestor de Construcción:** Apache Maven (`C:\apache-maven-3.8.4` o `./mvnw.cmd`)
- **Base de Datos:** MySQL 8 (`mysql-connector-j`, dialecto `MySQL8Dialect`), desplegada en **Railway** (`monorail.proxy.rlwy.net:47562`) y soportada en local.
- **Seguridad:** Autenticación stateless basada en tokens **JWT** (`io.jsonwebtoken:jjwt 0.11.5`) y `BCryptPasswordEncoder`.
- **Documentación Interactiva:** OpenAPI 3 / Swagger UI (`springdoc-openapi-starter-webmvc-ui 2.3.0`).
- **Configuración del Servidor (`src/main/resources/application.properties`):**
  - **Puerto:** `8005`
  - **Context Path:** `/paz-farmacy`
  - **URL Base Local:** `http://localhost:8005/paz-farmacy`
  - **Swagger UI:** `http://localhost:8005/paz-farmacy/swagger-ui/index.html`

### 1.2. Frontend (`Farmacia_Paz` - `yulxak-se-web`)
- **Ruta del Repositorio:** `C:\Users\alber\proyectos\proyecto_farmacia\Farmacia_Paz`
- **Framework:** Angular `17.0` (Standalone Components, Signals `signal()` / `computed()`, Angular SSR `@angular/ssr`)
- **Gestor de Paquetes:** `yarn` / `npm` (Node.js)
- **UI y Estilos:** PrimeNG `17.18.6`, PrimeFlex `3.3.1`, PrimeIcons `6.0.1`, SCSS.
- **Librerías Clave:**
  - `fast-xml-parser`: Construcción en cliente de XML DTE (`FACT`) y anulaciones (`GTAnulacionDocumento`) para SAT / Feel Guatemala.
  - `ngx-barcode6` + `html-to-image`: Generación y descarga en PNG de códigos de barras para productos.
  - `typescript-cookie` + `jwt-decode`: Almacenamiento del JWT en la cookie `access-token` y metadatos del usuario en `localStorage.getItem('userData')`.
  - `moment-timezone`: Manejo de fechas en zona horaria `America/Guatemala`.
  - `exceljs`, `file-saver`, `jspdf`: Exportación de reportes y documentos.
- **Configuración de Entornos (`src/environments/`):**
  - `environment.ts` / `environment.development.ts`:
    - **Producción (Railway):** `apiUrl: 'https://fm1023-production.up.railway.app/paz-farmacy/'`
    - **Local contra Backend Local:** `apiUrl: 'http://localhost:8005/paz-farmacy/'` *(Nota: siempre debe terminar con `/` porque `ApiService` concatena `${this.apiUrl}${path}`)*.
  - Credenciales FEL (`environment.fel`): `prefijo`, `llaveApi`, `nitEmisor` (`37524445`), `usuarioFirma`, `llaveFirma`.

---

## 2. Arquitectura por Capas

### 2.1. Estructura del Backend (`src/main/java/jad/farmacy`)

```text
src/main/java/jad/farmacy/
├── Fm1023Application.java          # Clase principal (@SpringBootApplication + @OpenAPIDefinition)
├── Bootstrap/
│   └── RoleSeeder.java             # Seeder automático de roles al iniciar la aplicación
├── configurations/
│   ├── ApplicationConfiguration.java # Beans de Auth (UserDetailsService, BCrypt, AuthManager, RestTemplate)
│   ├── GlobalResponse.java         # Envoltorio estándar de respuestas JSON (statusCode, status, message, reply)
│   ├── JwtAuthenticationFilter.java# Filtro que valida el JWT e inyecta store, userID y rol en el request
│   ├── SecurityConfiguration.java  # Configuración de Spring Security FilterChain y CORS
│   └── WebConfig.java              # Filtro global CORS permisivo (*)
├── controller/                     # Capa de exposición REST (@RestController)
├── Service/                        # Capa de lógica de negocio (@Service)
├── Repository/                     # Capa de persistencia Spring Data (@Query nativas y JPQL)
│   └── Proyections/                # Interfaces de proyección (ITotalSellings, ITotalOutgoings)
├── Entity/                         # Entidades JPA mapeadas a tablas MySQL en MAYÚSCULAS
├── dto/                            # Objetos de transferencia de entrada (New*, Update*, Login*, etc.)
│   └── Responses/                  # DTOs de respuesta específicos (LoginResponse)
└── Exceptions/                     # Excepciones de dominio (*NotFoundException) y GlobalExceptionHandler
```

### 2.2. Estructura del Frontend (`src/app`)

```text
src/app/
├── app.config.ts                   # Configuración global: Router, HttpClient con interceptores, Locale 'es-GT'
├── app.routes.ts                   # Rutas raíz: '/auth' (público) y '/dashboard' (protegido por tokenGuard)
├── core/
│   ├── guards/                     # tokenGuard (valida JWT en cookie 'access-token') y publicGuard
│   ├── helpers/
│   │   ├── fel-xml-helper.ts       # Construye XML DTE FACT para SAT (calcula IVA 12% o exento, mapea sucursal)
│   │   └── fel-xml-anulacion.ts    # Construye XML GTAnulacionDocumento
│   ├── interceptors/
│   │   ├── token.interceptor.ts    # Si la petición lleva checkToken(), inyecta 'Authorization: Bearer <token>'
│   │   └── fel-token.interceptor.ts# Interceptor para token de consultas FEL
│   ├── interfaces/                 # GeneralResponse<T> (statusCode, status, message, reply), Login, etc.
│   └── services/
│       ├── api.service.ts          # Cliente HTTP genérico (getAll, getById, post, postFel, update, delete)
│       ├── auth.service.ts         # Login contra 'POST auth/login' y estado reactivo con Signals
│       ├── token.service.ts        # Gestión de cookie 'access-token', decodificación JWT y logout
│       └── toast.service.ts        # Notificaciones con PrimeNG MessageService
├── public/
│   └── pages/login/                # Pantalla de inicio de sesión (guarda cookie y localStorage 'userData')
└── private/
    ├── private.routes.ts           # Rutas internas bajo '/dashboard' con LayoutComponent y SidebarComponent
    ├── components/                 # sidebar (menú filtrado por rol SUPER_ADMIN / USER), toolbar, footer
    ├── models/                     # Interfaces TypeScript de dominio (Product, ProductNew, Selling, Bill, Patient...)
    ├── services/                   # Servicios con Signals (ProductsService, SellingService, FelsService, BillsService, PatientsService, StoreService, SuppliersService, UserService, CashierClosureService)
    └── pages/                      # Componentes de página de cada módulo de la farmacia
```

---

## 3. Mapa de Integración Frontend <-> Backend por Módulo

| Módulo en UI (Sidebar) | Ruta Frontend | Componente / Servicio Angular | Endpoints Backend (`fm1023`) |Tabla(s) MySQL |
| :--- | :--- | :--- | :--- | :--- |
| **Login** | `/auth/login` | `LoginComponent` / `AuthService` | `POST /auth/login` | `USERS`, `ROLES`, `STORES` |
| **Inicio (Alertas)** | `/dashboard` | `HomeComponent` / `ProductsService` | `GET /products/ProductsLowStock`<br>`GET /products/ProductsExpiring` | `PRODUCTS`, `STORES`, `SUPPLIERS` |
| **Tiendas** | `/dashboard/tiendas` | `TiendasComponent` / `StoreService` | `GET /stores`<br>`POST /stores`<br>`PUT /stores` | `STORES` |
| **Proveedores** | `/dashboard/proveedores` | `ProveedoresComponent` / `SuppliersService` | `GET /suppliers`<br>`POST /suppliers`<br>`PUT /suppliers`<br>`DELETE /suppliers/{id}` | `SUPPLIERS` |
| **Clientes Mayoreo** | `/dashboard/clientes-mayoreo` | `ClientesMayoreoComponent` / `WholesaleClientsService` | `GET /clientes-mayoreo`<br>`GET /clientes-mayoreo/byNit/{nit}`<br>`POST /clientes-mayoreo`<br>`PUT /clientes-mayoreo`<br>`DELETE /clientes-mayoreo/{id}` | `CLIENTES_MAYOREO` |
| **Productos (Inventario)** | `/dashboard/products` | `ProductsComponent` / `ProductsService` | `GET /products`<br>`POST /products`<br>`PUT /products`<br>`DELETE /products/{id}`<br>`GET /products/byCode/{code}` | `PRODUCTS` |
| **Pacientes (Clínica)** | `/dashboard/patients`<br>`/dashboard/patients/:patientId` | `PatientsComponent`<br>`PatientsHistoryComponent`<br>`PatientsService` | `GET /patients`, `GET /patients/{id}`<br>`POST /patients`, `PUT /patients`<br>`GET /historical-visits/byPatient/{id}`<br>`POST /historical-visits` | `PATIENTS`, `HISTORICAL_VISITS` |
| **Ventas y POS FEL** | `/dashboard/ventas`<br>`/dashboard/ventas/nueva` | `VentasComponent`<br>`VentasNewComponent`<br>`SellingService`, `FelsService` | `GET /sellings/sellingsPerDay/{day}`<br>`GET /sellings/{id}`<br>`POST /sellings`<br>`DELETE /sellings/{id}`<br>`POST /fel/certificar`, `POST /fel/anular` | `SELLINGS`, `SELLING_DETAILS`, `PRODUCTS` |
| **Gastos** | `/dashboard/bills` | `BillsComponent` / `BillsService` | `GET /outgoings`<br>`POST /outgoings`<br>`PUT /outgoings`<br>`DELETE /outgoings/{id}` | `OUTGOINGS` |
| **Usuarios** | `/dashboard/users` | `UsersComponent` / `UserService` | `GET /users`<br>`POST /auth/signup` | `USERS`, `ROLES` |
| **Reportes (Ventas)** | `/dashboard/reports` | `ReportsComponent`<br>`ReportsService`, `ExcelService` | `GET /sellings/report`<br>`GET /sellings/{id}` | `SELLINGS`, `SELLING_DETAILS`, `STORES`, `USERS` |
| **Cierre de Caja** | `/dashboard/cashier-closure` | `CashierClosureComponent`<br>`CashierClosureService`, `BillsService` | `POST /sellings/totalSellings`<br>`POST /outgoings/totalOutgoings` | `SELLINGS`, `OUTGOINGS`, `ACCOUNTING` |

*(Nota: En el frontend existen páginas heredadas de una plantilla previa de cobro eléctrico como `clients`, `niss`, `cantones`, `params`, `receipts`; estas no forman parte del flujo activo en `SidebarComponent` de Farmacia Paz. Además, toda ruta activa bajo `/dashboard` debe estar registrada en 3 lugares: `private.routes.ts`, `sidebar.component.ts` y la lista `items` de `core/guards/token.guard.ts`).*

---

## 4. Funcionamiento de los Flujos Críticos de Negocio

### 4.1. Autenticación JWT, Cookies y Filtrado por Sucursal
1. **Login:**
   - El frontend envía `{ email, password }` a `POST /paz-farmacy/auth/login`.
   - El backend devuelve `GlobalResponse` con `LoginResponse` (`token`, `expiresIn`, `role`, `user`).
   - El frontend guarda el JWT en la cookie `access-token` (`TokenService.saveTokens`) y el objeto completo en `localStorage.setItem('userData', ...)`.
   - En cada petición que invoca `checkToken()`, `tokenInterceptor` adjunta el header `Authorization: Bearer <token>`.
2. **Inyección de Atributos en Backend (`JwtAuthenticationFilter`):**
   - El token incluye 3 claims personalizados: `store` (ID de tienda), `userID` y `rol` (`1 = USER`, `2 = ADMIN`, `3 = SUPER_ADMIN`).
   - `JwtAuthenticationFilter` los inyecta en `HttpServletRequest` (`request.setAttribute("store", ...)`, `request.setAttribute("rol", ...)`).
   - En `GET /products` y `GET /outgoings`, si `rol == 1` (`USER`), el backend filtra solo los registros de la sucursal del usuario; si `rol != 1` (`SUPER_ADMIN`), devuelve todas las sucursales.

### 4.2. Lógica Multi-Unidad de Inventario (Cajas, Blísters y Pastillas) — Datos Reales de Producción
- **Almacenamiento en Base de Datos (`PRODUCTS.QUANTITY`):**
  - En producción `IS_PILL_TYPE` siempre se guarda en `1` (`true`).
  - El stock (`QUANTITY`) siempre se guarda en la **unidad mínima de venta habilitada**:
    - Si `sellByPill == true`: `QUANTITY` representa el total de **pastillas/cápsulas** (`cajas * blistersPerBox * billsPerBlister`).
    - Si `sellByBlister == true` y `sellByPill == false`: `QUANTITY` representa el total de **blísters/sobres/individuales** (`cajas * blistersPerBox`).
    - Si solo `sellByBox == true`: `QUANTITY` representa el total de **cajas/frascos**.
- **Las 5 Combinaciones Reales de Venta en Producción (`PRODUCTS`):**
  1. **Caja + Blíster + Pastilla (`SELL_BY_BOX=1, SELL_BY_BLISTER=1, SELL_BY_PILL=1`):** Ej. *Fenodol (`ID=231`)* con `BLISTERS_PER_BOX=3, BILLS_PER_BLISTER=10, QUANTITY=42` (1 caja, 1 blíster y 2 pastillas).
  2. **Caja + Blíster/Sobre (`SELL_BY_BOX=1, SELL_BY_BLISTER=1, SELL_BY_PILL=0`):** Ej. *Clevium 10 sobres (`ID=73`)* con `BLISTERS_PER_BOX=10, BILLS_PER_BLISTER=0, QUANTITY=13` (1 caja y 3 sobres).
  3. **Solo Caja (`SELL_BY_BOX=1, SELL_BY_BLISTER=0, SELL_BY_PILL=0`):** Ej. *Cross p.v.p suspensión (`ID=21`)* con `BLISTERS_PER_BOX=0, BILLS_PER_BLISTER=0, QUANTITY=45` (45 cajas/frascos).
  4. **Solo Blíster / Individual sin Caja (`SELL_BY_BOX=0, SELL_BY_BLISTER=1, SELL_BY_PILL=0`):** Muy usado en productos de consumo (compotas, leches, shampoos, pastas dentales con `BLISTERS_PER_BOX=1`, o `Pedialyte ID=312` con `BLISTERS_PER_BOX=24`, o `Zorritone ID=1534` con `BLISTERS_PER_BOX=500`) donde el precio de venta se guarda en `PRICE_PER_BLISTER` y se vende con `sellingUnit = "blister"`.
  5. **Blíster + Pastilla sin Caja (`SELL_BY_BOX=0, SELL_BY_BLISTER=1, SELL_BY_PILL=1`) o Solo Pastilla (`SELL_BY_BOX=0, SELL_BY_BLISTER=0, SELL_BY_PILL=1`):** Ej. *Lansoprazol (`ID=1632`)* con `BLISTERS_PER_BOX=5, BILLS_PER_BLISTER=10`.
- **Sucursales Reales en Producción (`STORES`):**
  - `STORE_ID = 1`: `Farmacia Cafetería` (`Momostenango`)
  - `STORE_ID = 9`: `Farmacia 2` (`Farmacia despensa`) — **Sucursal Ancla / Matriz de Precios y Catálogo**
  - `STORE_ID = 10`: `Bodega cafeteria` (`Cafeteria flipper`)
  - `STORE_ID = 11`: `Farmacia San Bartolo` (`San Bartolo`)
- **Regla de Sincronización y Replicación Automática desde `STORE_ID = 9` (Sucursal Ancla):**
  - La tienda `9` (`Farmacia 2`) es la sucursal base para precios y datos maestros de productos.
  - Cada vez que se **agrega** (`POST /products` -> `ProductService.addProduct`) o se **actualiza** (`PUT /products` -> `ProductService.updateProduct`) un producto de `STORE_ID = 9`, el backend ejecuta automáticamente:
    1. `ProductRepository.replicateNewProductFromStore9(productId)`: Si el `QR_CODE` aún no existe en alguna de las demás sucursales de la tabla `STORES` (`STORE_ID <> 9`), inserta automáticamente el producto en esa sucursal con inventario limpio (`QUANTITY = 0`, `EXPIRATION_DATE = NULL`, `LOTE = NULL`, `SHELF = NULL`) y todos los datos maestros/precios de la tienda `9`.
    2. `ProductRepository.syncProductFromStore9(productId)`: Actualiza en todas las demás sucursales (`STORE_ID <> 9`) todos los productos que compartan el mismo `QR_CODE`, sincronizando:
       - Nombres y catálogo: `PRODUCT_NAME`, `COMERCIAL_NAME`, `DESCRIPTION`, `PRESENTATION`, `BRAND`, `TYPE`, `SUPPLIER_ID`.
       - Precios e impuestos: `SELL_PRICE`, `BUY_PRICE`, `WHOLESALE_PRICE`, `PRICE_PER_BLISTER`, `PRICE_PER_PILL`, `IVA_EXCLUSION`.
       - Configuración de unidades: `BLISTERS_PER_BOX`, `BILLS_PER_BLISTER`, `SELL_BY_BOX`, `SELL_BY_BLISTER`, `SELL_BY_PILL`, `IS_PILL_TYPE`.
  - Se conservan intactos los campos de inventario local de cada sucursal: `QUANTITY`, `EXPIRATION_DATE`, `LOTE`, `SHELF`, `STORE_ID` y `STATUS`.
  - *(Nota de BD: Los Stored Procedures antiguos en MySQL no deben modificarse ni son necesarios para la operación diaria porque el backend ya lo hace en línea en cada `POST /products` y `PUT /products` de la tienda 9).*
- **Visualización en Frontend (`quantityProducts` en `ProductsComponent`, `HomeComponent`, `VentasNewComponent`):**
  - Descompone `QUANTITY` usando división entera (`Math.floor`) y módulo (`%`) entre `BLISTERS_PER_BOX` y `BILLS_PER_BLISTER` para mostrar en pantalla:
    `Cajas/paquetes: X | Blisters/sobres: Y | Pastillas/cápsulas: Z`.
  - **OJO (Bug detectado con datos de producción):** Actualmente `quantityProducts()` solo evalúa ramas donde `SELL_BY_BOX == true`. Para los cientos de productos en producción con `SELL_BY_BOX = 0` (casos 4 y 5 anteriores), `quantityProducts()` devuelve cadena vacía `""`.
- **Nota sobre Mayúsculas/Minúsculas en Modelos de Producto:**
  - `GET /products` y `GET /products/ProductsLowStock` usan `@Query(nativeQuery = true)` devolviendo `List<Map<String, Object>>`, por lo que las llaves JSON llegan en **MAYÚSCULAS** (`PRODUCT_ID`, `PRODUCT_NAME`, `QUANTITY`, `BLISTERS_PER_BOX`, `SELL_BY_PILL`, etc., mapeadas en el modelo `ProductNew` del frontend).
  - En cambio, `GET /products/byCode/{code}` y `GET /products/ProductsExpiring` devuelven entidades JPA `List<Product>`, por lo que las llaves JSON llegan en **camelCase** (`id`, `productName`, `quantity`, `blisterPerBox`, `sellByPill`, mapeadas en el modelo `Product` del frontend).

### 4.3. Flujo Completo de Facturación Electrónica FEL y Precios de Mayoreo en Ventas (`VentasNewComponent` + `FelsService` + `WholesaleClientsService`)
1. **Consulta de Receptor (NIT / CUI / CF) y Clientes de Mayoreo (`CLIENTES_MAYOREO`):**
   - El catálogo de clientes preferenciales se administra en `/dashboard/clientes-mayoreo` (visible para `SUPER_ADMIN`), almacenando `CLIENTE_MAYOREO_ID`, `NIT` (NIT o CUI) y `NOMBRE` en la tabla `CLIENTES_MAYOREO`.
   - En Nueva Venta (`/dashboard/ventas/nueva`), cuando el vendedor ingresa un NIT o CUI y presiona **Consultar** (`searchNIT()`):
     - Primero consulta `GET /clientes-mayoreo/byNit/{nit}`.
     - Si el cliente existe en `CLIENTES_MAYOREO`, activa `isWholesaleClient = true`, muestra la etiqueta `"Cliente Mayoreo - Precio al Mayoreo Activo"` y **recalcula automáticamente todos los productos del carrito** aplicando `WHOLESALE_PRICE` (si `WHOLESALE_PRICE > 0`) para ventas por **Caja (`box`)** y por **Individual (`blister` cuando `SELL_BY_BOX == false`)**. Si `WHOLESALE_PRICE == 0`, conserva el precio normal.
     - Si se limpia el campo o se consulta `CF`, desactiva `isWholesaleClient` y recalcula el carrito a precios normales.
     - Al guardar la venta (`POST /sellings`), envía `wholesale: this.isWholesaleClient` a `SellingService.addSelling` para que `SELLING_DETAILS.TOTAL` también registre el precio al mayoreo.
   - Si además el NIT existe en SAT, `FelsService.consultarNit(nit)` consulta `https://consultareceptores.feel.com.gt/rest/action` para obtener el nombre oficial del receptor para el DTE. Si se deja vacío, usa `CF` (`CONSUMIDOR FINAL`).
2. **Construcción del XML DTE (`fel-xml-helper.ts`):**
   - `buildFacturaXML(sellingInfo)` genera el XML `dte:GTDocumento` (`FACT` en `GTQ`).
   - Calcula IVA (`12%`) o exención (`CodigoUnidadGravable = 2` y frase escenario `9`, tipo `4`) según `isIvaExclusion` (`isGeneric` en el formulario de producto).
   - Selecciona los datos del establecimiento según la tienda del usuario logueado (`userData.user.store.id`):
     - `storeId === 1`: Establecimiento `2` (`FARMACIA DE PAZ`, `2 AVENIDA 1 A-003 ZONA 1`).
     - `storeId === 9`: Establecimiento `3` (`FARMACIA DE PAZ 2`, `2 CALLE BARRIO SANTA ANA LOCAL 4 ZONA 1`).
     - *(Nota de negocio: `storeId === 11` está comentado intencionalmente porque en SAT/Feel solo están habilitados esos establecimientos para facturar).*
3. **Firma y Certificación:**
   - El frontend convierte el XML a Base64 y llama a `https://signer-emisores.feel.com.gt/sign_solicitud_firmas/firma_xml`.
   - Con el XML firmado, llama al backend `POST /paz-farmacy/fel/certificar` enviando los headers `usuario`, `llave`, `identificador`.
4. **Guardado de Referencia FEL (UUID) en `SELLINGS.XML` y Descarga de PDF:**
   - **Sí se guarda el UUID en cada venta facturada:** cuando Feel certifica el DTE, el frontend construye una cadena de 7 campos separados por pipes `|`:
     `uuid|serie|numero|fechaCertificacion|fechaEmisionDte|nitEmisor|receiverNit`
     (ej. en prod: `BB037338-FDA0-4ACF-BD45-EE8525C8BD29|BB037338|4255140559|2026-11-27T18:38:50-06:00|2026-11-27T10:00:00-06:00|37524445|CF`)
     y la guarda en la columna `XML` de la tabla `SELLINGS` (`POST /paz-farmacy/sellings`). Si la venta no se factura (`deseaFacturar = false`), `XML` se guarda vacío `""`.
   - Finalmente descarga y abre el PDF oficial desde `https://report.feel.com.gt/ingfacereport/ingfacereport_documento?uuid=${uuid}`.
5. **Reimpresión y Anulación (`VentasComponent`):**
   - En el historial de ventas, si la venta tiene referencia FEL en `xml`, permite **Reimprimir PDF** o **Anular Factura FEL** (construye `GTAnulacionDocumento` con `buildAnulacionXML`, lo firma con `es_anulacion: 'S'` y lo envía a `POST /paz-farmacy/fel/anular`).

---

## 5. Backlog Técnico y Puntos de Atención (Frontend + Backend)

Al dar mantenimiento o implementar mejoras, ten presentes estos puntos detectados en el análisis cruzado:

1. **Mapeo del Campo `xml` / `XML` en Ventas (`NewSelling.java` vs `VentasNewComponent.ts`):**
   - Verificar que Jackson serialice/deserialice correctamente el atributo `xml` enviado por Angular hacia `NewSelling` y `Selling` (`getXML()` / `setXML()`).
2. **Bug al Actualizar Total de Gastos (`OutgoingService.java:93`):**
   - `BillsComponent.sendEdit()` envía `total: amount * value` a `PUT /outgoings`, pero `OutgoingService.updateOutgoing` hace `outgoing.setTotal(outgoing.getTotal())` (dejándolo en `0.0`) en lugar de `outgoing.setTotal(updateOutgoing.getTotal())`.
3. **Pérdida de `ivaExclusion` al Sumar/Restar Stock en `ProductsComponent.ts`:**
   - En `addProductSubmit()` (línea 646) y `substractProductSubmit()` (línea 753) de `ProductsComponent.ts`, el objeto `arrayData` enviado a `PUT /products` no incluye `ivaExclusion: this.productSelected[0].IVA_EXCLUSION`, lo que reinicia `ivaExclusion` a `false` cuando se suma o resta stock rápido.
4. **Endpoints de Usuarios Faltantes en Backend (`UsersComponent.ts` / `UserService.ts`):**
   - El frontend tiene botones y métodos para cambiar contraseña (`POST /user/changePassword`) y eliminar usuario (`DELETE /user/{id}`), pero `UserController.java` en el backend solo tiene `GET /users` y `GET /users/me`.
5. **Relación `@OneToOne` en `User.java:41`:**
   - En `User.java`, `role` está anotado como `@OneToOne(cascade = CascadeType.REMOVE)`. Debe cambiarse a `@ManyToOne` para evitar restricciones `UNIQUE` en `role_id` o que al eliminar un usuario se elimine el rol de la tabla `ROLES`.
6. **Guardado de Cierre de Caja (`CashierClosureComponent.ts` vs `AccountingController.java`):**
   - `CashierClosureComponent` consulta correctamente los totales del día en `POST /sellings/totalSellings` y `POST /outgoings/totalOutgoings`, pero al guardar (`postCashierClosure`) apunta a un endpoint heredado `POST /cash-register` en lugar de `POST /accounting`.
7. **Edición de Visitas Históricas (`PatientsHistoryComponent.ts:132`):**
   - El método `sendEdit()` en `PatientsHistoryComponent.ts` está comentado, aunque el backend ya soporta `PUT /historical-visits/{id}`.
8. **Transaccionalidad en Ventas (`SellingService.java`):**
   - Agregar `@Transactional` en `addSelling` y `cancelSelling` para garantizar atomicidad al descontar/restaurar stock.
