# Despliegue de un backend dockerizado en EC2

## Partes 1 y 2. Instancia y conexión por SSH

La conexión por SSH abrió una sesión en Amazon Linux 2023. Queda pendiente la captura de las reglas de entrada del grupo de seguridad.

![Sesión SSH en Amazon Linux 2023 con los datos de conexión censurados](evidencias/conexion-ssh.png)

## Parte 3. Verificación de Docker

La terminal muestra Docker `25.0.14` y Buildx `v0.39.1`. `docker ps` devolvió `permission denied` al consultar el socket. `sudo docker ps` mostró el encabezado de la tabla, sin contenedores listados en ese momento.

![Versiones de Docker y Buildx y salida de docker ps con y sin sudo](evidencias/image.png)

## Parte 4. Carga de la imagen y arranque del contenedor

La imagen `product-api:native-h2` se transfirió por SSH mediante `docker save`, `gzip` y `docker load`. La terminal muestra `Loaded image: product-api:native-h2`.

![Transferencia por SSH y carga de la imagen Docker](evidencias/imagen-a-ec2.png)

La captura de `nano` muestra la edición de `.env` con todo su contenido censurado.

![Edición del archivo de configuración con el contenido censurado](evidencias/setupdotenv.png)

`docker compose up -d --no-build` mostró `Container product-api Started`. Queda pendiente la captura de `docker compose ps` en la instancia.

![Arranque del contenedor product-api con Docker Compose](evidencias/levantando-api.png)

## Parte 5. Pruebas de la API

La URL de la API registrada en las pruebas fue **`http://18.191.239.4:80/actuator/health`**. La captura muestra la dirección sin puerto explícito, por lo que se usa el puerto `80` de HTTP. El navegador recibió `{"status":"UP"}`.

![Respuesta UP de actuator health en el navegador](evidencias/api-up.png)

La solicitud a `/api/v1/products` en el navegador recibió `401 Unauthorized`. El cuerpo de la respuesta indica que se requiere un token de acceso válido.

![Respuesta 401 de la ruta de productos en el navegador](evidencias/api-401.png)

En Postman, `GET /api/v1/products` con autenticación Bearer devolvió `200 OK` con `items: []` y `totalElements: 0`.

![Consulta autenticada de productos con una lista vacía](evidencias/get-products.png)

`POST /api/v1/products` devolvió `201 Created` para el producto `NVIDIA RTX 5060` con SKU `GPU-001` e ID `1`.

![Creación del producto GPU-001 en Postman con respuesta 201](evidencias/crear-producto.png)

Otra consulta `GET /api/v1/products` devolvió `200 OK` y mostró `GPU-001` en la lista.

![Consulta de productos en Postman con GPU-001 en la lista](evidencias/get-con-productos.png)

## Parte 6. Detener e iniciar la instancia

**¿Cambió la IP pública al detener e iniciar la instancia?** Sin confirmar. Las capturas disponibles no registran la IP pública antes y después de un ciclo de detención e inicio de la misma instancia.

**¿La API respondió sola al probar con la IP nueva?** Sin confirmar. Las capturas muestran un arranque con `docker compose up -d --no-build` y respuestas HTTP, pero no documentan una prueba posterior al inicio de la instancia que permita comprobar el arranque automático.

## Parte 7. Limpieza

Queda sin evidencia la terminación de la instancia y la eliminación del grupo de seguridad y del par de claves.
