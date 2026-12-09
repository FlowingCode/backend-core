[![License](https://img.shields.io/badge/license-Apache%202.0-blue.svg)](LICENSE.txt)

# Backend Core

Common utilities for backend enterprise application development.

Backend Core provides a set of modular libraries to help you implement clean architecture (three-tier, hexagonal, DDD) in your enterprise Java applications. It includes:

- **Model layer**: domain interfaces, DTOs, exceptions, and validation (`backend-core-model`)
- **Data layer**: persistence contracts (`backend-core-data`) and JPA-based implementations (`backend-core-data-impl`)
- **Service layer**: business logic contracts (`backend-core-business`) and default implementations (`backend-core-business-impl`)
- **Spring Boot integration**: auto-configuration support (`backend-core-business-spring-impl`)

## Features

- Generic CRUD interfaces and base implementations
- Declarative, annotation-driven query filters (`BaseFilter`) that build JPA Criteria queries
- Reusable service layering and transactional support
- Spring Boot integration for easy wiring
- Fully documented design and examples

## Getting Started

### Prerequisites

- Java 17 or higher
- Maven 3.x

### Build from Source

```bash
git clone https://github.com/FlowingCode/backend-core.git
cd backend-core
mvn clean install
```

## Usage

### Available Modules

| Module                             | Description                                                          |
|------------------------------------|----------------------------------------------------------------------|
| `backend-core-model`               | Domain interfaces, DTOs, filters, exceptions and validation          |
| `backend-core-data`                | DAO contracts (CRUD, Query, etc.)                                    |
| `backend-core-data-impl`           | JPA implementations for DAO contracts                                |
| `backend-core-business`            | Service contracts (business logic interfaces)                        |
| `backend-core-business-impl`       | Default implementations for business/service contracts               |
| `backend-core-business-spring-impl`| Spring Boot auto-configuration for services and repositories          |

Release versions are available from Maven Central. Add the desired module(s) to your project's dependencies:

```xml
<!-- Replace <artifactId> with the module(s) you need -->
<dependency>
  <groupId>com.flowingcode.backend-core</groupId>
  <artifactId>backend-core-data</artifactId>
  <version>X.Y.Z</version>
</dependency>
```

Snapshots are available at:

```xml
<repository>
  <id>flowingcode-snapshots</id>
  <url>https://maven.flowingcode.com/snapshots</url>
  <snapshots>
    <enabled>true</enabled>
  </snapshots>
</repository>
```

### Filtering with `BaseFilter`

To query entities, extend `BaseFilter` and annotate its fields. Each annotated field maps to an
entity attribute. A field set to `null` (or an empty or blank `String`) adds no condition.

```java
@Getter
@Setter
@Accessors(chain = true)
@SuperBuilder(toBuilder = true)
@NoArgsConstructor
public class PersonFilter extends BaseFilter {

  @Attribute("lastName") @Like(ignoreCase = true)
  private String lastName;           // lower(lastName) LIKE '%value%'

  @Attribute("birthDate") @From
  private LocalDate bornFrom;        // birthDate >= value

  @Attribute("birthDate") @To
  private LocalDate bornTo;          // birthDate <= value

  @Attribute("address.city.name")
  private String city;               // joins address and city, then name = value

  @Attribute("status") @In
  private Set<Status> statuses;      // status IN (values)
}
```

Pass the filter to any DAO built on `JpaDaoSupport` or `ConversionJpaDaoSupport`:

```java
PersonFilter filter = PersonFilter.builder()
    .lastName("doe")
    .bornFrom(LocalDate.of(1990, 1, 1))
    .addOrder("lastName", BaseFilter.Order.ASC)
    .maxResult(50)
    .build();

List<Person> people = personDao.filter(filter);
long total = personDao.count(filter);
```

Services built on `QueryServiceMixin`, `ConversionQueryServiceMixin` or `CrudServiceMixin`
expose the same `filter`, `filterWithSingleResult` and `count` overloads and delegate them to
the DAO:

```java
List<Person> people = personService.filter(filter);
long total = personService.count(filter);
```

`JpaCrudService` (Spring Data) does not support `BaseFilter` yet; its `BaseFilter` overloads
throw `UnsupportedOperationException`.

The available annotations are `@Attribute`, `@From`, `@To`, `@Like`, `@In`, `@Or` and
`@WhenNull`. For conditions that annotations cannot express, override the
`customizePredicates` or `customizeCriteria` hook in your DAO. See the
[BaseFilter specification](specs/base-filter.md) for the full rules.

The `QuerySpec` and `Constraint` API is deprecated in favor of `BaseFilter`. It still works, so
you can migrate at your own pace.

## Documentation

Design documentation is available in the source Markdown docs:

- [Design documentation](src/site/markdown/index.md)
- [BaseFilter specification](specs/base-filter.md)

## Release Notes

See the [GitHub releases](https://github.com/FlowingCode/backend-core/releases).

## Issue Tracking

Report bugs and request features on [GitHub Issues](https://github.com/FlowingCode/backend-core/issues).

## Contributing

Contributions are welcome! Please follow the process outlined below:

1. Fork this repository.
2. Create an issue for your contribution (bug or feature request), or select an existing one.
3. Develop and test your changes carefully; include only the minimum code required.
4. Reference the issue in your commit messages.
5. Send a pull request and comment on the issue once it's ready.

## License & Author

This library is distributed under Apache License 2.0. For license terms, see LICENSE.txt.

Backend Core is written by Flowing Code S.A.
