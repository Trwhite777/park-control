# ParkControl

## 1. Descripción breve
**ParkControl** es una aplicación de consola desarrollada en Java bajo una arquitectura multicapa y principios de Programación Orientada a Objetos (POO). Permite administrar de manera ágil y automatizada el ingreso, salida, liquidación de tarifas, control de cupos por categoría y cierre de recaudo de un parqueadero urbano.

## 2. Problema identificado
En parqueaderos pequeños y medianos que aún operan con registros manuales en cuadernos o planillas básicas se presentan fallas críticas en la operación diaria:
* *Errores en el cobro:* Cálculos manuales de tiempo de permanencia y confusión al aplicar tarifas diferenciadas según el tipo de vehículo.
* *Descontrol de cupos:* Desconocimiento en tiempo real de los espacios disponibles por categoría (`Carros/Camionetas`, `Microbuses`, `Motos` y `Bicicletas`), provocando sobrecupo o rechazos innecesarios.
* *Inconsistencia en el historial y cierre de caja:* Pérdida de tickets, duplicidad de placas registradas adentro y dificultad para consolidar el recaudo total al finalizar el turno.

## 3. Solución propuesta
Desarrollar un sistema de gestión en memoria con estructura modular (`model`, `service`, `ui`) que automatice la operación del parqueadero:
* *Registro validado de ingresos y salidas:* Normalización automática de placas, prevención de duplicados, generación de tickets numerados (`0001` en adelante) con marca de tiempo exacta (`LocalDateTime`) y control estricto de capacidad máxima por categoría (`30` carros/camionetas, `10` microbuses, `50` motos y `20` bicicletas).
* *Liquidación polimórfica de tarifas** Cálculo automático del valor a pagar según la subclase de vehículo (`Carro`, `Moto`, `Camioneta`, `Bicicleta`, `Microbús`), garantizando cobro mínimo y precisión financiera.
* *Consultas y reportes en tiempo real:* Búsqueda instantánea de vehículos activos por placa, visualización de disponibilidad por categoría, consolidado de recaudo del turno y exportación del historial de salidas a formato `.csv`.

## 4. Integrantes y responsabilidades
1. ***Alba Yirerth Hernández Guerra 0192783 - Ingeniero QA y Documentación y apoyo a los demás.***
2. ***Emmanuel David Blanco Cardenas 0192809 – Líder Técnico - Desarrollador de Modelo (POO).***
3. ***Diego Alejandro Sánchez Peñaranda 0192877 – Desarrollador de Servicio y Datos.***
4. ***Kener Leandro Becerra Quintero 0192790 - Arquitecto - Documentación.***

## 5. Funcionalidades principales
* **Registro de ingreso de vehículos:** Valida y normaliza la placa en mayúsculas, verifica que el vehículo no esté duplicado adentro, comprueba la disponibilidad según su categoría (`30` carros/camionetas, `10` microbuses, `50` motos y `20` bicicletas) y genera un ticket único numerado (`0001` en adelante) con fecha y hora exacta de entrada.
* **Registro de salida y liquidación:** Calcula el tiempo exacto de permanencia del vehículo, aplica automáticamente la tarifa correspondiente según su subclase (`Carro`, `Moto`, `Camioneta`, `Bicicleta` o `Microbús`), libera el cupo y traslada el ticket cerrado al historial de salidas.
* **Consulta de disponibilidad en tiempo real:** Muestra los espacios ocupados y los cupos libres desglosados por cada categoría de vehículo.
* **Búsqueda y listado de vehículos activos:** Permite localizar un vehículo estacionado mediante su placa para consultar su ticket y cobro parcial acumulado, o listar todos los vehículos presentes en el recinto.
* **Reporte de recaudo y exportación CSV:** Consolida el total de vehículos atendidos y el dinero recaudado durante el turno, con opción para exportar el historial completo de salidas a un archivo.

## 6. Arquitectura utilizada

**ParkControl** utiliza una **Arquitectura Multicapa** que separa responsabilidades en paquetes independientes dentro de `src/`:

* **`app` (Arranque):** `ParqueaderoApp.java` contiene el método `main` e inicializa el sistema.
* **`view` (Presentación):** `ParqueaderoUI.java` gestiona el menú interactivo, la entrada por `Scanner` y las salidas por consola.
* **`service` (Lógica de Negocio):** `ParqueaderoService.java` y las excepciones personalizadas ejecutan las validaciones, el control de cupos, el cálculo polimórfico de tarifas y los mapas en memoria (activos e historial).
* **`model` (Dominio):** Contiene la jerarquía de `Vehiculo` (`Carro`, `Moto`, `Camioneta`, `Bicicleta`, `Microbus`), `Ticket`, `Disponibilidad` y `ReporteRecaudo`.
* **`repository` (Persistencia):** Capa reservada para desacoplar el almacenamiento de datos de la lógica de negocio.

