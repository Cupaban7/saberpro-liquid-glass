# Paso a paso — Parcial Java Saber Pro

## 1. Importar en Eclipse

1. Abre Eclipse.
2. Ve a `File > Import`.
3. Selecciona `Maven > Existing Maven Projects`.
4. En `Root Directory`, selecciona la carpeta `saberpro-liquid-glass`.
5. Marca el proyecto y presiona `Finish`.
6. Espera a que Maven descargue las dependencias.

## 2. Ejecutar el proyecto

1. Abre `src/main/java/com/example/saberpro/SaberProApplication.java`.
2. Clic derecho sobre el archivo.
3. Selecciona `Run As > Spring Boot App`.
4. Abre en el navegador: `http://localhost:8080`.

## 3. Usuarios de prueba

| Rol | Usuario | Contraseña |
|---|---|---|
| Administrador | `admin` | `admin123` |
| Coordinación | `coordinacion` | `coord123` |
| Docente | `docente` | `docente123` |
| Estudiante | `estudiante` | `estudiante123` |

## 4. Qué incluye el sistema

- Login con Spring Security.
- Roles: Administrador, Coordinación, Docente y Estudiante.
- Dashboard por rol.
- Administrador: CRUD de facultades, directores, docentes y beneficios.
- Coordinación: CRUD de alumnos, aprobación Saber Pro, informe general e informe de beneficios.
- Docente: consulta por facultad, por cédula, informe detallado y beneficios.
- Estudiante: datos personales, cargue de pago, último resultado, todos los resultados y beneficios.
- Diseño visual estilo Liquid Glass.
- Datos iniciales importados desde el Excel `INFORME SABER PRO 2026 Parcial.xlsx` convertido a CSV dentro de `src/main/resources/data/saberpro_resultados.csv`.
- Dockerfile y render.yaml para despliegue en Render usando Docker.

## 5. Base de datos H2

El proyecto usa H2 en memoria para que funcione rápido en el parcial sin configurar MySQL/PostgreSQL.

Panel H2: `http://localhost:8080/h2-console`

Datos de conexión:

- JDBC URL: `jdbc:h2:mem:saberprodb`
- User: `sa`
- Password: vacío

## 6. Despliegue con Docker / Render

Para probar Docker localmente:

```bash
docker build -t saberpro-liquid-glass .
docker run -p 8080:8080 saberpro-liquid-glass
```

En Render:

1. Sube el proyecto a GitHub.
2. En Render, crea un nuevo `Web Service`.
3. Elige el repositorio.
4. Environment: `Docker`.
5. Render usará el `Dockerfile` incluido.

## 7. Errores comunes

### Maven no descarga dependencias

En Eclipse: clic derecho al proyecto > `Maven > Update Project` > marca `Force Update of Snapshots/Releases`.

### Puerto ocupado

Cambia el puerto en `src/main/resources/application.properties`:

```properties
server.port=8081
```

### Login no entra

Revisa que estés usando exactamente:

```text
admin / admin123
coordinacion / coord123
docente / docente123
estudiante / estudiante123
```
