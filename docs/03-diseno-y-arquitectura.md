## Diagrama UML
1. *Presentación (PARKCONTROL): parqueaderoApp inicia el programa y ParqueaderoUI maneja el menú por consola y muestra resultados.*
2. *Servicio (parqueaderoService): Es el núcleo lógico; gestiona los ingresos, salidas, cupos y reportes en memoria (Map y List).*
3. *Modelo (MODELO): Contiene la clase abstracta vehiculo con sus 5 subclases y tarifas (carro, moto, camioneta, bicicleta, microbus), además de Ticket, EstadoTicket, Disponibilidad y ReporteRecaudo.*
4. *Excepciones (ParqueaderoException): Agrupa los errores personalizados del negocio (cupo lleno, placa inválida o duplicada, vehículo no encontrado) para evitar que el sistema se caiga.*

![alt text](<Copia de Diagrama UML-2026.drawio (3).png>)

## Arquitectura Multicapa


## Estructura Principal del Proyecto

```text
park-control/
├── docs/
│   ├── evidencias/
│         ├── EVIDENCIAS.pdf
│   ├── uml/
│   │   ├── Copia de Diagrama UML-2026.drawio.png
│   │   └── diagrama-clase-editable.xml
│   ├── 01-planeacion.md
│   ├── 02-requisitos-y-analisis.md
│   ├── 03-diseno-y-arquitectura.md
│   ├── 04-pruebas.md
│   ├── 05-mantenimiento.md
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
│   │   └── DocumentoInvalidoExcepcion.java
│   │   └── MarcaInvalidaExcepcion.java
│   │   └── ParqueaderollenoExcepcion.java
│   │   └── ParqueaderoService.java
│   │   └── PlacaInvalidaExcepcion.java
│   │   └── VehiculoNoEncontradoExcepcion.java
│   │   └── VehiculoYaRegistrado.java
│   └── view/
│       └── ParqueaderoUI.java
├── .gitignore
├── README.md
```

## Relaciones del diagrama UML

El diagrama UML de ParkControl representa la estructura del sistema de gestión de parqueadero, mostrando las clases que lo componen, sus atributos, métodos y las relaciones que existen entre ellas.

El sistema está organizado en cuatro paquetes principales: app, view, service y model, cada uno con una responsabilidad específica.

1. Relación entre App y View

La clase ParqueaderoApp funciona como punto de entrada del programa. Desde su método main() crea una instancia de ParqueaderoService, posteriormente la entrega a ParqueaderoUI y finalmente inicia la interfaz mediante el método iniciar().

2. Relación entre View y Service

La clase ParqueaderoUI se comunica directamente con ParqueaderoService. La interfaz se encarga de solicitar información al usuario, mostrar el menú y presentar los resultados. Por su parte, el servicio procesa las operaciones y aplica las reglas del negocio.

3. Relación entre Service y Model

ParqueaderoService es la clase encargada de coordinar la lógica principal del sistema. Se relaciona con diferentes clases del paquete model, como Disponibilidad, Ticket, Vehiculo y ReporteRecaudo.

Esta clase permite registrar entradas y salidas, consultar vehículos, controlar los espacios disponibles y generar el reporte de recaudo. También utiliza las diferentes clases de vehículos para crear los objetos correspondientes según su categoría.

4. Relación de herencia entre Vehiculo y sus clases hijas

La clase abstracta Vehiculo es la clase principal de la cual heredan Carro, Moto, Camioneta, Microbus y Bicicleta.

Estas clases comparten los atributos placa y marca, pero cada una implementa sus propios métodos para establecer el tipo de vehículo y su tarifa por minuto.

En el diagrama esta relación se representa mediante una línea continua con un triángulo blanco que apunta hacia la clase padre.

5. Relación entre Ticket y Vehiculo

La clase Ticket mantiene una relación con Vehiculo, ya que cada ticket almacena la información del vehículo que ingresa al parqueadero. También registra el número del ticket, la hora de entrada, la hora de salida, la duración y el valor total.

Además, utiliza el enumerado EstadoTicket, que permite identificar si un ticket se encuentra ACTIVO o CERRADO.

6. Relación entre Service, Disponibilidad y ReporteRecaudo

La clase ParqueaderoService utiliza Disponibilidad para controlar los espacios ocupados y disponibles según el tipo de vehículo.

También utiliza ReporteRecaudo para acumular el dinero recibido y contabilizar los vehículos que han registrado su salida.

7. Relación con las excepciones

El paquete service contiene diferentes clases de excepciones que permiten controlar situaciones como placas inválidas, marcas vacías, documentos incorrectos, vehículos no encontrados, vehículos ya registrados y parqueaderos llenos.

Estas clases heredan de Exception y permiten manejar los errores que pueden presentarse durante la ejecución del sistema.


https://app.diagrams.net/#G1zMpetTGXcTwO_b0R00uOZP69fo4XDeka#%7B%22pageId%22%3A%22AzdMNf6hVdc-iUAwnFC-%22%7D