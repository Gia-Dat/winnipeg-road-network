# User Guide

## Overview

The Winnipeg Road Network application provides a command-line interface for 
querying and managing a road network database hosted on Uranium SQL Server.

The application allows users to execute predefined queries, insert records, 
view road information, and perform administrative tasks through a simple command-line 
interface.

---

## Requirements

- Java
- Microsoft SQL Server JDBC Driver (`mssql-jdbc-11.2.0.jre11.jar`)
- Access to the database hosted on `uranium.cs.umanitoba.ca`

---

## Authentication

Create a file named `auth.cfg` in the project root:

```ini
username=<username>
password=<password>
```

---

## Running the Application

Run `Main.java`.

The application will:

1. Connect to the database.
2. Launch the command-line interface.
3. Wait for user commands.

---

## Available Commands

### System Commands

| Command | Description |
|----------|-------------|
| `help` | Display available commands |
| `quit` | Exit the application |

### Database Commands

#### Load Commands

| Command | Description |
|---------|-------------|
| `searchRoads` | Search all roads by a keyword and get partial matches. |
| `searchAddresses` | Search all addresses by street and road, including partial matches. |
| `searchNeighbourhoods` | Search all neighbourhoods by a keyword and get partial matches. |
| `searchSchoolDivisions` | Search all school divisions by a keyword and get partial matches. |
| `roadInfo` | Get detailed information by segment for a road. |
| `lanePercent` | Computes the percentage of a given road with a specific number of lanes. |
| `aboveAverageWards` | Find wards with above-average address counts in their division. |
| `multi_PZ_neighbourhoods` | Find all neighbourhoods serviced by multiple plow zones. |
| `plowZoneImpactReport` | Given a plow zone, report its reach (impact of outage). |
| `addressPlowZone` | Find all plow zones that may service a given address (service calls). |
| `splitNeighbourhoods` | Find neighbourhoods split across school divisions. |
| `sharedNeighbourhoods` | Find neighbourhoods shared by two school divisions. |
| `schoolDivisionAddresses` | Get the total address count and the number within a school zone for each school division. |
| `neighbourhoodsSharedByPlowZones` | Get all neighbourhoods that are only partially covered by some plow zone. |
| `uncoveredNeighbourhoods` | Find the top 10 neighbourhoods with the highest share of addresses outside any plow zone compared to the city average. |
| `fluctuatingSpeedLimits` | Finds roads that contain both segments with high speed limits and segments with school zones. |
| `mostSpeedLimitChanges` | Prints the top 50 roads with the most speed limit changes. |

#### Insert Commands

| Command | Description |
|---------|-------------|
| `populateAll` | Populates all tables using the City of Winnipeg's data. |
| `insertRoad` | Adds a road to the database. |
| `insertSegment` | Adds a segment to the database for a given road. |
| `insertSpeedLimit` | Adds a speed limit to the database for a given road segment. |
| `insertSchoolZone` | Adds a school zone to the database for a given speed limit. |
| `insertPlowZone` | Adds a plow zone to the database. |
| `insertSchoolDivision` | Adds a school division to the database. |
| `insertSchoolDivisionWard` | Adds a ward to the database for a given school division. |
| `insertNeighbourhood` | Adds a neighbourhood to the database. |
| `insertNeighbourhoodWard` | Adds a ward to the database for a given neighbourhood. |
| `insertAddress` | Adds an address to the database on a given road, in specific neighbourhood and school division wards, and in a given plow zone. |

#### Delete Commands

| Command | Description |
|---------|-------------|
| `clear` | Deletes all data in the database. |

---

## Example Usage

```text
> roadInfo

Enter road name:
Portage Av
```
The application will retrieve matching road information and display the results in a formatted table.

All further commands will follow the same usage:

- Commands that require user input will prompt the user and explain the input requirements if failed.
- Commands that take no input will execute immediately.
- Commands that have a significant effect on the database as a whole will require user confirmation before execution.
