# Task List — Refactorización y evolución

Evolución de la kata *Task List* (Codurance) para eliminar la obsesión por primitivos y añadir nuevas funcionalidades manteniendo el comportamiento existente mediante pruebas.

## Ejecución

Requisitos: Java 8+ (probado con JDK 25) y Maven, o compilación manual con `javac`.

```bash
mvn test
```

Ejecución manual de pruebas (sin Maven):

```powershell
$cp = "junit-4.13.1.jar;hamcrest-core-1.3.jar;java-hamcrest-2.0.0.0.jar"
javac -d out/main (Get-ChildItem src/main/java -Recurse -Filter *.java).FullName
javac -cp "out/main;$cp" -d out/test (Get-ChildItem src/test/java -Recurse -Filter *.java).FullName
java -cp "out/main;out/test;$cp" org.junit.runner.JUnitCore com.codurance.training.tasks.ApplicationTest com.codurance.training.tasks.DomainTest
```

## Funcionalidades

| Comando | Descripción |
|---|---|
| `add project <nombre>` | Crea un proyecto. |
| `add task <proyecto> <id> <descripción>` | Crea una tarea con ID alfanumérico personalizado. |
| `check <id>` / `uncheck <id>` | Marca/desmarca una tarea como hecha. |
| `deadline <id> <yyyy-MM-dd>` | Asigna fecha límite a una tarea. |
| `today` | Muestra tareas pendientes cuya fecha límite es hoy. |
| `delete <id>` | Elimina una tarea. |
| `view by project` | Lista tareas agrupadas por proyecto (reemplaza a `show`). |
| `view by date` | Lista tareas agrupadas por fecha de creación. |
| `view by deadline` | Lista tareas agrupadas por fecha límite (sin deadline al final). |
| `help` / `quit` | Ayuda y salida. |

`show` se mantiene como alias compatible de `view by project`.

## Decisiones de modelado

### Objetos de valor (dominio)
- `TaskId`: identifica una tarea. Valida que no sea vacío y que solo contenga caracteres alfanuméricos (sin espacios ni símbolos).
- `ProjectName`: nombre de proyecto válido.
- `TaskDescription`: descripción no vacía.
- `Deadline`: fecha límite (`yyyy-MM-dd`). Encapsula la comparación `isToday(clock)`.
- `CreationDate`: fecha de creación/asignación de la tarea, usada por `view by date`.

Los primitivos (`String`, `long`, `LocalDate`) quedan encapsulados como campos privados/estado interno de estos VOs.

### Entidades y agregados
- `Task`: entidad con identidad (`TaskId`). Comportamiento: `markDone()`, `markPending()`, `assignDeadline(...)`, `isDueToday(clock)`. No expone setters genéricos.
- `Project`: agrupa tareas y permite buscar/eliminar por `TaskId`.
- `TaskCatalog`: agregado raíz en memoria. Mantiene proyectos, garantiza unicidad de IDs, localiza tareas y ofrece consultas (`projects()`, `tasksDueToday()`, `tasksByDate()`, `tasksByDeadline()`).

### Frontera de primitivos / infraestructura
- **Dominio (`domain`)**: trabaja con VOs y entidades. Los casos de uso reciben/devuelven tipos de dominio; no se pasan IDs/fechas/descripciones como primitivos sueltos por la lógica de negocio.
- **Consola/infraestructura (`TaskList`, `console.SystemClock`)**: capa técnica de entrada/salida. Es la única que parsea texto, lee/escribe por consola y convierte datos externos a VOs (`new TaskId(...)`, `new Deadline(...)`). También es la que serializa VOs a texto para imprimir.
- **Puerto**: `Clock` abstrae la fecha actual; `SystemClock` es la implementación real y los tests usan un reloj fijo.

Los DTOs/registros no se mezclan con comportamiento: la salida se construye en la capa de consola a partir de objetos de dominio; las consultas del catálogo devuelven entidades/entradas de dominio (`TaskEntry`) sin lógica de presentación.

## Principios aplicados

- **CQS**: comandos que mutan estado (`addProject`, `addTask`, `markDone`, `markPending`, `assignDeadline`, `deleteTask`) separados de consultas (`tasksDueToday`, `tasksByDate`, `tasksByDeadline`, `projects`).
- **Responsabilidad única**: parseo/IO en consola, reglas en dominio, tiempo actual detrás de `Clock`.
- **OCP/polimorfismo**: la selección de vista (`view by ...`) delega en consultas del catálogo; añadir una vista nueva implica añadir una consulta/representación sin cambiar las reglas de las tareas.
- **DIP**: el dominio depende de la abstracción `Clock`, no de `LocalDate.now()`.
- **Tell, Don't Ask** en el modelo: las operaciones de negocio se expresan como métodos de dominio (`markDone`, `assignDeadline`, `isDueToday`).

## Pruebas

- `ApplicationTest`: pruebas de aceptación end-to-end por consola (comportamiento original + deadline, today, IDs personalizados, delete y vistas).
- `DomainTest`: pruebas unitarias del modelo de dominio (validación de `TaskId`, `Deadline`, reglas de catálogo).

Resultado: suite en verde.

Repositorio: https://github.com/JuanDiaz0709/gestor-de-tareas
