# Developer Guide

## Architecture Overview

The application follows a command-driven architecture that separates database access, business logic, and result presentation.

```text
User
  ↓
CommandExecutor
  ↓
Command
  ↓
DBLoader / DBWriter / DBEraser
  ↓
SQL Database
  ↓
Record Objects
  ↓
Printer
  ↓
Console Output
```

---

## Application Startup

Application execution begins in `Main.java`.

### Startup Flow

1. Create a `Scanner` for user input.
2. Establish a database connection through `DBConnection`.
3. Read credentials from `auth.cfg`.
4. Create `DBLoader`, `DBWriter`, and `DBEraser` using the active connection.
5. Start the command-line interface through `CommandExecutor`.
6. Read input from user through command-line interface and identifies a query.

```text
Main
 ├─ Scanner
 ├─ DBConnection
 │   └─ Reads auth.cfg
 ├─ JDBC Connection
 ├─ DBClient
 └─ CommandExecutor
```

---

## Command Execution Flow

Every command follows the same sequence:

```text
User Input
    ↓
CommandExecutor
    ↓
Command
    ↓
DBLoader / DBWriter / DBEraser
    ↓
SQL Query
    ↓
ResultSet
    ↓
Record Objects
    ↓
Printer
    ↓
Console Output
```

---

## Core Components

### DBConnection

Responsible for:

- Reading credentials from `auth.cfg`
- Creating the JDBC connection
- Returning the database connection to the application

### DBLoader / DBWriter / DBEraser

Responsible for:

- Executing SQL queries
- Converting query results into record objects
- Returning structured query results to commands

### Commands

Each user command implements the `Command` interface.

Responsibilities:

- Collect user input
- Validate input
- Call the appropriate database client method
- Display results
- Handle exceptions

### Records

Record classes represent structured query results returned from the database.

Each distinct query result should have its own record class.

### Printers

Printer classes format records for console output.

Responsibilities:

- Display column headings
- Format table rows
- Present query results consistently

### ParsingHelper

Provides helper methods for collecting and validating user input.

### ExceptionHandler

Converts exceptions into user-friendly error messages.

---

## Database Population

The database is populated using:

```text
database_population/populate.py
```

Responsibilities:

- Create tables defined in `sql/create-tables.sql`
- Validate and transform source datasets
- Insert cleaned Winnipeg road network data
- Perform batched inserts for improved performance

Current batch size:

```text
5000 records
```

---

## Database Schema

### Schema Overview

```text
Road
 ├─ RoadPoint
 ├─ Segment
 │   └─ SegmentPoint
 ├─ SpeedLimit
 │   ├─ SpeedLimitPoint
 │   └─ SchoolZone
 │
 └─ Address

Neighbourhood
 ├─ NeighbourhoodWard
 ├─ NeighbourhoodPoint
 └─ Address

SchoolDivision
 ├─ SchoolDivisionWard
 ├─ SchoolDivisionPoint
 └─ Address

PlowZone
 ├─ PlowZonePoint
 └─ Address
```

---

## Example Query Flow

The `roadInfo` command demonstrates a complete query lifecycle.

```text
roadInfo
    ↓
Enter road name
    ↓
DBLoader.getRoadInfo()
    ↓
RoadInfo Records
    ↓
RoadInfoPrinter
    ↓
Displayed Results
```

---

## Extending the Application

### Adding a New Query

1. Create a new record class representing the query result.
2. Create a printer class for displaying the result.
3. Add a method to the appropriate database client that executes the query and constructs record objects.
4. Create a new `Command` implementation.
5. Register the command in the `COMMANDS` array within `CommandExecutor`.

### Query Development Workflow

```text
User Input
    ↓
Command
    ↓
DBLoader / DBWriter / DBEraser
    ↓
SQL Query
    ↓
ResultSet
    ↓
Record Object(s)
    ↓
Printer
    ↓
Console Output
```