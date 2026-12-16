---
name: android-layered-architecture
description: 'Create or refactor Android Java applications using model, persistence DAO Bridge, singleton business service, Application-owned initialization, and MVC presentation with Activities as controllers and Actions plus XML as views. Use for greenfield Android apps, project architecture setup, package creation, UML domain modeling, SQLite DAOs, and presentation implementation.'
argument-hint: 'Describe the Android application domain, UML entities, features, and package name'
user-invocable: true
disable-model-invocation: false
---

# Android Layered Architecture Skill

Use this skill for Android Java applications that follow a domain model, persistence Bridge, singleton business service, and MVC presentation architecture.

## 1. Discover Project Context

Before changing code:

1. Read the existing package structure, Gradle configuration, UML/requirements, and database schema.
2. Identify the application namespace and Java package.
3. Identify domain entities and relationships.
4. Identify the public application features.
5. Identify persistence technologies and whether implementations already exist.
6. Preserve existing code where compatible; remove obsolete models and implementations when the requested architecture requires it.

Do not assume entity names or feature names from a previous project. The UML and requirements are the source of truth.

## 2. Package Structure

Create or maintain these packages:

- `<base>.model`
- `<base>.persistence.dao`
- `<base>.persistence.sqlite` or the selected persistence implementation
- `<base>.persistence.database`
- `<base>.business`
- `<base>.application`
- `<base>.presentation.action`
- `<base>.presentation.activity`

For an application namespace `com.example.orders`, adapt the package names naturally:

- `com.example.orders.model`
- `com.example.orders.persistence.dao`
- `com.example.orders.business`
- `com.example.orders.presentation.activity`

## 3. Model Package

Model classes are Java Beans representing UML entities.

Each Java Bean:
- uses private fields;
- provides a no-argument constructor;
- provides constructors useful to the application;
- provides public getters and setters;
- contains no Android, UI, SQLite, network, or framework dependencies;
- preserves UML cardinalities and bidirectional links.

Translate UML cardinalities into collection types and validation:

- `1` association: direct object reference;
- `0..1`: nullable direct object reference;
- `0..*` or `1..*`: collection property;
- exactly constrained cardinalities: collection validation and explicit state checks.

Never replace a UML object association with an unrelated primitive ID when the relationship is intentionally modeled as a Java object association.

## 4. Persistence Package

### DAO Interfaces

Use the Bridge/DAO pattern.

Create a DAO interface for each persistent aggregate or entity represented in the UML.

DAO interfaces:
- contain CRUD or repository operations required by the application;
- use model classes as parameters and return values;
- do not contain Android UI or business orchestration;
- do not expose SQL strings or `Cursor` objects.

One example form:

```java
public interface EntityDao {
    long insert(Entity entity);
    Entity getById(String id);
    List<Entity> getAll();
    boolean update(Entity entity);
    boolean deleteById(String id);
}
```

Adapt method names and types to the actual entities and requirements.

### Persistence Implementation

Create an implementation for each DAO interface:

- SQLite implementation uses `SQLiteOpenHelper` and `SQLiteDatabase`;
- in-memory implementation may use collections for tests or alternate environments;
- Remote implementation may use an API client if explicitly requested.

SQLite implementations:
- translate database rows into model objects;
- translate model objects into `ContentValues`;
- enforce foreign keys and constraints when appropriate;
- preserve UML cardinalities when reading and writing related entities.

## 5. Business Package

Create one feature-level application service interface.

Name it according to the domain when useful, for example:
- `QuizService` for quiz features;
- `OrderService` for order features;
- `InventoryService` for inventory features.

The interface contains application use cases, not persistence-only CRUD.

Examples:

- list domain records;
- filter records by a model entity;
- create a model aggregate;
- save a completed model;
- calculate a score or percentage;
- retrieve history;
- determine the best or aggregated result.

Keep technical CRUD in persistence. Keep application rules in the business implementation.

### Singleton Implementation

Create one singleton implementation of the service interface:

- private constructor;
- static `getInstance()` method;
- thread-safe lazy initialization;
- initialization method for injecting DAO interfaces;
- no DAO creation inside the service implementation.

Bridge rule:

