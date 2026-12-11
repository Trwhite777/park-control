## Mantenimiento y Evolución del Proyecto

### Limitaciones conocidas de la versión entregada
* **Almacenamiento en memoria:** Los datos se guardan únicamente en memoria RAM; al cerrar el programa se pierden los vehículos activos, el historial y el recaudo.
* **Interfaz de consola monousuario:** Es una aplicación de terminal diseñada para un solo operador, sin interfaz gráfica ni web.
* **Configuración estática:** Las tarifas y las capacidades están fijas en el código; modificarlas requiere editar las clases y recompilar.
* **Cupo compartido en camionetas:** Las camionetas comparten el cupo de los carros y no cuentan con un límite independiente.
* **Identificadores específicos:** Los formatos de placa corresponden al estándar colombiano para carros (`ABC123`) y motos (`ABC12D`), mientras que las bicicletas se identifican mediante un documento de 10 dígitos.
* **Validación básica de marca:** Solo se verifica que el campo de marca no esté vacío.
* **Fuera del alcance inicial:** Lectura automática de placas con cámaras, control de talanqueras o impresoras, pagos electrónicos, facturación electrónica ante la DIAN y gestión de mensualidades o convenios.

### Mejoras o funcionalidades futuras
* **Persistencia de datos:** Guardar vehículos, tickets e historial en archivos o en una base de datos (`SQLite` o `MySQL` con JDBC) aprovechando la capa `repository`.
* **Configuración externa:** Leer tarifas y capacidades desde un archivo de propiedades (`.properties` o `.json`) sin necesidad de modificar el código fuente.
* **Interfaz gráfica o web:** Desarrollar una interfaz visual para el operador reutilizando la capa de servicio actual.
* **Automatización de pruebas:** Implementar pruebas automáticas (como JUnit 5) para los casos límite de tiempo y tarifa a partir de los escenarios documentados en la fase de pruebas.
* **Reportes avanzados:** Generar reportes filtrados por rango de fechas, por tipo de vehículo y con opción de exportación.
* **Gestión de usuarios y roles:** Incorporar autenticación para que distintos operadores puedan abrir y cerrar turnos de forma independiente.
* **Integraciones externas:** Soporte para pagos electrónicos, facturación electrónica y lectura automática de placas.

### Cambios importantes respecto al diseño inicial

| Elemento | Diseño inicial | Versión entregada |
| :--- | :--- | :--- |
| **Tarifas** | Constante `TARIFA_POR_HORA` en cada subclase | Tarifa por minuto en cada subclase (el valor por hora equivale a ese número $\times 60$) |
| **Capacidad** | Una capacidad máxima única | Capacidad segmentada por tipo en `Disponibilidad` (motos `50`, carros `30`, bicicletas `20`, microbuses `10`) |
| **Registro de ingreso** | `registrarEntrada(vehiculo)` | `registrarEntrada(placa, marca, tipoVehiculo)`: el servicio instancia el vehículo |
| **Excepciones** | Carpeta `exception/` con jerarquía de `ParqueaderoException` | Clases independientes dentro de `service/`; se agregaron `MarcaInvalida` y `DocumentoInvalido` |
| **Bicicleta** | Identificador asignado | Se identifica con número de documento de 10 dígitos |
| **Historial** | `List<Ticket>` | `HashMap` de tickets |
| **Estado del ticket** | Enum `EstadoTicket` | `boolean` en `Ticket` |
| **Recaudo** | Calculado a partir del historial | `ReporteRecaudo` se acumula en `ParqueaderoService` en cada salida |
| **Exportación** | Reporte de recaudo exportable | No se implementó la exportación a CSV |

### Lecciones aprendidas por el equipo
* Definir desde el inicio las firmas de las clases y los métodos permitió programar cada capa en paralelo.
* Mantener el diagrama UML y el `README.md` sincronizados con el código evita discrepancias entre la documentación y el programa.
* Comparar cadenas (`String`) con `==` en lugar de `.equals()` generó validaciones erróneas en etapas tempranas.
* Escribir `setX(x++)` no actualiza el valor porque el operador post-incremento retorna el valor anterior (causa inicial de que los cupos no se actualizaran).
* La capa de servicio (`service`) no debe leer ni imprimir en consola; esa responsabilidad corresponde exclusivamente a la capa de presentación (`view`).
* Probar cada funcionalidad apenas se integra detecta defectos a tiempo y mitiga los riesgos de integración tardía.
* Trabajar con ramas por funcionalidad y *Pull Requests* ordena la colaboración de varios integrantes sobre los mismos archivos.

### Decisiones que facilitarían continuar el desarrollo
* **Arquitectura por capas (`app`, `view`, `service`, `model`):** Permite sustituir la interfaz de usuario o el mecanismo de almacenamiento sin reescribir las reglas de negocio.
* **Polimorfismo con `Vehiculo` abstracta:** Desacopla el cálculo de tarifas del tipo concreto de vehículo.
* **Constantes centralizadas:** Las tarifas residen en cada subclase y las capacidades máximas en `Disponibilidad`.
* **Documentación estructurada en `docs/`:** Organizada por fases (planeación, requisitos, diseño, pruebas y mantenimiento), incluyendo el diagrama UML editable en `docs/uml/`.
* **Casos de prueba documentados:** Proveen una base directa para migrarlos a pruebas unitarias automatizadas.
* **Control de versiones con Git:** Entrega final etiquetada como `v1.0.0` en la rama `main`.
