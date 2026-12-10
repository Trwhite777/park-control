# PARKCONTROL

## Problema
En los parqueaderos tradicionales que operan con registros manuales en papel o planillas básicas, se presentan constantes errores en el cálculo de tarifas por fracción o tipo de vehículo, desconocimiento en tiempo real de los cupos disponibles, falta de trazabilidad ante reclamos por ausencia de comprobantes de ingreso y demoras significativas en el cierre de caja diario.

## Solución Propuesta
 Implementar un sistema de software estructurado en capas (Modelo, Servicio, Presentación) que centralice la operación mediante validaciones estrictas de placas, asignación automática de tickets con marca de tiempo (LocalDateTime), cálculo polimórfico de tarifas y manejo controlado de excepciones personalizadas.

## Roles
1. *Arquitecto y Documentación:* Diseño de arquitectura multicapa y diagramas UML; administración de GitHub, ramas y revisión de Pull Requests.
2. *Líder Técnico - Desarrollador de Modelo (POO):* Implementación de jerarquía (Vehiculo, Carro, Moto, Bicicleta, Ticket), encapsulamiento y polimorfismo.
3. *Desarrollador de Servicio y Datos:* Lógica de negocio en ParqueaderoService, estructuras de datos (Map, List), validaciones regex y excepciones personalizadas.
4. *Ingeniero QA y Documentación:* Interfaz de usuario (ui), pruebas unitarias con JUnit 5, documento, manual técnico (README.md) y apoyo a los demás.

## Objetivo General
Construir un aplicativo de consola en Java (ParkControl) bajo arquitectura multicapa y Programación Orientada a Objetos, que permita automatizar el registro de ingresos y salidas, el control de cupos y la liquidación exacta de tarifas de un parqueadero, garantizando la integridad de los datos mediante validaciones, pruebas unitarias y control de versiones en Git/GitHub.

## Alcance 
1. *Registro de ingreso de vehículos:* Captura de placa, marca y tipo de vehículo (Carro, Moto o Bicicleta), validación del formato de placa, verificación de cupos disponibles y generación de un ticket único con marca de tiempo (LocalDateTime).
2. *Registro de salida y liquidación de tarifas:* Búsqueda del vehículo activo por placa, cálculo automático del tiempo de permanencia, aplicación polimórfica de tarifas diferenciadas por tipo de vehículo (con cobro mínimo de 1 hora) y liberación inmediata del cupo.
3. *Consulta de disponibilidad en tiempo real:* Visualización de la capacidad máxima total, espacios ocupados y cupos libres del parqueadero.
4. *Búsqueda de vehículos estacionados:* Consulta individual por placa para verificar si un vehículo está dentro del recinto, mostrando su hora de ingreso, tiempo transcurrido y valor parcial acumulado.
5. *Listado de vehículos activos:* Despliegue en consola de todos los vehículos que se encuentran actualmente estacionados con el detalle de su ticket.
6. *Generación de reporte de recaudo:* Consolidación del historial de salidas del turno para informar el número total de vehículos atendidos y el dinero total recaudado.
7. *Validación y manejo de excepciones:* Control de errores ante entradas inválidas por teclado, placas mal formateadas, vehículos duplicados o parqueadero lleno mediante excepciones personalizadas (ParqueaderoException).

## Fuera de Alcance 
1. *Interfaces gráficas o web:* No se desarrollarán ventanas de escritorio (Swing/JavaFX), aplicaciones móviles ni páginas web; toda la interacción se realizará mediante terminal/consola.
2. *Bases de datos externas o en la nube:* No se implementará conexión a motores SQL/NoSQL; los datos se gestionarán en memoria mediante estructuras de datos de Java (HashMap y ArrayList).
3. *Integración con hardware físico:* No incluye lectura automática de placas mediante cámaras, sensores de ocupación por puesto ni control de talanqueras o impresoras térmicas.
4. *Pagos electrónicos y facturación legal:* No se integrarán pasarelas de pago, datáfonos ni generación de facturación electrónica ante la DIAN.
5. *Gestión de mensualidades o convenios:* El sistema opera únicamente bajo modalidad de cobro por tiempo/hora ocasional, sin administración de clientes recurrentes ni tarifas por suscripción mensual.

## Integrantes

1. ***Alba Yirerth Hernández Guerra 0192783 - Ingeniero QA y Documentación.***
2. ***Emmanuel David Blanco Cardenas 0192809 – Líder Técnico - Desarrollador de Modelo (POO).***
3. ***Diego Alejandro Sánchez Peñaranda 0192877 – Desarrollador de Servicio y Datos.***
4. ***Kener Leandro Becerra Quintero 0192790 - Arquitecto y Documentación.***

## Cronograma 
1. *.Análisis y Diseño (23 nov – 26 nov):* Documento, Diagrama UML y repositorio inicializado. Líder Técnico y Ingeniero QA.
2. *Desarrollo del Modelo y Datos (27 nov – 8 dic):* Codificación de la jerarquía POO, implementación de encapsulamiento, herencia y polimorfismo en tarifas y configuración de excepciones personalizadas. Desarrollador de Modelo, Desarrollador de Servicio y Líder Técnico.
3. *Lógica de Negocio y Consola (9 dic):* Sistema funcional ejecutable por terminal en rama de integración. Todos los integrantes.
4. *Pruebas, Documentación y Cierre (9 dic – 10 dic):* Entrega Final (v1.0.0) en main con pruebas en verde. Ingeniero QA.

