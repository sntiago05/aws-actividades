# Product API

API REST para practicar el despliegue en Amazon EC2 con Docker y RDS PostgreSQL. Usa Java 25 con Amazon Corretto, Spring Boot, Gradle Kotlin DSL y Flyway.

## Ejecución local

```bash
cp .env.example .env
chmod 600 .env
openssl rand -hex 32
```

Guarda el valor generado en `JWT_SECRET` y completa `DB_PASSWORD`. Para crear un administrador al arrancar, completa también `ADMIN_USERNAME`, `ADMIN_EMAIL` y `ADMIN_PASSWORD`. La cuenta persiste en PostgreSQL y puedes vaciar `ADMIN_PASSWORD` después de crearla.

```bash
docker compose -f docker-compose.yml -f docker-compose.local.yml up -d --build
curl -fsS http://127.0.0.1:8080/actuator/health
```

## API

| Método y ruta | Acceso |
| --- | --- |
| `GET /actuator/health` | Público |
| `POST /api/v1/auth/register` | Público, crea una cuenta `USER` |
| `POST /api/v1/auth/login` | Público, devuelve `accessToken`, `tokenType` y `expiresIn` |
| `GET /api/v1/products` y `GET /api/v1/products/{id}` | `USER` y `ADMIN` |
| `POST /api/v1/products`, `PUT /api/v1/products/{id}`, `PATCH /api/v1/products/{id}/stock` y `DELETE /api/v1/products/{id}` | `ADMIN` |

El registro recibe `username`, `email` y `password`. El login recibe `username` y `password`. Envía el JWT como `Authorization: Bearer <accessToken>`. Dura 15 minutos por defecto (`JWT_EXPIRATION_SECONDS`) y conserva los permisos emitidos hasta su expiración.

La lista admite `name`, `active`, `page`, `size` y `sort`. POST y PUT reciben `sku`, `name`, `price`, `stock`, `active` y `description` opcional. PATCH fija el valor absoluto de `stock`. La última escritura puede sobrescribir una actualización concurrente.

En EC2, ejecuta `docker compose up -d --build` con la URL JDBC de RDS. Para TLS usa `sslmode=verify-full&sslrootcert=/app/rds-ca.pem`. La API escucha en loopback. Accede mediante un túnel SSH o un proxy HTTPS.
