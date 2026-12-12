# SAPRU – Sistema de Asignación Prioritaria de Residencias Universitarias

Proyecto de la asignatura **Estructuras de Datos (2016699)** – Universidad Nacional de Colombia.

## Descripción

La universidad tiene **cupos limitados** en sus residencias y debe asignarlos a los estudiantes que más los necesitan: **a menor puntaje socioeconómico, mayor prioridad**. SAPRU permite:

| RF | Funcionalidad | Estructura que lo resuelve | Complejidad |
|----|---------------|----------------------------|-------------|
| RF1 | Configurar los cupos disponibles | – | O(1) |
| RF2 | Registrar estudiante (ID, nombre, puntaje) | Tabla hash + Árbol AVL | O(log n) |
| RF3 | Consultar los datos completos por ID | **Tabla hash** | O(1) promedio |
| RF4 | Listar estudiantes por puntaje creciente | **Árbol AVL** (recorrido in-orden) | O(n) |
| RF5 | Asignar cupos empezando por el menor puntaje | **Árbol AVL** (in-orden parcial) · Montículo como alternativa comparada | O(log n + k) |
| RF6 | Listar quién obtuvo residencia y quién no | Árbol AVL + Lista dinámica | O(n) |
| RF7 | Modificar puntaje y reubicar al estudiante | Tabla hash + Árbol AVL (eliminar y reinsertar) | O(log n) |
| RF8 | Eliminar estudiante | Tabla hash + Árbol AVL | O(log n) |

**Todas las estructuras están implementadas desde cero** (tabla hash, árbol AVL, montículo mínimo y lista dinámica). El proyecto **no usa** las colecciones de Java (`ArrayList`, `HashMap`, `TreeMap`, `PriorityQueue`, etc.).

## Integrantes

* Julián Andrés Díaz Rodríguez
* Amir Alejandro Narvaez Zuñiga
* Simón Alzate Luna
* Simón Matías Sánchez Calvo
* Nicolás Prada Sánchez

## Lenguajes y tecnologías

* **Lenguaje:** Java 17 (JDK 17 o superior).
* **Interfaz gráfica:** Java Swing (incluida en el JDK; no hay que instalar nada más).
* **Sin librerías externas** ni herramientas de construcción: basta con el JDK.
* **IDE usado:** IntelliJ IDEA (opcional).
* **Control de versiones:** Git y GitHub.

---

## Instrucciones de instalación y ejecución

### 1. Requisito: tener el JDK 17 o superior

Abra una terminal y verifique:

```bash
java -version
javac -version
```

