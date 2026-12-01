# User Guide

## Overview

The Winnipeg Road Network application provides a command-line interface for querying and managing a road network database hosted on Uranium SQL Server.

The application allows users to execute predefined queries, insert records, view road information, and perform administrative tasks through a simple command-line interface.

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

| Command | Description |
|----------|-------------|
| `roadInfo` | Display detailed information for a road |
| `ComputeLanePercentage` | Compute lane percentage statistics |
| `InsertRoad` | Insert a new road |
| `InsertSegment` | Insert a new segment |
| `DeleteAll` | Delete all database records |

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
