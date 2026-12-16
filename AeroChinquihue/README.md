# AeroChinquihue – Avance 3 (RA II)
Programación Orientada a Objetos 2024-2 · Universidad de Los Lagos

**Integrantes:** Mauricio Gonzalez, Matias Gutierrez, Sebastian Chiramo, Miguel Navarro

Software de gestión de vuelos, pasajes y encomiendas. Arquitectura MVC en Java con **JavaFX**:
`src/modelo`, `src/vista`, `src/controlador`.

## Ejecutar
Necesita JDK 17+ y el SDK de JavaFX (https://openjfx.io/). Con el SDK descargado (ruta a su carpeta `lib`):
```
javac --module-path RUTA_FX/lib --add-modules javafx.controls -encoding UTF-8 -d out $(find src -name '*.java')
java  --module-path RUTA_FX/lib --add-modules javafx.controls -cp out Main
```
O con Maven: `mvn javafx:run` (usa el `pom.xml` incluido).

**Claves de prueba:** Asistente → `asistente`  ·  Gerente → `gerente`

## Pruebas de la lógica (sin interfaz, no necesita JavaFX)
```
java -m jdk.compiler/com.sun.tools.javac.Main -encoding UTF-8 -d out_test $(find src/modelo src/controlador -name '*.java') src/PruebasLogica.java
java -cp out_test PruebasLogica
```
(o con `javac` normal). Son 48 pruebas; usan la carpeta `datos_prueba` y la borran al terminar.
`MainConsola` es una demo por consola del flujo de reserva.

## Funciones
- **Inicio de sesión** (`VentanaLogin`) con perfil Asistente o Gerente. El asistente ve Pasajes, Encomiendas y Clientes;
  el gerente ve además Vuelos, Destinos y su panel. "Cerrar sesión" vuelve al inicio.
- **Pasajes:** buscar vuelos por destino y fecha, elegir asiento, cotizar con descuentos, confirmar y pagar, cambiar medio de pago, cancelar.
- **Encomiendas:** precio por peso y destino, validación de la carga del avión, y botón que busca el
  primer vuelo con espacio para informar la fecha de entrega.
- **CRUD** de Clientes, Destinos y Vuelos (incluye vuelos extraordinarios).
- **Gerente:** resumen de ventas del día, vuelos en servicio con su disponibilidad, descuento excepcional (0–100 %),
  estado de emergencia y exportación del resumen a un archivo.
- Descuentos: 10 % a clientes con más de 10 vuelos; pasaje gratis al personal de emergencias en estado de emergencia.

## Archivos de texto (carpeta `datos/`, campos separados por `|`)
`destinos`, `clientes`, `vuelos`, `pasajes`, `encomiendas`, `estado` y `eventos` (bitácora), más
`comprobantes/comprobante_N.txt` (uno por venta) y `resumen_AAAA-MM-DD.txt` (cuando el gerente exporta).
Se guarda en cada cambio y se carga al abrir. La primera vez se crean 14 días de vuelos (2 por destino por día).
Para empezar de cero, borrar la carpeta `datos`.
