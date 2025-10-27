# Sistema de Seguimiento de Prospectos

Este es el proyecto de examen para la vacante de programador, desarrollado con Java y Spring Boot.

## Requisitos Previos

* Java 21
* PostgreSQL (corriendo en el puerto 5432)
* Maven

## Configuración

1.  Clonar el repositorio:
    `git clone https://github.com/Duboisg356/sistema-prospectos.git`

2.  **Base de Datos**:
    * Crear una base de datos en PostgreSQL llamada `prospectos_db`.
    * Actualizar el archivo `src/main/resources/application.properties` con tu usuario y contraseña de PostgreSQL.

3.  **Carpeta de Documentos**:
    * Asegúrate de que la ruta en `application.properties` para `file.upload-dir` exista en tu máquina (ej. `./uploads/documentos`).

## Ejecución

1.  Desde IntelliJ, simplemente ejecuta la clase principal `ProspectosApplication.java`.
2.  La aplicación estará disponible en `http://localhost:8080/`.