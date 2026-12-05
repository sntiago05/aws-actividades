# Evidencia de conexión del backend a PostgreSQL en Amazon RDS

## 1. Instancia de RDS disponible

La consola de AWS muestra la instancia `product-api-db` con motor PostgreSQL y estado **Disponible**. El aviso superior confirma que se configuró la conexión con la instancia EC2.

![Instancia PostgreSQL disponible en Amazon RDS](Imagen%20pegada%20%282%29.png)

## 2. Configuración de seguridad entre EC2 y RDS

El resumen de configuración muestra los grupos `rds-ec2-1` para RDS y `ec2-rds-1` para EC2, junto con el puerto `5432` de PostgreSQL. Falta la captura de la pestaña de reglas de entrada que permita comprobar el origen exacto de la regla y si es la única.

![Resumen de conexión entre EC2 y RDS con sus grupos de seguridad](Imagen%20pegada.png)

## 3. Conexión desde EC2 con psql

Queda pendiente la captura de `\conninfo` ejecutado desde EC2 para acreditar el nombre de la base de datos a la que se conectó el cliente y el uso de SSL.

## 4. Creación y consulta de un producto desde la API

Postman muestra **24 pruebas aprobadas**. Entre ellas, la solicitud `POST /api/v1/products` con rol de administrador devolvió **HTTP 201** al crear un producto.

![Resultados de Postman con la creación del producto y el estado HTTP 201](Imagen%20pegada%20%283%29.png)

La solicitud `GET /api/v1/products` con rol de usuario devolvió **HTTP 200** y mostró el producto de prueba **Teclado evidencia RDS actualizado**, con ID `1` y stock de `25`.

![Respuesta de la API al listar el producto de prueba](Imagen%20pegada%20%284%29.png)

Queda pendiente la captura de la consulta del registro con `psql` para verificarlo directamente en RDS.

## Preguntas de reflexión

1. **¿Por qué la base de datos no tiene acceso público? ¿Quién puede conectarse a ella?**
   El backend se comunica con RDS por la red privada de la VPC. La regla descrita en la actividad permite conexiones al puerto `5432` desde recursos con el grupo de seguridad de origen autorizado, como la EC2 del backend. PostgreSQL también exige credenciales válidas.

2. **¿Qué diferencia hay entre tener PostgreSQL en un contenedor y tenerlo en RDS?**
   Al ejecutar PostgreSQL en un contenedor, el equipo administra el motor, sus respaldos y el almacenamiento persistente. En RDS, PostgreSQL funciona como un servicio administrado independiente del despliegue del backend. Recrear el contenedor del backend mantiene los datos que ya se guardaron en RDS.

3. **Según el modelo de responsabilidad compartida, ¿qué hace AWS por ti en RDS que en EC2 tendrías que hacer tú?**
   AWS administra el sistema operativo subyacente, aplica el mantenimiento del servicio y gestiona los respaldos automáticos según la configuración elegida. Si se instala PostgreSQL en EC2, esas tareas corresponden al equipo que administra la instancia. En RDS, el equipo conserva la responsabilidad sobre los datos, los permisos, las credenciales y la configuración de acceso.

4. **¿Por qué la contraseña va en el `.env` del servidor y no en el código?**
   Las variables de entorno permiten entregar la contraseña al backend al arrancar y rotarla sin modificar el código. El `.env` debe tener acceso restringido y quedar fuera de Git, donde una contraseña incluida en un commit seguiría en el historial aunque se borrara en un cambio posterior.

5. **¿Por qué RDS exige SSL aunque la base de datos no sea pública?**
   El acceso privado limita qué recursos pueden llegar a la base de datos. SSL/TLS cifra las credenciales, las consultas y los resultados mientras viajan por la red. Si el cliente también verifica el certificado y el nombre del servidor, puede confirmar que está conectado a la instancia esperada.
