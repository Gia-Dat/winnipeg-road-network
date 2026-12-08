# City of Winnipeg Road Network

This repository is a command-line interface and a database client for the 
Winnipeg Road Network database, hosted on Microsoft SQL Server. 
The database stores detailed information about roads, addresses, neighbourhoods, 
school zones, and plow zones across the city.
Users can execute a wide range of complex queries on the data, then view the results 
in tabular form. They can also insert data into individual tables, or populate the
entire database using the City of Winnipeg's official data (CSV files 
downloaded from https://data.winnipeg.ca/). 

## Authentication

Before the running the application, create a file called `auth.cfg` in the
root directory containing the following:

```bash
username=
password=
```

## Running The Application

To run the project, navigate to the root directory and run
```bash
make
make run
```

## Populating The Database

To populate the database, first run the application by following the above
instructions. 
Then, delete any existing data by running `clear` (you will be prompted to type 
the command a second time to confirm your intentions).
Finally, populate the database with the City of Winnipeg's data by running
`populateAll`. Note that inserting into the Address table might take a few
minutes.

## Codebase Overview

The application follows a simple command-driven architecture:

### Core Components

- **Database Client**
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
    - Calling the appropriate database client method.
    - Displaying results using a printer.

### Utilities

- **ParsingHelper**
  - Simplifies collecting and validating user input.

- **ExceptionHandler**
  - Converts exceptions into user-friendly error messages.

### Populate.java

Populates the SQL Server database from the cleaned Winnipeg road network datasets.
The script creates all tables defined in `sql/create-tables.sql`, validates and 
transforms the source CSV data, and inserts records into the database using batched 
operations for improved performance. Data loaded includes roads, segments, 
speed limits, school zones, plow zones, neighbourhoods, school divisions, wards, 
and addresses.

## Database Schema

The database stores Winnipeg road network and municipal boundary information. 
The schema is organized around several core entities and their associated geographic 
coordinate data.

### Schema Overview

```text
Road
 ├─ Segment
 ├─ SpeedLimit
 │   └─ SchoolZone
 └─ Address

Neighbourhood
 ├─ NeighbourhoodWard
 └─ Address

SchoolDivision
 ├─ SchoolDivisionWard
 └─ Address

PlowZone
 └─ Address
```

### Table Descriptions

| Table | Purpose |
|---------|---------|
| `road` | Stores roads, including their names, qualifiers, and measure ranges. |
| `segment` | Individual segments of a road with lane count, street class, and direction information. |
| `speedLimit` | Speed limit zones along roads. |
| `schoolZone` | School zones associated with speed limit segments. |
| `address` | Civic addresses linked to roads, neighbourhoods, wards, school divisions, and plow zones. |
| `neighbourhood` | Winnipeg neighbourhoods. |
| `neighbourhoodWard` | Mapping between neighbourhoods and municipal wards. |
| `schoolDivision` | School divisions and their websites. |
| `schoolDivisionWard` | Mapping between school divisions and wards. |
| `plowZone` | Snow plowing service zones. |

### Referential Integrity

Foreign key constraints are used throughout the schema to maintain consistency 
between related records. Most relationships use `ON DELETE CASCADE`, ensuring 
dependent records are automatically removed when a parent record is deleted.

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

When the application starts, a welcome message is displayed and the user is 
prompted to enter commands. The interface runs in a loop until the user enters `quit`.

Built-in commands include:

- `help` - Displays all available commands.
- `quit` - Exits the application.

The currently registered database commands are:

A. Basic lookup queries
   - `searchRoads`
   - `searchAddresses`
   - `searchNeighbourhoods`
   - `searchSchoolDivisions`
   - `roadInfo`


B. Complex/analytical queries
   - `lanePercent`
   - `aboveAverageWards`
   - `multi_PZ_neighbourhoods`
   - `plowZoneImpactReport`
   - `addressPlowZone`
   - `splitNeighbourhoods`
   - `sharedNeighbourhoods`
   - `schoolDivisionAddresses`
   - `neighbourhoodsSharedByPlowZones`
   - `uncoveredNeighbourhoods`
   - `fluctuatingSpeedLimits`
   - `mostSpeedLimitChanges`


C. Population queries
   - `populateAll`
   - `insertRoad`
   - `insertSegment`
   - `insertSpeedLimit`
   - `insertSchoolZone`
   - `insertPlowZone`
   - `insertSchoolDivision`
   - `insertSchoolDivisionWard`
   - `insertNeighbourhood`
   - `insertNeighbourhoodWard`
   - `insertAddress`


D. Deletion queries
   - `clear`

### Command Execution Workflow

When a user enters a command:

1. `CommandExecutor` searches for a matching `Command` implementation.
2. The command's `execute()` method is called.
3. User input required by the query is collected.
4. The command calls the corresponding method in the database client.
5. The database client executes the database query.
6. Query results are converted into record objects.
7. A printer class formats and displays the results in the console.

```text
User Input
    ↓
CommandExecutor
    ↓
Command
    ↓
Database Client Module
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
3. `DBLoader.getRoadInfo()` is called with the provided road name.
4. Results are returned as a collection of `RoadInfo` records.
5. `RoadInfoPrinter` formats and displays the results.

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