# Pruebas 
## Pruebas del Sistema

| Código | Funcionalidad | Datos de entrada | Resultado esperado | Resultado obtenido | Estado |
| :--- | :--- | :--- | :--- | :--- | :--- |
| **CP-01** | Registrar ingreso de vehículo | Categoría Carro, placa `ABC123`, marca Toyota | Ticket `0001` con placa, tipo, marca y hora de entrada | Ticket `0001`, Carro, `ABC123`, Toyota, entrada `10/12/2026 16:12:38` | Aprobado |
| **CP-02** | Registrar ingreso con formato inválido | Categoría Carro, placa `AB12`, marca Mazda | Mensaje de placa inválida; el vehículo no queda registrado | Muestra `"Mensaje Formato de placa inválido: 'AB12'. Debe tener 6 caracteres (ej. ABC123 o ABC12D)."` y solicita reingresar | Aprobado |
| **CP-03** | Registrar ingreso en el límite de capacidad | 10 microbuses con placas distintas (`ABC101` a `ABC110`) | El microbús número 10 se registra y la disponibilidad muestra `Microbuses: 0` | Se registran los 10 microbuses y el panel muestra `Microbuses: 0 disponibles` | Aprobado |
| **CP-04** | Registrar ingreso duplicado (regla de negocio) | Carro con placa `ABC123`, que ya está dentro | Mensaje de que el vehículo ya está en el parqueadero; no se crea otro ticket | Muestra `"MensajeEl vehículo con placa ABC123 ya se encuentra dentro del parqueadero. No se pudo registrar el ingreso."` | Aprobado |
| **CP-05** | Buscar vehículo inexistente | Opción 4 con la placa `ZZZ999` | Aviso de que el vehículo no fue encontrado; el programa sigue funcionando | Muestra `"[AVISO] EL vehiculo no fue encontrado"` y retorna al menú sin fallos | Aprobado |
| **CP-06** | Consultar disponibilidad de cupos | Registrar Moto `ABC12D`, marca Susuki; luego opción 3 | Ticket `0002`; Motos 49, Carros 29, Bicicletas 20, Microbuses 10 | Muestra `Motos: 49 disponibles`, `Carros: 30 disponibles`, `Bicicletas: 20 disponibles`, `Microbuses: 10 disponibles` *(ejecutado sin carro activo previo)* | Aprobado |
| **CP-07** | Registrar ingreso con parqueadero lleno | Microbús número 11, placa `ABC111` | Mensaje `"No hay espacio suficiente"`; no se registra | Muestra `"Mensaje No hay espacio suficiente"` y `"No se pudo registrar el ingreso."` | Aprobado |
| **CP-08** | Registrar salida y cobro | Opción 2 con la placa `ABC123` (menos de 1 minuto) | Recibo con tiempo total; cupo de carros liberado | Genera Recibo de Pago del Ticket `0001` (`ABC123`, tiempo `0 h 0 min 8 s`, tarifa `$15.000 COP`), liquidó `VALOR TOTAL : $0 COP` | Aprobado |

### Las evidencias estan en la carpeta de evidencias