```text
Business interface
    -> Singleton business implementation
    -> DAO interfaces
    -> Selected DAO implementation
```

This Bridge/DAO combination keeps persistence replaceable.

Initialize the singleton in `Application.onCreate()`:

```java
ServiceImpl implementation = ServiceImpl.getInstance();
implementation.initialize(entityDao, otherDao);
service = implementation;
```

Do not require Activities or every package to call `getInstance()`.

## 6. Application Ownership

The custom `Application` class owns the business service property:

```java
private ApplicationService applicationService;

public ApplicationService getApplicationService() {
    return applicationService;
}
```

Create and initialize it during `onCreate()`.

Create `AppContainer` if infrastructure or DAO construction is needed. It may own the database, DAOs, and infrastructure dependencies. It must not become the source of business-service access for Activities.

Activities obtain the business service from the application context:

```java
ApplicationService service
        = ((MyApplication) getApplicationContext()).getApplicationService();
```

## 7. Presentation MVC

### Activities are Controllers

Each Activity:
- obtains the service from the custom `Application`;
- calls feature-level service methods;
- loads and coordinates domain models;
- decides navigation;
- creates Intents and starts Activities;
- coordinates timers, state, and round/session-like lifecycle if required;
- calls an Action to bind and update the View;
- passes explicit callbacks for tap decisions.

An Activity must not:
- call `setContentView()`;
- call `findViewById()`;
- inflate layouts;
- set adapters;
- set direct view tap listeners;
- read EditText or Spinner values;
- manually format data for display;
- implement data persistence logic.

`setContentView()` and view access belong to the Action View or XML binding helper.

### Actions are Views

Every screen's Action class:
- receives the `Activity` in its constructor;
- binds `activity_*` XML;
- calls `setContentView()` and `findViewById()`;
- reads input fields;
- populates controls;
- formats model values for display;
- inflates dedicated `item_*` layouts;
- listens to taps;
- reports selected models or values through a listener interface.

Action classes must not:
- call the business service directly;
- decide navigation;
- insert or update persistence directly;
- implement application business rules.

Navigation decisions belong to the Activity.

## 8. XML Layout Rules

Create:
- one layout for each Activity screen;
- one dedicated layout for one repeated item only when needed;
- no hardcoded domain data in XML or Java.

Dynamic lists come from service/model data.

Repeated items may be rendered directly by the Action with layout inflation and a container. A RecyclerView or adapter is optional and should be selected only when the user explicitly requests it or large dynamic lists require it.

## 9. Listener Pattern

Use listener interfaces inside Action classes. Do not use Java method references for callbacks.

Example:

```java
public interface ItemSelectedListener {
    void onItemSelected(Item item);
}
```

Activity callback:

```java
action.bindItems(items,
        new Action.ItemSelectedListener() {
            @Override
            public void onItemSelected(Item item) {
                openDetails(item);
            }
        });
```

The Action listens for the tap and reports the selected model.
The Activity decides the navigation or application response.

## 10. Implementation Workflow

Create or modify work in this order:

1. Analyze the UML and requirements.
2. Create model Java Beans and enforce cardinalities.
3. Create DAO interfaces.
4. Create one or more persistence implementations through the Bridge.
5. Create the feature-level business interface.
6. Create the singleton business implementation.
7. Create or update `AppContainer` infrastructure ownership.
8. Initialize the singleton in the custom `Application`.
9. Create Action classes for XML/View behavior.
10. Create or update Activities as Controllers.
11. Create XML layouts.
12. Compile and validate.

## 11. Validation Checklist

Before finishing:

- no obsolete UML entities remain;
- model cardinalities are enforced;
- DAO signatures use current model types;
- persistence translates entities consistently;
- business interface exposes application features rather than low-level CRUD;
- only `Application.onCreate()` initializes the singleton business service;
- Activities obtain the service through `QuizApplication` or the project-specific custom `Application`;
- Activities contain controller decisions rather than XML rendering;
- Actions own XML binding and tap listeners;
- XML contains only visual structure;
- dynamic domain values are loaded from models or services;
- no field names, entities, or features are unnecessarily hardcoded;
- Java and XML compile without presentation or architecture errors.
