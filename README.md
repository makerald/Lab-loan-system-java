# Laboratorio Halcón (Java)

Java application to manage the loans of a university lab's materials and equipment. For several semesters the lab tracked everything on printed sheets and loose files. As demand grew, nobody knew for sure what was available or who had it, some returns were recorded late, and there was no clear history of each loan.

Final project for the Object-Oriented Programming course at Universidad Tecmilenio.

## What it does

A console menu with ten options, used by the lab's technical assistant:

1. Register a resource
2. Show the inventory (opens a Swing window with a table of every record)
3. Look up any resource, user or loan by ID
4. Update a resource
5. Register a user
6. Register a loan
7. Register a return
8. Update a user's contact details
9. Save data to a text file
10. Load data from the text file

There are three user profiles (Student, Teacher, Assistant), and each one has a different limit of active loans. Input is validated: invalid menu options, letters where a number is expected, unknown IDs and damaged lines in the data file are all handled without crashing.

## OOP design

- `ElementoLaboratorio` is the abstract base for anything with an ID and a name; `Recurso` and the abstract `Usuario` extend it.
- `Estudiante`, `Docente` and `Asistente` extend `Usuario`. Each overrides `getLimitePrestamos()`, so the loan limit is decided by polymorphism, not by `if` chains.
- `Consultable` is an interface shared by resources, users and loans, so any of them can be looked up by ID and shown in the same table.
- `Inventario` keeps resources, users and loans; `ArchivoDatos` saves and loads them; `VentanaInventario` (a `JFrame`) shows the table.

Class diagram:

![Class diagram](docs/uml/Clases_ProyectoFinal_LaboratorioHalcon.drawio.png)

The other UML diagrams (use cases, states, activity flow and sequences) are in [docs/uml](docs/uml). Screenshots of each test are in [docs/screenshots](docs/screenshots).

## How to run

Requires Java 8 or later.

```bash
javac -encoding UTF-8 -d out src/laboratoriohalconvirtual/*.java
cd data
java -cp ../out laboratoriohalconvirtual.LaboratorioHalconVirtual
```

Running it from `data/` loads `laboratorio_datos.txt`. From any other folder, the program starts with built-in sample data. The names, emails and phone numbers in the data file are made up.

It also opens in NetBeans: create a Java project and copy the `laboratoriohalconvirtual` package into `src`.

## Earlier versions

[early-versions](early-versions) holds the first version of the resource manager, written in Python and then rewritten in Java, before the project was redesigned with classes.
