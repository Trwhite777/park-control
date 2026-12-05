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
2. ***Emmanuel David Blanco Cardenas 0192809 – Desarrollador de Modelo (POO).***
3. ***Diego Alejandro Sánchez Peñaranda 0192877 – Desarrollador de Servicio y Datos.***
4. ***Kener Leandro Becerra Quintero 0192790 - Líder Técnico y Arquitecto.***

## 5. Funcionalidades principales
* **Registro de ingreso de vehículos:** Valida y normaliza la placa en mayúsculas, verifica que el vehículo no esté duplicado adentro, comprueba la disponibilidad según su categoría (`30` carros/camionetas, `10` microbuses, `50` motos y `20` bicicletas) y genera un ticket único numerado (`0001` en adelante) con fecha y hora exacta de entrada.
* **Registro de salida y liquidación polimórfica:** Calcula el tiempo exacto de permanencia del vehículo, aplica automáticamente la tarifa correspondiente según su subclase (`Carro`, `Moto`, `Camioneta`, `Bicicleta` o `Microbús`), libera el cupo y traslada el ticket cerrado al historial de salidas.
* **Consulta de disponibilidad en tiempo real:** Muestra los espacios ocupados y los cupos libres desglosados por cada categoría de vehículo.
* **Búsqueda y listado de vehículos activos:** Permite localizar un vehículo estacionado mediante su placa para consultar su ticket y cobro parcial acumulado, o listar todos los vehículos presentes en el recinto.
* **Reporte de recaudo y exportación CSV:** Consolida el total de vehículos atendidos y el dinero recaudado durante el turno, con opción para exportar el historial completo de salidas a un archivo.

## 6. Arquitectura utilizada

El sistema implementa una *Arquitectura Multicapa (Layered Architecture)* combinada con los cuatro pilares de la Programación Orientada a Objetos (POO): abstracción, encapsulamiento, herencia y polimorfismo.
* *Capa de Presentación (`ui`):* Gestiona la interfaz de usuario por consola, capturando entradas de teclado y mostrando tickets, recibos y reportes sin contener lógica de negocio.
* *Capa de Lógica de Negocio (`service`):* Centraliza en `ParqueaderoService` las reglas del parqueadero, validaciones con expresiones regulares, control de concurrencia básica y gestión en memoria mediante colecciones.
* *Capa de Modelo / Dominio (`model`):* Define la jerarquía de clases con la clase abstracta `Vehiculo` y sus subclases especializadas, además de `Ticket`, `Disponibilidad` y `ReporteRecaudo`.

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
| **Pruebas** | JUnit 5 |
| **Control de versiones** | Git y GitHub (ramas por funcionalidad y Pull Requests) |
| **Modelado** | Diagrama UML de clases hecho en draw.io |
| **Documentación** | Markdown (`README.md` y la carpeta `docs/`) |
| **Editor** | Visual Studio Code |

## 8. Estructura principal del proyecto

```text
park-control/
├── docs/                                         
│   ├── evidencias/
│   ├── uml/
│   │   ├── Copia de Diagrama UML-2026.drawio (3).png
│   │   └── diagrama-clase-editable.xml
│   ├── 01-planeacion.md
│   ├── 02-requisitos-y-analisis.md
│   ├── 03-diseno-y-arquitectura.md
│   ├── 04-pruebas.md
│   └── 05-mantenimiento.md
├── src/                                          
│   ├── app/                                       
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
│   ├── service/                                  
│   │   └── ParqueaderoService.java
│   └── view/                                     
├── .gitignore
└── README.md