## 7. Tecnologías y versión de Java

| Tecnología | Detalle |
| :----------| :--- |
| **Lenguaje** | Java, JDK 17 o superior (RNF-03) |
| **Paradigma** | Programación Orientada a Objetos (herencia, polimorfismo, encapsulamiento) |
| **Arquitectura** | Multicapa: `model`, `service`, `view` (UI) y `app` |
| **Interfaz** | Aplicativo de consola (terminal), con `Scanner` y `System.out` solo en la capa de presentación |
| **Almacenamiento** | En memoria con `HashMap` y `ArrayList` (sin bases de datos) |
| **Librerías** | Solo la librería estándar de Java, sin dependencias externas |
| **API de fecha y hora** | `java.time` (`LocalDateTime`, `Duration`, `DateTimeFormatter`) |
| **Pruebas** | Manualmente |
| **Control de versiones** | Git y GitHub (ramas por funcionalidad y Pull Requests) |
| **Modelado** | Diagrama UML de clases hecho en draw.io |
| **Documentación** | Markdown (`README.md` y la carpeta `docs/`) |
| **Editor** | Visual Studio Code |

## 8. Estructura principal del proyecto

```text
park-control/
├── docs/
│   ├── evidencias/
│   │   └── EVIDENCIAS.pdf
│   ├── uml/
│   │   ├── Copia de Diagrama UML-2026.drawio.png
│   │   └── diagrama-clase-editable.xml
│   ├── 01-planeacion.md
│   ├── 02-requisitos-y-analisis.md
│   ├── 03-diseno-y-arquitectura.md
│   ├── 04-pruebas.md
│   └── 05-mantenimiento.md
├── src/
│   ├── app/
│   │   └── ParqueaderoApp.java
│   ├── model/
│   │   ├── Bicicleta.java
│   │   ├── Camioneta.java
│   │   ├── Carro.java
│   │   ├── Disponibilidad.java
│   │   ├── Microbus.java
│   │   ├── Moto.java
│   │   ├── ReporteRecaudo.java
│   │   ├── Ticket.java
│   │   └── Vehiculo.java
│   ├── repository/
│   │   └── repository
│   ├── service/
│   │   ├── DocumentoInvalidoExcepcion.java
│   │   ├── MarcaInvalidaExcepcion.java
│   │   ├── ParqueaderollenoExcepcion.java
│   │   ├── ParqueaderoService.java
│   │   ├── PlacaInvalidaExcepcion.java
│   │   ├── VehiculoNoEncontradoExcepcion.java
│   │   └── VehiculoYaRegistrado.java
│   └── view/
│       └── ParqueaderoUI.java
├── .gitignore
└── README.md
```
## 9. Instrucciones para compilar y ejecutar 

### Pasos para Ejecutarlo en Bash
1. Clona el repositorio y abre el proyecto en Visual Studio Code desde Git Bash o tu terminal:
   ```bash
   git clone [https://github.com/Trwhite777/park-control]
   cd park-control
   code .
   Dentro de Visual Studio Code, dirígete a src/app/ParqueaderoApp.java.
   Haz clic en el botón Run para iniciar la aplicación en la consola.
2. Uso del sistema: 
   1. Registrar ingreso: Ingresa un vehículo validando su categoría, placa y disponibilidad de cupo.
   2. Registrar salida y cobro: Liquida el tiempo de permanencia y libera el cupo correspondiente.
   3. Consultar disponibilidad: Muestra los espacios totales, ocupados y libres por categoría.
   4. Buscar vehículo por placa: Consulta los datos y el valor parcial acumulado de un vehículo activo.
   5. Listar activos: Despliega todos los vehículos que se encuentran actualmente dentro del parqueadero.
   6. Generar reporte de recaudo: Consolida el total de vehículos atendidos y los ingresos acumulados del turno.
   7. Salir: Finaliza la ejecución del sistema.

## 10. Ejemplo de uso

```text
=========================================
       BIENVENIDO A PARKCONTROL
=========================================
1. Registrar ingreso de vehículo
2. Registrar salida y cobro
3. Consultar disponibilidad de cupos
4. Buscar vehículo por placa
5. Listar vehículos activos
6. Generar reporte de recaudo
7. Salir
Seleccione una opción: 1

--- REGISTRAR INGRESO ---
Categoría: 1. Carro  2. Moto  3. Camioneta  4. Bicicleta  5. Microbús
Seleccione la categoría (1-5): 1
Placa del vehículo: ABC123
Marca del vehículo: Toyota

[OK] Ticket generado: 0001 | Placa: ABC123 | Tipo: Carro | Marca: Toyota