## Riesgos Principales

| Riesgo Identificado | Nivel de Impacto | Consecuencia Potencial | Estrategia de Mitigación |
| :------------------ | :--------------: | :--------------------- | :----------------------- |
| **Pérdida de datos por cierre inesperado** | Alto | Al operar exclusivamente en memoria, un cierre abrupto o fallo de energía borra los tickets activos. | Implementar exportación periódica del historial de salidas a formato CSV y manejo controlado de excepciones. |
| **Cobro en `$0` por estadías cortas** | Medio | Si un vehículo entra y sale dentro del mismo minuto durante pruebas o giros rápidos, el cálculo de tiempo puede resultar en `$0`. | Aplicar la regla de negocio de cobro mínimo de 1 unidad de tiempo (1 minuto/fracción) al liquidar el ticket. |
| **Desincronización entre UML y código** | Medio | Cambios de última hora en métodos, tarifas o excepciones durante la codificación que dejan desactualizado el diagrama de clases. | Actualizar el archivo editable en draw.io en paralelo con cada *Pull Request* aprobado antes de hacer *merge* a `main`. |
| **Conflictos de fusión (*merge*) en Git** | Bajo | Sobrescritura accidental de código o documentación cuando varios integrantes editan los mismos archivos simultáneamente. | Trabajar en ramas independientes por funcionalidad/capa y realizar revisión cruzada de *Pull Requests* por el Líder Técnico. |
| **Entradas inválidas por consola (`Scanner`)** | Bajo | El usuario digita letras en opciones numéricas del menú o deja placas vacías, provocando excepciones de entrada. | Capturar y validar las entradas en `ParqueaderoUI` con bloques `try-catch` se volvera a preguntar hasta que ingrese lo correcto y expresiones regulares en `ParqueaderoService`. |
>>>>>>> docs/01-planeacion

### Requisitos Funcionales

* **RF-01 – Registrar ingreso de vehículo:** El sistema debe solicitar el tipo de vehículo (`Carro`, `Moto`, `Camioneta`, `Bicicleta` o `Microbús`), su placa y marca; normalizar la placa en mayúsculas, validar su formato mediante expresión regular (exceptuando las bicicletas), verificar que no esté duplicado adentro, comprobar disponibilidad de cupo en su categoría y emitir un ticket único numerado (`0001` en adelante) con estado `ACTIVO` y marca de tiempo, manteniendo un mapa de vehículos activos y un mapa dedicado para registrar el historial de salidas del parqueadero.
* **RF-02 – Registrar salida y liquidar tarifa:** El sistema debe permitir registrar la salida a partir de la placa, calcular la duración exacta de permanencia en minutos, aplicar polimórficamente la tarifa por minuto correspondiente a su tipo, cambiar el estado del ticket a `FINALIZADO`, liberar el cupo en su categoría y trasladar el registro al historial de salidas.
* **RF-03 – Consultar disponibilidad en tiempo real:** El sistema debe mostrar la capacidad máxima total del parqueadero (`110` espacios), los espacios ocupados y los cupos libres (`Carros/Camionetas`: 30, `Microbuses`: 10, `Motos`: 50 y `Bicicletas`: 20).
* **RF-04 – Buscar vehículo activo por placa:** El sistema debe permitir consultar un vehículo que se encuentre actualmente dentro del recinto mediante su placa, mostrando los datos de su ticket activo, hora de entrada, tiempo transcurrido y el valor parcial acumulado hasta el momento.
* **RF-05 – Listar vehículos activos:** El sistema debe listar todos los vehículos que permanecen estacionados en el parqueadero, indicando su número de ticket, placa, tipo de vehículo, marca y hora de ingreso.
* **RF-06 – Generar reporte de recaudo:** El sistema debe consolidar la información de los tickets finalizados para mostrar el total de vehículos atendidos durante el turno y el monto total recaudado, permitiendo desglosar los ingresos por tipo de vehículo.

---

### Requisitos No Funcionales

* **RNF-01 – Arquitectura y Modularidad:** El software debe estructurarse bajo una arquitectura multicapa, garantizando que la lectura por teclado (`Scanner`) y las salidas por consola (`System.out`) se ubiquen únicamente en la capa de presentación.
* **RNF-02 – Paradigma Orientado a Objetos:** El dominio debe aplicar abstracción mediante la clase base, herencia en sus cinco subclases especializadas, encapsulamiento de atributos y polimorfismo para el cálculo de tarifas.
* **RNF-03 – Tecnología y Portabilidad:** El aplicativo debe desarrollarse en **Java (JDK 17 o superior)** utilizando exclusivamente la librería estándar, sin dependencias externas ni motores de bases de datos.
* **RNF-04 – Manejo de Errores y Robustez:** El sistema debe controlar los flujos alternativos y errores de negocio mediante excepciones personalizadas y validación de entradas por consola para evitar cierres abruptos.
* **RNF-05 – Rendimiento y Estructuras en Memoria:** Las operaciones de inserción, búsqueda y consulta deben gestionarse en memoria mediante estructuras `Map` tanto para el control de vehículos activos por placa como para el registro indexado del historial de salidas del parqueadero.
* **RNF-06 – Calidad y Mantenibilidad:** El código debe contar con pruebas unitarias automatizadas sobre la capa de servicio y mantener coherencia directa con el diagrama de clases UML y la documentación técnica del repositorio.

