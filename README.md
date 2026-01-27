# Auth Service (simple)

Servicio de autenticación JWT sencillo para microservicios. Solo usa access tokens (sin refresh), con registro, login y cambio de contraseña.

![Build](https://img.shields.io/badge/build-manual-lightgrey)
![Java](https://img.shields.io/badge/java-21-blue)
![Spring](https://img.shields.io/badge/spring%20boot-3.5.x-brightgreen)

## Requisitos
- Java 21
- PostgreSQL

## Configuración
Edita `src/main/resources/application.properties`:
- `spring.datasource.url`, `spring.datasource.username`, `spring.datasource.password`
- `jwt.secret` (mínimo 32 caracteres, cámbialo por uno fuerte)
- `jwt.expiration-ms` (ms de vigencia del token, por defecto 86,400,000 = 24h)

## Ejecutar
```bash
./mvnw spring-boot:run
```

## Modelo de usuario
- username (único)
- email (único)
- nombreCompleto
- password (cifrada con BCrypt)
- roles (USER por defecto)

## Endpoints

### Registro
`POST /api/auth/register`
```json
{
  "username": "juan",
  "email": "juan@mail.com",
  "nombreCompleto": "Juan Pérez",
  "password": "secreto123"
}
```
Respuesta:
```json
{
  "username": "juan",
  "message": "Registro exitoso",
  "token": "<jwt>"
}
```

### Login
`POST /api/auth/login`
```json
{
  "username": "juan",
  "password": "secreto123"
}
```
Respuesta igual al registro (devuelve token).

### Cambiar contraseña
`POST /api/auth/change-password`
Header: `Authorization: Bearer <token>`
```json
{
  "currentPassword": "secreto123",
  "newPassword": "nuevoSecreto456"
}
```
Respuesta: `204 No Content`

## Errores
Respuestas con formato consistente:
```json
{
  "timestamp": "2026-01-26T15:22:10.123Z",
  "status": 400,
  "error": "Bad Request",
  "message": "Validación fallida",
  "path": "/api/auth/register",
  "fieldErrors": [
    { "field": "username", "message": "El nombre de usuario es obligatorio" }
  ]
}
```

## Notas de seguridad
- Usa un `jwt.secret` largo y aleatorio en producción.
- Los tokens son JWT HS256; cada petición debe llevar `Authorization: Bearer <token>`.
- No hay refresh token: el cliente vuelve a hacer login cuando expire el token.