Ambos deben mostrar versión **17 o mayor**. Si `javac` no existe, instale un JDK desde una fuente oficial, por ejemplo [Eclipse Temurin (Adoptium)](https://adoptium.net/) o [Microsoft Build of OpenJDK](https://learn.microsoft.com/java/openjdk/download). Durante la instalación marque la opción de agregar Java al `PATH`.

### 2. Clonar el repositorio

```bash
git clone https://github.com/jdiaz-rz/Proyecto_Residencias_UNAL.git
cd Proyecto_Residencias_UNAL
```

### 3. Ejecutar (la forma más fácil)

Los scripts compilan todo y abren el programa.

**Windows** (doble clic en `ejecutar.bat`, o desde la terminal):

```bat
ejecutar.bat               :: abre la ventana del prototipo
ejecutar.bat pruebas       :: corre las pruebas funcionales
ejecutar.bat rendimiento   :: corre el análisis de rendimiento (1 a 3 minutos)
```

**macOS / Linux:**

```bash
sh ejecutar.sh               # abre la ventana del prototipo
sh ejecutar.sh pruebas       # corre las pruebas funcionales
sh ejecutar.sh rendimiento   # corre el análisis de rendimiento (1 a 3 minutos)
```

### 4. Ejecutar a mano (sin scripts)

Desde la carpeta del proyecto:

```bash
# Compilar (Windows PowerShell)
javac -encoding UTF-8 -d bin -sourcepath src src/unal/residencias/*.java src/unal/residencias/estructuras/*.java src/unal/residencias/utils/*.java src/unal/residencias/ui/*.java src/unal/residencias/pruebas/*.java

# Compilar (macOS / Linux)
javac -encoding UTF-8 -d bin $(find src -name "*.java")

# Abrir la ventana del prototipo
java -Xmx2g -cp bin unal.residencias.Main

# Pruebas funcionales (57 pruebas de correctitud)
java -cp bin unal.residencias.pruebas.PruebasFuncionales

# Análisis de rendimiento (genera resultados/rendimiento.csv y las gráficas PNG)
java -Xmx3g -cp bin unal.residencias.pruebas.MainPruebasRendimiento
```

> **Importante:** el código tiene tildes y "ñ"; por eso se compila con `-encoding UTF-8`.

### 5. Ejecutar desde IntelliJ IDEA

1. `File > Open...` y elegir la carpeta del proyecto.
2. En `File > Project Structure > Project`, seleccionar un SDK 17 o superior.
3. Marcar la carpeta `src` como *Sources Root* (clic derecho > *Mark Directory as*).
4. Abrir `src/unal/residencias/Main.java` y presionar ▶ junto a `main`.

---

## Cómo usar el prototipo

1. **Cargar datos:** en *4. Datos de prueba y archivos* pulse **Cargar archivo...** y elija `datos/estudiantes_ejemplo.csv` (25 estudiantes y 8 cupos), o pulse **Generar aleatorios** con la cantidad que quiera (hasta 1.000.000).
2. **Asignar cupos (RF1, RF5):** escriba los cupos, elija la estructura (*Árbol AVL* o *Montículo mínimo*) y pulse **Asignar cupos**. La barra inferior muestra cuánto tardó.
3. **Ver resultados (RF4, RF6):** pestañas *Todos por puntaje*, *Con residencia* y *Sin residencia*. Las filas verdes tienen residencia.
4. **Consultar, modificar o eliminar (RF3, RF7, RF8):** escriba un ID (o haga doble clic en una fila) y pulse **Buscar**. El botón **Comparar con árbol** mide la búsqueda por ID en la tabla hash contra recorrer el árbol AVL. Si ya había asignación, al modificar o eliminar los cupos se recalculan solos.
5. **Ver las estructuras por dentro:** la pestaña *Árbol AVL (dibujo)* muestra el árbol real, con el factor de balance de cada nodo. La pestaña *Montículo (dibujo)* muestra el montículo como árbol y como arreglo, y permite **extraer el mínimo** paso a paso.
6. **Guardar archivo:** guarda los estudiantes y los cupos en un `.csv` para volver a cargarlos después.

Formato del archivo (separado por `;`, en UTF-8):

```text
#cupos;8
id;nombre;puntaje
1012345601;Ana María Gómez Rojas;245
```

---

## Análisis de rendimiento

`MainPruebasRendimiento` mide cada operación con `System.nanoTime()` para **n = 10⁴, 10⁵ y 10⁶** estudiantes aleatorios. Hace 1 ejecución de calentamiento (no se cuenta) y **5 repeticiones** medidas, y reporta el promedio, la desviación estándar, el mínimo y el máximo. Las operaciones individuales se miden sobre 10.000 operaciones y se reporta el costo por operación. Las mediciones se hacen **sin la interfaz gráfica**, para que el dibujo no afecte los tiempos.

Resultados en `resultados/`: `rendimiento.csv` y las gráficas `grafica_insercion.png`, `grafica_busqueda.png`, `grafica_asignacion.png` y `grafica_operaciones.png` (escala log-log).

Promedios obtenidos en un portátil con Windows 11 y Java 17 (pueden variar según el equipo):

| Operación | Complejidad | n = 10⁴ | n = 10⁵ | n = 10⁶ |
|-----------|-------------|--------:|--------:|--------:|
| Buscar por ID – **tabla hash** | O(1) | 46 ns | 176 ns | 290 ns |
| Buscar por ID – recorriendo el AVL | O(n) | 0,04 ms | 1,5 ms | 29 ms |
| Insertar n en la tabla hash | O(n) | 1,3 ms | 26 ms | 551 ms |
| Insertar n en el árbol AVL | O(n log n) | 2,1 ms | 59 ms | 1.321 ms |
| Modificar puntaje (RF7: hash + AVL) | O(log n) | 0,6 µs | 1,8 µs | 4,2 µs |
| Eliminar en el AVL | O(log n) | 0,19 µs | 0,68 µs | 1,5 µs |
| **Asignar n/10 cupos con el AVL** | O(log n + k) | 0,03 ms | 0,20 ms | 4,6 ms |
| Asignar n/10 cupos con el montículo | O(n + k log n) | 0,62 ms | 8,1 ms | 209 ms |

**Conclusiones principales:**

* La tabla hash encuentra a un estudiante por su ID **unas 100.000 veces más rápido** que recorrer el árbol con 10⁶ estudiantes. El árbol está ordenado por puntaje y no por ID, así que sin la hash habría que revisarlo completo.
* Para asignar cupos, el **árbol AVL es unas 45 veces más rápido** que el montículo con 10⁶ estudiantes. Como el sistema ya mantiene el AVL ordenado (lo necesita para RF4 y RF7), basta con leer sus primeros k nodos. El montículo, en cambio, debe construirse desde cero cada vez (O(n)). Por eso el sistema usa el AVL por defecto y deja el montículo como alternativa medida.
* El crecimiento del tiempo por operación en la tabla hash (de 46 a 290 ns) no se debe al algoritmo, que sigue siendo O(1). Se debe a la memoria caché: con 10⁶ estudiantes los datos ya no caben en la caché del procesador.

---

## Estructura del proyecto

```text
Proyecto_Residencias_UNAL/
├── README.md
├── ejecutar.bat / ejecutar.sh            # Compilan y ejecutan (ventana, pruebas o rendimiento)
├── datos/
│   └── estudiantes_ejemplo.csv           # 25 estudiantes de ejemplo para la demostración
├── resultados/                           # CSV y gráficas del análisis de rendimiento (entrega final)
├── analisis_avl.csv, analisis_lista.csv  # Resultados de la entrega 2
└── src/unal/residencias/
    ├── Main.java                         # Punto de entrada: abre la ventana
    ├── Estudiante.java                   # Entidad: ID, nombre, puntaje y estado de asignación
    ├── GestorResidencias.java            # Lógica de RF1 a RF8 (une hash, AVL y montículo)
    ├── MainPruebasAVL.java               # Pruebas de rendimiento de la entrega 2 (AVL)
    ├── MainPruebasLista.java             # Pruebas de rendimiento de la entrega 2 (lista)
    ├── estructuras/
    │   ├── TablaHash.java                # Tabla hash con encadenamiento y redimensionamiento
    │   ├── ArbolAVL.java                 # Árbol AVL: insertar, eliminar, buscar, recorridos
    │   ├── NodoAVL.java                  # Nodo del AVL con su altura
    │   ├── MonticuloMin.java             # Montículo mínimo sobre arreglo (heapify O(n))
    │   └── ListaDinamica.java            # Arreglo que duplica su capacidad
    ├── utils/
    │   ├── GeneradorDatos.java           # Datos aleatorios con IDs únicos
    │   └── ArchivoCSV.java               # Guardar y cargar estudiantes
    ├── ui/
    │   ├── VentanaPrincipal.java         # Ventana, pestañas y barra de estado
    │   ├── PanelOperaciones.java         # Formularios de RF1 a RF8
    │   ├── PanelArbolAVL.java            # Dibujo del árbol AVL
    │   ├── PanelMonticulo.java           # Dibujo del montículo (árbol + arreglo)
    │   ├── ModeloTablaEstudiantes.java   # Conecta la lista dinámica con las tablas
    │   └── Estilo.java                   # Colores, letras, botones y tarjetas de la interfaz
    └── pruebas/
        ├── PruebasFuncionales.java       # 57 pruebas de correctitud
        ├── MainPruebasRendimiento.java   # Análisis empírico (10^4, 10^5, 10^6)
        └── GraficaLineas.java            # Dibuja las gráficas PNG (Java puro)
```
