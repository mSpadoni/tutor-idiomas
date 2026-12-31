---
name: arquitectura-modulos
description: "Usala siempre que crees, muevas o revises clases del backend, para saber en qué carpeta va cada una y quién puede usar a quién en módulos hexagonales, MVC con CQRS o en capas."
---
# Arquitectura de cada módulo

Antes de crear una clase, mirá qué arquitectura tiene su módulo. No la cambies ni la mezcles sin preguntar.

- **Hexagonal:** `cards`, `llm` y `speech`.
- **MVC con CQRS:** `progress`.
- **MVC:** `phonetics`.
- **En capas:** `users` y `reader`.

## Reglas para todos
- Lo que está suelto en la carpeta del módulo es público. Lo que está en subcarpetas es interno, aunque la clase sea `public`.
- Un módulo usa de otro solo su parte pública: un servicio, un dato o un evento. Nunca sus tablas ni sus repositorios.
- Dos módulos no pueden depender uno del otro en círculo. Si hace falta, usá un evento.
- Cada módulo tiene su carpeta `errors/`, en Java puro. Sus errores heredan de `InvalidDataException` (400), `NotFoundException` (404) o `ConflictException` (409), de `shared/errors/`. No lleva manejador propio: los atiende `ApiErrorHandler`.

## Hexagonal: cards
```
cards/
├── CardReviewed.java     evento público
├── domain/               Card, Level, ReviewSchedule
├── application/          ReviewCardUseCase
│   └── port/             CardRepository (interfaz)
├── adapter/
│   ├── in/web/           CardController y sus DTO
│   └── out/persistence/  CardEntity, JpaCardRepository
└── errors/
```
- **Dependencias:** `adapter` → `application` → `domain`. Nunca al revés.
- **`domain`:** las reglas. Java puro: sin Spring, sin JPA y sin leer el reloj.
- **`application`:** un caso de uso por acción. Si solo devuelve lo que da un repositorio, va junto con la acción relacionada: leer un ajuste y cambiarlo son una sola clase. Busca los datos, llama al dominio, guarda y publica el evento. Abre la transacción.
- **`port`:** interfaces de lo que el caso de uso necesita de afuera.
- **`adapter`:** lo que toca tecnología. El controller traduce HTTP; el repositorio traduce entre `Card` y `CardEntity`.
- **Tests:** el dominio, sin Spring; el caso de uso, con un repositorio en memoria; los adaptadores, con Testcontainers.

## MVC con CQRS: progress
```
progress/
├── controller/   ProgressController
├── command/      ReviewRecorder (escribe)
├── query/        ProgressQueries (lee)
├── model/        ReviewRecord, su repositorio y StreakCalculator
├── view/         ProgressView (lo que se devuelve)
└── errors/
```
- **CQRS de nivel 1:** escritura y lectura en clases separadas, con la misma base y las mismas tablas. Sin caché, sin otra base y sin event sourcing.
- **`command`:** escucha `CardReviewed` y guarda el repaso. No devuelve datos.
- **`query`:** arma las estadísticas. No modifica nada: `@Transactional(readOnly = true)`.
- **`controller`:** recibe el pedido y llama a `query`. No tiene cálculos.
- **`model`:** los cálculos, como la racha, son funciones puras que reciben `today`.
- **Tests:** los cálculos, sin Spring; `command` y `query`, con Testcontainers.

## MVC: phonetics
```
phonetics/
├── controller/   PhoneticsController
├── model/        datos, su repositorio y los cálculos
├── view/         PhoneticsView (lo que se devuelve)
└── errors/
```
- **`controller`:** recibe el pedido, usa el `model` y devuelve la `view`. No tiene cálculos.
- **`model`:** los datos y las reglas, que son pocas.
- **`view`:** el JSON que recibe React. Nunca se devuelve una entidad.
- No tiene `service`. Si las reglas crecen, avisá y proponé pasarlo a capas.

## En capas: users y reader
`controller` → `service` → `repository`. El controller no llama al repositorio ni devuelve entidades.

## Antes de terminar
- [ ] Cada clase está en la carpeta que le corresponde.
- [ ] `domain` no importa nada de `org.springframework` ni de `jakarta.persistence`.
- [ ] Ningún módulo usa una subcarpeta de otro.
- [ ] El test de límites de Spring Modulith pasa.

Decí qué clases creaste, en qué carpeta y por qué van ahí.
