# ARSW - Laboratorio 02: Sincronización y Concurrencia en Java

Este laboratorio explora conceptos avanzados de concurrencia en Java, incluyendo sincronización de hilos mediante monitores, el patrón wait/notify, y la gestión segura de recursos compartidos en aplicaciones multi-hilo. El laboratorio consta de dos proyectos principales: **PrimeFinder** y **SnakeRace**.

## Descripción del Proyecto

El laboratorio está dividido en dos partes:

1. **PrimeFinder**: Implementación de búsqueda de números primos usando múltiples hilos con control de pausa/reanudación mediante sincronización(wait/notify).

2. **SnakeRace**: Juego concurrente de carreras de serpientes donde cada serpiente es controlada por un hilo independiente.

## Estructura del Proyecto

```
ARSW-LAB02/
├── PrimeFinder/
│   ├── src/
│   └── pom.xml
├── SnakeRace/
│   ├── src/
│   └── pom.xml
└── README.md
```

## Prerequisitos

### Software Requerido

- **Java JDK**: Versión 8 o superior
- **Maven**: Versión 3.6 o superior
- **IDE**: IntelliJ IDEA, Eclipse, o VS Code con extensiones de Java

## Instalación y Configuración

### 1. Clonar o Descargar el Repositorio

```bash
cd ARSW-LAB02
```

### 2. Compilar los Proyectos

#### PrimeFinder

```bash
cd PrimeFinder
mvn clean compile
```

#### SnakeRace

```bash
cd SnakeRace
mvn clean compile
```

## Ejecución de los Proyectos

### PrimeFinder

```bash
mvn exec:java
```
### SnakeRace

```bash
mvn -q -DskipTests exec:java -Dsnakes=4
```

Para ejecutar con más serpientes:

```bash
mvn -q -DskipTests exec:java -Dsnakes=20
```

---

## Actividades del Laboratorio

## Parte I — (Calentamiento) wait/notify en un programa multi-hilo

Mediante el uso de las funciones de concurrencia synchronized, wait() y notifyAll(), se logró pausar la ejecución de los hilos permitiendo la impresión de los números primos encontrados por cada uno de ellos. Además, se utilizó Scanner para controlar la reanudación de la ejecución presionando Enter. Al llamar el método notifyAll(), todos los hilos en espera son despertados y continúan su procesamiento desde el punto en el que fueron pausados.

![alt text](docs/images/1.png)

![alt text](docs/images/2.png)

**Ejecucion:**

![alt text](docs/images/3.png)
---

## Parte II — SnakeRace Concurrente (núcleo del laboratorio)

### 1. Análisis de Concurrencia

**Explica cómo el código usa hilos para dar autonomía a cada serpiente.**

- Se hace uso concurrencia para otorgar autonomía a cada serpiente del juego haciendo que cada una se ejecute de manera independiente mediante su propio hilo de ejecución. Esto se realiza principalmente en la clase SnakeRunner que implementa la interfaz Runnable.

    Cada instancia de SnakeRunner está asociada a una única serpiente Snake donde en el metodo run() se define el movimiento cuando choca con un obstaculo o encuentra un turbo, aumentando su velocidad.

**Condiciones de Carrera Identificadas**

- Una posible condición de carrera se presenta en el método randomEmpty() ya que es utilizado por múltiples hilos para generar posiciones de nuevos elementos en el tablero. Al no estar sincronizado y depender del mismo tablero, dos hilos pueden seleccionar simultáneamente la misma posición vacía y generar inconsistencias en la ubicación de los elementos.

**Colecciones y Estructuras No Seguras**
- Por defecto, se consideran colecciones no thread-safe HashMap y HashSet, ya que son estructuras que no garantizan seguridad en concurrencia cuando múltiples hilos acceden a ellas. Por esta razón, es necesario controlar su acceso mediante metodos como synchronized. Sin embargo, no es necesario en nuestro caso.

**Ocurrencias de espera activa (busy-wait) o de sincronizacion innecesaria.**
- Se evidencia sincronización innecesaria en los métodos mice(), turbo(), teleports() y obstacles(), ya que únicamente son accedidos por la UI y se utilizan solo para operaciones de lectura.

### 2. Correcciones Mínimas y Regiones Críticas

#### Corrección #1:

**Problema original**: Metodo randomEmpty() sin el metodo synchronized.

**Solución**:
```java
private synchronized Position randomEmpty() {}
```
**Justificación**: Multiples hilos pueden acceder a este metodo para generar posiciones de nuevos elementos.

#### Corrección #3:

**Problema original**: Uso de synchronized para turbo(), mice(), etc. Siendo metodos que solo la UI accede.

**Solución**:
```java
public Set<Position> mice() { return new HashSet<>(mice); }
public Set<Position> obstacles() { return new HashSet<>(obstacles); }
public Set<Position> turbo() { return new HashSet<>(turbo); }
public Map<Position, Position> teleports() { return new HashMap<>(teleports); }
```

### 3. Control de Ejecución Seguro (UI)

**Botones implementados**:
- **Start**: Inicia el juego.
- **Pause**: Pausa el juego. Muestra la serpiente viva mas larga.
- **Resume**: Reanuda el juego notificando a cada unos de los hilos correspondientes (notifyAll).

### Evidencia

#### Inicio del Juego:

![Inicio](docs/images/4.png)

#### Juego en Ejecución:

![Ejecucion](docs/images/5.png)

#### Pausa:

![Pausa](docs/images/6.png)

#### Reanudación:

![alt text](docs/images/7.png)

### 4. Robustez Bajo Carga

Haciendo una prueba con 20 serpientes verificamos que corre sin excepciones de concurrencia.

![alt text](docs/images/8.png)

---

## Autor

* **Juan Sebastian Puentes Julio**

## Referencias

- [Wait and Notify Methods](https://docs.oracle.com/javase/8/docs/api/java/lang/Object.html)
- Documentación del curso ARSW - ECI
