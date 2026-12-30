# Tienda Online (Spring Boot)

Aplicación web de tienda online desarrollada con **Spring Boot**, **Spring Data JPA**, **Spring Security** y **Thymeleaf**, que incluye tanto interfaz **SSR** como una **API REST de solo lectura**.

## Tecnologías principales

- **Java 25** y **Spring Boot 4.2.0** (Tomcat embebido)
- **Spring Data JPA / Hibernate** (con `@EntityGraph` para evitar consultas N+1)
- **Spring Security** (autenticación en base de datos, contraseñas cifradas con BCrypt y autorización por roles)
- **Thymeleaf** (+ `thymeleaf-extras-springsecurity6` y Bootstrap 5)
- **MySQL 8.0** (mediante Docker Compose) y **phpMyAdmin**

---

## Base de datos MySQL (Docker Compose)

> **Importante:** Spring Boot trae su propio servidor web embebido (Tomcat), pero **no incluye un servidor MySQL**. Antes de arrancar la aplicación debes tener MySQL en marcha.

El proyecto incluye un archivo `docker-compose.yml` que levanta:
- **MySQL 8.0** (`tienda-mysql`) en el puerto **`3306`**
- **phpMyAdmin** (`tienda-phpmyadmin`) en el puerto **`8081`** (`http://localhost:8081`)

### Credenciales de prueba esperadas

La configuración de `src/main/resources/application.properties` espera por defecto:

| Parámetro | Valor por defecto | Variable de entorno |
| :--- | :--- | :--- |
| URL JDBC | `jdbc:mysql://localhost:3306/tienda_spring?createDatabaseIfNotExist=true` | — |
| Base de datos | `tienda_spring` | — |
| Usuario | `root` | — |
| Contraseña | `password` | `DB_PASSWORD` |

> **Seguridad:** `password` es únicamente una **contraseña de pruebas** para entorno local. **No subas contraseñas reales a GitHub**; si usas otra contraseña en tu máquina, pásala mediante la variable de entorno `DB_PASSWORD`.

---

## Cómo arrancar la aplicación

1. **Levanta MySQL y phpMyAdmin con Docker Compose:**
   ```bash
   docker compose up -d
   ```
   *(Con otra contraseña: `DB_PASSWORD=tu_clave docker compose up -d`.)*

   > Si en tu sistema tienes `mariadb` instalado ocupando el puerto `3306`, páralo antes con `sudo systemctl stop mariadb`.

2. **Arranca Spring Boot:**
   ```bash
   ./mvnw spring-boot:run
   ```
   *(Si usaste otra contraseña: `DB_PASSWORD=tu_clave ./mvnw spring-boot:run`.)*

3. **Accede a la aplicación:**
   - **Web SSR:** `http://localhost:8080`
   - **phpMyAdmin:** `http://localhost:8081`

Para parar los contenedores cuando termines:
```bash
docker compose down
```

---

## Datos iniciales y usuarios de prueba

Si la base de datos está vacía al arrancar, `DataInitializer` inserta automáticamente:
- **3 roles** (`ADMIN`, `GESTOR`, `CLIENTE`) y **3 usuarios de prueba** (contraseñas cifradas con BCrypt)
- **4 categorías**, **4 marcas**, **6 etiquetas** y **12 productos** con sus etiquetas
- **2 pedidos de ejemplo** para el usuario `cliente` (uno en `SHIPPED` y otro en `PENDING`)

| Usuario | Email | Contraseña | Rol |
| :--- | :--- | :--- | :--- |
| `admin` | `admin@tienda.com` | `admin123` | `ADMIN` |
| `gestor` | `gestor@tienda.com` | `gestor123` | `GESTOR` |
| `cliente` | `cliente@tienda.com` | `cliente123` | `CLIENTE` |

---

## Rutas web (SSR) y permisos

| Recurso | Anónimo | CLIENTE | GESTOR | ADMIN |
| :--- | :---: | :---: | :---: | :---: |
| `/`, `/login`, `/registro`, `/acceso-denegado` | ✅ | ✅ | ✅ | ✅ |
| `GET /products`, `/categories`, `/brands`, `/tags` | ✅ | ✅ | ✅ | ✅ |
| Crear/editar catálogo (`nuevo`, `editar/**`, `guardar`) | ❌ | ❌ | ✅ | ✅ |
| Eliminar catálogo (`eliminar/**`) | ❌ | ❌ | ❌ | ✅ |
| `GET /pedidos/nuevo`, `POST /pedidos/guardar`, `GET /pedidos/mis` | ❌ | ✅ | ❌ | ❌ |
| `GET /pedidos/{id}` | ❌ | Solo los suyos | ✅ | ✅ |
| `POST /pedidos/{id}/cancelar` | ❌ | Solo los suyos (`PENDING`) | ✅ (`PENDING`) | ✅ (`PENDING`) |
| `GET /pedidos`, `POST /pedidos/{id}/estado` | ❌ | ❌ | ✅ | ✅ |
| `/admin/usuarios/**` | ❌ | ❌ | ❌ | ✅ |

- Un usuario no autenticado que entra en una ruta protegida es redirigido a `/login`.
- Un usuario autenticado sin permisos recibe **403** (`/acceso-denegado`).
- Las cuentas desactivadas (`enabled = false`) no pueden iniciar sesión.

---

## API REST (solo lectura)

El API bajo `/api/**` es público (sin autenticación) y solo acepta peticiones **`GET`**. No expone usuarios, contraseñas ni pedidos.

| Método | Ruta | Descripción |
| :--- | :--- | :--- |
| `GET` | `/api/products` | Lista de productos (filtros opcionales `?categoryId=`, `?brandId=`, `?q=`) |
| `GET` | `/api/products/{id}` | Detalle de un producto |
| `GET` | `/api/categories` | Lista de categorías |
| `GET` | `/api/categories/{id}` | Detalle de una categoría |
| `GET` | `/api/categories/{id}/products` | Productos de una categoría |
| `GET` | `/api/brands` | Lista de marcas |
| `GET` | `/api/tags` | Lista de etiquetas |

- Respuestas correctas: **`200 OK`** (JSON).
- Recurso inexistente: **`404 Not Found`** con cuerpo JSON (`{"status": 404, "error": "..."}`).
- Métodos `POST`, `PUT`, `PATCH` o `DELETE`: **`405 Method Not Allowed`** con cuerpo JSON (`{"status": 405, "error": "..."}`).

### Colección Postman

Puedes importar [`tienda-online.postman_collection.json`](tienda-online.postman_collection.json) en Postman y ejecutarla con **Run collection** para probar automáticamente los 18 casos (`200`, filtros, `404` y `405`).