Seleccione una opción: 3

--- DISPONIBILIDAD DE CUPOS ---
Disponibilidad de parqueo:
Motos: 50 disponibles
Carros: 29 disponibles
Bicicletas: 20 disponibles
Microbuses: 10 disponibles
```
## 11. Enlace del diagrama UML

link: https://app.diagrams.net/#G1zMpetTGXcTwO_b0R00uOZP69fo4XDeka#%7B%22pageId%22%3A%22AzdMNf6hVdc-iUAwnFC-%22%7D

## 12. Estado Actual del Proyecto

**Estado:** Funcional – Fase de Validación y Cierre (v1.0)

El sistema **ParkControl** cuenta con sus funcionalidades principales implementadas y operativas en consola bajo una arquitectura multicapa en Java (JDK 17+):

* **Funcionalidades completadas:**
  * Registro de ingreso de vehículos (`Carro`, `Moto`, `Camioneta`, `Bicicleta` y `Microbús`) con normalización y validación de placas/documentos mediante expresiones regulares.
  * Control de capacidad segmentada en tiempo real (110 cupos totales distribuidos por categoría).
  * Consulta individual de vehículos activos por placa y listado general de estacionados.
  * Liquidación polimórfica de tarifas, generación de recibo de pago, liberación de cupos y almacenamiento de tickets finalizados en un mapa en memoria dedicado al historial de salidas.
  * Generación de reporte consolidado de recaudo del turno.
  * Manejo robusto de errores mediante excepciones personalizadas en la capa de servicio.

* **Artefactos y documentación:**
  * Estructura multicapa organizada (`app`, `view`, `service`, `model`, `repository`).
  * Diagramas UML actualizados (`.png` y `.xml` editable), matriz de pruebas funcionales con evidencias en PDF y documentación técnica distribuida en la carpeta `docs/`.

## 13. Limitaciones y Mejoras Futuras 

### Limitaciones Actuales

* **Almacenamiento volátil en memoria:** Los registros de vehículos activos y el historial de salidas residen en colecciones `Map` en memoria RAM, por lo que los datos se reinician al cerrar la aplicación.
* **Cobro en estadías inferiores a un minuto:** Si un vehículo ingresa y sale dentro del mismo minuto (0 minutos completos), el cálculo actual liquida `$0 COP` en lugar de aplicar la tarifa mínima de 1 hora o fracción.
* **Interfaz exclusivamente por consola:** La operación depende de una terminal de texto (`Scanner`), sin soporte gráfico ni acceso simultáneo desde múltiples puestos.
* **Ausencia de control de roles:** El sistema opera bajo una única sesión de operador sin autenticación de usuarios ni diferenciación de permisos (operador vs. administrador).

---

### Mejoras Futuras
* **Persistencia de datos en `repository`:** Implementar almacenamiento en archivos (`CSV` / `JSON`) o conexión a base de datos relacional (`MySQL` / `PostgreSQL` mediante JDBC) para conservar tickets, historial de salidas y reportes entre sesiones.
* **Ajuste en la regla de cobro mínimo:** Actualizar la lógica de liquidación en la jerarquía de `Vehiculo` para garantizar que cualquier permanencia superior a `0` segundos facture como mínimo la tarifa base establecida.
* **Interfaz Gráfica de Usuario o Web:** Desarrollar una interfaz visual en JavaFX o una API REST con Spring Boot manteniendo intacta la lógica de negocio actual.
* **Gestión de usuarios y exportación de reportes:** Incorporar inicio de sesión por roles y generación automática de cierres de turno en formato PDF o Excel.

## 14. Fuentes y Recursos Consultados

* **Oracle Corporation.** (2024). *Java SE 17 & 21 Documentation: Packages `java.time` (`LocalDateTime`, `Duration`), `java.util` (`Map`, `HashMap`, `Scanner`) y `java.util.regex` (`Pattern`)*. Disponible en: https://docs.oracle.com/en/java/javase/17/docs/api/
* **Bloch, J.** (2018). *Effective Java* (3.ª ed.). Addison-Wesley Professional. *(Referencia para jerarquías de clases, diseño orientado a objetos y manejo de excepciones personalizadas)*.
* **Martin, R. C.** (2017). *Clean Architecture: A Craftsman's Guide to Software Structure and Design*. Prentice Hall. *(Referencia para la separación de responsabilidades en arquitectura multicapa)*.
* **GitHub, Inc.** (2024). *GitHub Docs: Writing on GitHub (Basic writing and formatting syntax - Markdown)*. Disponible en: https://docs.github.com/es/get-started/writing-on-github
* **JGraph Ltd.** (2024). *draw.io / diagrams.net Documentation: UML Class Diagrams*. Disponible en: https://www.drawio.com/doc/

