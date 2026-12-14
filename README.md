# ETL Pipeline (Java)

A small Extract-Transform-Load pipeline: reads a messy customer CSV, cleans it and writes
a validated file.

## What it does
- Trims whitespace and fixes name/country capitalization
- Lowercases and validates emails
- Rejects rows with missing names or invalid ages
- Removes duplicate emails

## Requirements
- JDK 11+

## Usage
```bash
java Etl.java                                  # raw_customers.csv -> clean_customers.csv
java Etl.java input.csv output.csv
```

## Ideas to extend
- Load into a database (JDBC + SQLite)
- Schedule it with cron or GitHub Actions
