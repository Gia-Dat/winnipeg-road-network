## Codebase Overview

The application follows a simple command-driven architecture:

### Core Components

- **DBLoader**
  - Executes SQL queries.
  - Converts query results into record objects.

- **Records**
  - Represent the data returned by queries.
  - Each distinct query result format should have its own record class.

- **Printers**
  - Format and display record objects in tables.
  - Typically implemented using the `TablePrinter` utility.

- **Commands**
  - Each CLI command implements the `Command` interface.
  - Responsible for:
    - Collecting user input.
    - Calling the appropriate `DBLoader` method.
    - Displaying results using a printer.

### Utilities

- **ParsingHelper**
  - Simplifies collecting and validating user input.

- **ExceptionHandler**
  - Converts exceptions into user-friendly error messages.


### database_population/populate.py

Populates the SQL Server database from the cleaned Winnipeg road network datasets. The script creates all tables defined in `sql/create-tables.sql`, validates and transforms the source CSV data, and inserts records into the database using batched operations for improved performance. Data is inserted in batches of 5,000 records using `executemany()` to improve loading performance and reduce database transaction overhead.

Data loaded includes roads, segments, speed limits, school zones, plow zones, neighbourhoods, school divisions, wards, and addresses, along with their associated geographic point data.


## Database Schema

The database stores Winnipeg road network and municipal boundary information. The schema is organized around several core entities and their associated geographic coordinate data.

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

### Table Descriptions

| Table | Purpose |
|---------|---------|
| `road` | Stores roads, including their names, qualifiers, and measure ranges. |
| `roadPoint` | Geographic points defining the shape of a road. |
| `segment` | Individual segments of a road with lane count, street class, and direction information. |
| `segmentPoint` | Geographic points defining the shape of a road segment. |
| `speedLimit` | Speed limit zones along roads. |
| `speedLimitPoint` | Geographic points defining speed limit areas. |
| `schoolZone` | School zones associated with speed limit segments. |
| `address` | Civic addresses linked to roads, neighbourhoods, wards, school divisions, and plow zones. |
| `neighbourhood` | Winnipeg neighbourhoods. |
| `neighbourhoodWard` | Mapping between neighbourhoods and municipal wards. |
| `neighbourhoodPoint` | Geographic boundaries of neighbourhoods. |
| `schoolDivision` | School divisions and their websites. |
| `schoolDivisionWard` | Mapping between school divisions and wards. |
| `schoolDivisionPoint` | Geographic boundaries of school divisions. |
| `plowZone` | Snow plowing service zones. |
| `plowZonePoint` | Geographic boundaries of plow zones. |

### Geographic Data

Several entities include a corresponding `*Point` table. These tables store latitude and longitude coordinates that describe the geometry of roads, segments, speed limit regions, neighbourhoods, school divisions, and plow zones.

### Referential Integrity

Foreign key constraints are used throughout the schema to maintain consistency between related records. Most relationships use `ON DELETE CASCADE`, ensuring dependent records are automatically removed when a parent record is deleted.



## Application Flow

### Startup and Database Connection

The application begins execution in `Main.java`.

1. A `Scanner` is created to read user input from the command line.
2. A `DBConnection` object is used to establish a connection to the SQL Server database.
3. `DBConnection` reads database credentials from `auth.cfg`.
4. The credentials are used to create a JDBC connection to the database hosted on `uranium.cs.umanitoba.ca`.
5. The active database connection is passed to a `DBClient` instance.
6. Control is then handed to `CommandExecutor`, which starts the command-line interface.

```text
Main
 ├─ Scanner
 ├─ DBConnection
 │   └─ Reads auth.cfg
 ├─ JDBC Connection
 ├─ DBClient
 └─ CommandExecutor
```

### Command Line Interface

The command-line interface is managed by `CommandExecutor`.

When the application starts, a welcome message is displayed and the user is prompted to enter commands. The interface runs in a loop until the user enters `quit`.

Built-in commands include:

- `help` - Displays all available commands.
- `quit` - Exits the application.

The currently registered database commands are:

- `roadInfo`
- `ComputeLanePercentage`
- `InsertRoad`
- `InsertSegment`
- `DeleteAll`

### Command Execution Workflow

When a user enters a command:

1. `CommandExecutor` searches for a matching `Command` implementation.
2. The command's `execute()` method is called.
3. User input required by the query is collected.
4. The command calls the corresponding method in `DBClient`.
5. `DBClient` executes the database query.
6. Query results are converted into record objects.
7. A printer class formats and displays the results in the console.

```text
User Input
    ↓
CommandExecutor
    ↓
Command
    ↓
DBClient
    ↓
SQL Query
    ↓
Record Objects
    ↓
Printer
    ↓
Console Output
```

### Example: Road Information Query

The `roadInfo` command demonstrates the typical query flow.

1. The user enters the `roadInfo` command.
2. The application prompts for a road name.
3. `DBClient.getRoadInfo()` is called with the provided road name.
4. Results are returned as a collection of `RoadInfo` records.
5. `RoadInfoPrinter` formats and displays the results.

```text
roadInfo
    ↓
Enter road name
    ↓
DBClient.getRoadInfo()
    ↓
RoadInfo Records
    ↓
RoadInfoPrinter
    ↓
Displayed Results
```