---
name: farmacy-maintenance
description: >-
  Guía operativa y runbook Full-Stack para levantar el backend fm1023 (Spring Boot)
  y el frontend Farmacia_Paz (Angular 17), conectarlos entre sí o con Railway, y aplicar mejoras o mantenimiento.
---

# Mantenimiento y Ejecución Full-Stack de Farmacia Paz (`fm1023` + `Farmacia_Paz`)

Utiliza este skill cuando el usuario pida levantar el entorno completo (Backend Spring Boot + Frontend Angular), alternar entre Railway y entorno local, o implementar mejoras Full-Stack.

## 1. Cómo Levantar el Backend (`fm1023`)

- **Ruta:** `C:\Users\alber\proyectos\fm1023`
- **JDK 17:** `C:\Program Files\Java\jdk-17`
- **Maven:** `C:\apache-maven-3.8.4\bin\mvn.cmd`
- **Base de Datos:** Configurada en `src/main/resources/application.properties` apuntando a Railway (`monorail.proxy.rlwy.net:47562/railway`).
- **Comando de ejecución:**
  ```powershell
  C:\apache-maven-3.8.4\bin\mvn.cmd spring-boot:run
  ```
  *(Ejecutar con `BypassSandbox: true` e `IsDaemon: true`).*
- **URL Base Local:** `http://localhost:8005/paz-farmacy`
- **Swagger UI:** `http://localhost:8005/paz-farmacy/swagger-ui/index.html`

## 2. Cómo Levantar el Frontend (`Farmacia_Paz` - Angular 17)

- **Ruta:** `C:\Users\alber\proyectos\proyecto_farmacia\Farmacia_Paz`
- **Configuración de API (`src/environments/environment.development.ts`):**
  - Para apuntar al backend de producción en Railway:
    ```typescript
    apiUrl: 'https://fm1023-production.up.railway.app/paz-farmacy/',
    ```
  - Para apuntar al backend corriendo en local (`localhost:8005`):
    ```typescript
    apiUrl: 'http://localhost:8005/paz-farmacy/',
    ```
  *(Importante: conservar siempre la barra final `/` en `apiUrl`).*
- **Comando para levantar el servidor de desarrollo Angular (`http://localhost:4200`):**
  ```powershell
  npm start
  ```
  *(o `npx ng serve`, ejecutado desde `C:\Users\alber\proyectos\proyecto_farmacia\Farmacia_Paz` con `BypassSandbox: true` e `IsDaemon: true`).*

## 3. Checklist Full-Stack para Implementar Mejoras o Correcciones

1. **Backend (`C:\Users\alber\proyectos\fm1023`):**
   - Mantener `PhysicalNamingStrategyStandardImpl` en entidades (`@Table` y `@Column` explícitos).
   - Usar `ZoneId.of("UTC-6")` para fechas del servidor y `yyyy-MM-dd` en DTOs.
   - Retornar siempre `ResponseEntity<GlobalResponse>`.
2. **Frontend (`C:\Users\alber\proyectos\proyecto_farmacia\Farmacia_Paz`):**
   - Consumir endpoints mediante `ApiService` pasando `checkToken()` cuando el endpoint requiera el header `Authorization: Bearer <token>`.
   - Manejar el estado reactivo con Angular Signals (`signal`, `computed`) en los servicios de `src/app/private/services/`.
   - Respetar la conversión de inventario en `ProductsComponent` y `VentasNewComponent` (donde `QUANTITY` es el total en la unidad mínima habilitada).
