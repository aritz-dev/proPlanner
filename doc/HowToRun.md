# Manual de Instalacion y Ejecucion

## 1. Requisitos Previos

### 1.1 Software Necesario
| Software | Version Minima | Descripcion |
|----------|---------------|-------------|
| Docker Desktop | 20.10 | Plataforma de contenedores |
| Docker Compose | 2.0 | Orquestador de contenedores (incluido en Docker Desktop) |

### 1.2 Requisitos de Hardware
- Memoria RAM: 4 GB minimo disponible
- Espacio en disco: 2 GB para imagenes Docker

### 1.3 Puertos de Red
| Puerto | Servicio | Descripcion |
|--------|----------|-------------|
| 8080 | Aplicacion | Servidor web Spring Boot |
| 3307 | Base de datos | MySQL (mapeado desde 3306 interno) |

Verificar que estos puertos no esten siendo utilizados por otras aplicaciones antes de iniciar el sistema.

---

## 2. Procedimiento de Instalacion

### 2.1 Descarga del Proyecto
Obtener el codigo fuente del proyecto y ubicarlo en el directorio deseado.

### 2.2 Inicio de los Servicios
Abrir una terminal en el directorio raiz del proyecto y ejecutar:

```
docker-compose up -d
```

Este comando realiza las siguientes acciones:
1. Descarga las imagenes base necesarias (Maven, JDK 17, MySQL 8)
2. Compila el codigo fuente del proyecto
3. Crea y configura la base de datos
4. Inicia el servidor de aplicaciones

### 2.3 Verificacion del Estado
Comprobar que los contenedores estan en ejecucion:

```
docker-compose ps
```

El resultado debe mostrar dos contenedores con estado "Up":
- proplanner-app
- proplanner-mysql

### 2.4 Monitorizacion del Inicio
Para observar el proceso de arranque de la aplicacion:

```
docker logs -f proplanner-app
```

La aplicacion estara lista cuando aparezca el mensaje:
```
Started ProPlannerApplication in X seconds
```

---

## 3. Acceso a la Aplicacion

Una vez completado el proceso de inicio, acceder mediante navegador web a:

```
http://localhost:8080
```

---

## 4. Operaciones de Mantenimiento

### 4.1 Detencion del Sistema
```
docker-compose down
```

### 4.2 Reinicio Completo
```
docker-compose down
docker-compose up -d
```

### 4.3 Reconstruccion tras Modificaciones
Cuando se realizan cambios en el codigo fuente:

```
docker-compose down
docker-compose build --no-cache app
docker-compose up -d
```

### 4.4 Eliminacion de Datos
Para reiniciar el sistema eliminando todos los datos almacenados:

```
docker-compose down -v
```

---

## 5. Configuracion de Base de Datos

### 5.1 Credenciales de Acceso
| Parametro | Valor |
|-----------|-------|
| Host | localhost |
| Puerto | 3307 |
| Base de datos | proplanner_db |
| Usuario | proplanner_user |
| Contrasena | proplanner_pass |

### 5.2 Acceso Directo a MySQL
Para ejecutar consultas directamente en la base de datos:

```
docker exec -it proplanner-mysql mysql -u proplanner_user -pproplanner_pass proplanner_db
```

---

## 6. Resolucion de Problemas

### 6.1 Puerto 8080 en Uso
Identificar el proceso que utiliza el puerto:

Windows:
```
netstat -ano | findstr :8080
```

### 6.2 Error de Conexion a Base de Datos
La base de datos requiere aproximadamente 30 segundos para inicializarse. El contenedor de la aplicacion espera automaticamente mediante healthcheck.

Verificar el estado de MySQL:
```
docker logs proplanner-mysql
```

### 6.3 Reconstruccion Forzada
En caso de problemas persistentes, ejecutar una limpieza completa:

```
docker-compose down -v
docker system prune -f
docker-compose up -d --build
```

---

## 7. Ejecucion sin Docker (Alternativa)

### 7.1 Requisitos Adicionales
- Java Development Kit (JDK) 17
- Apache Maven 3.9 o superior
- MySQL Server 8.0

### 7.2 Configuracion de Base de Datos
Ejecutar en MySQL:

```sql
CREATE DATABASE proplanner_db;
CREATE USER 'proplanner_user'@'localhost' IDENTIFIED BY 'proplanner_pass';
GRANT ALL PRIVILEGES ON proplanner_db.* TO 'proplanner_user'@'localhost';
FLUSH PRIVILEGES;
```

### 7.3 Compilacion y Ejecucion
```
mvn clean package -DskipTests
java -jar target/proplanner-1.0.0.war
```

O directamente con Maven:
```
mvn spring-boot:run
```
