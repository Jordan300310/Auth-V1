# Auth Service

Servicio de autenticación con JWT (access/refresh) pensado para arquitectura de microservicios.

![Build](https://img.shields.io/badge/build-manual-lightgrey)
![Java](https://img.shields.io/badge/java-21-blue)
![Spring](https://img.shields.io/badge/spring%20boot-3.5.x-brightgreen)

## Qué ofrece
- Registro y login con JWT.
- Access token + refresh token.
- Logout con revocación de refresh token.
- Cambio de contraseña con invalidación de sesiones.
- Roles básicos (USER, ADMIN).
- Respuestas de error consistentes.

## Requisitos
- Java 21
- PostgreSQL

## Configuración
Edita src/main/resources/application.properties:
- spring.datasource.url
- spring.datasource.username
- spring.datasource.password
- jwt.secret (mínimo 32 caracteres)
- jwt.access-token-expiration-ms
- jwt.refresh-token-expiration-ms

## Ejecutar
```bash
./mvnw spring-boot:run
```

## Endpoints

### Registro
POST /api/auth/register

Request:
```json
{
	"username": "juan",
	"password": "123456"
}
```

Response:
```json
{
	"username": "juan",
	"message": "Registro exitoso",
	"accessToken": "<jwt>",
	"refreshToken": "<refresh>"
}
```

### Login
POST /api/auth/login

Request:
```json
{
	"username": "juan",
	"password": "123456"
}
```

Response:
```json
{
	"username": "juan",
	"message": "Login exitoso",
	"accessToken": "<jwt>",
	"refreshToken": "<refresh>"
}
```

### Refresh token
POST /api/auth/refresh

Request:
```json
{
	"refreshToken": "<refresh>"
}
```

Response:
```json
{
	"username": "juan",
	"message": "Token renovado",
	"accessToken": "<jwt>",
	"refreshToken": "<refresh>"
}
```

### Logout
POST /api/auth/logout

Request:
```json
{
	"refreshToken": "<refresh>"
}
```

Response:
```
204 No Content
```

### Change password
POST /api/auth/change-password

Header:
```
Authorization: Bearer <accessToken>
```

Request:
```json
{
	"currentPassword": "123456",
	"newPassword": "nuevaClave123"
}
```

Response:
```
204 No Content
```

## Errores
El servicio responde con un JSON estándar cuando algo falla:
```json
{
	"timestamp": "2026-01-24T15:22:10.123Z",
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
- Los refresh tokens se almacenan en BD y se revocan en logout o cambio de contraseña.
- Los access tokens son JWT firmados con HS256.
- Usa un jwt.secret fuerte en entornos reales.

## Roadmap (Funciones planeadas a futuro)
- Verificación de email.
- Recuperación de contraseña.
- MFA.
