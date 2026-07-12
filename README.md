# Spring Batch CSV Pipeline

A Spring Boot 3 / Spring Batch application that imports, validates, enriches and reports CSV data through a multi-step pipeline.

## Architecture

```
WORK/in/*.csv
      │
      ▼
┌─────────────────┐
│   importStep    │  Chunk-oriented (reader → processor → writer)
│   chunk size=10 │  Skip limit: 100
└────────┬────────┘
         │ COMPLETED
         ▼
┌─────────────────┐
│   enrichStep    │  Tasklet
│   DB → metadata │  category, statut, date
└────────┬────────┘
         │ COMPLETED
         ▼
┌─────────────────┐
│   reportStep    │  Tasklet
│   Génère .txt   │  Rapport de synthèse
└────────┬────────┘
         │ COMPLETED
         ▼
┌─────────────────┐
│   cleanupStep   │  Tasklet
│   Résumé final  │  ExecutionContext
└─────────────────┘
```

## Tech Stack

- Java 17+
- Spring Boot 3.5.15
- Spring Batch 5.2.6
- Spring Data JPA + H2
- Maven

## Project Structure

```
src/main/java/com/dataprocessor/batch/
├── config/
│   └── BatchConfig.java           Job + Step definitions
├── reader/
│   └── CsvFileReader.java         Custom ItemReader
├── processor/
│   ├── LineProcessor.java         Validation + transform
│   └── ValidationException.java   Custom exception
├── writer/
│   └── RecordWriter.java          DB persistence
├── step/
│   ├── EnrichTasklet.java         Step 2: enrichment
│   ├── ReportTasklet.java         Step 3: report generation
│   └── CleanupTasklet.java        Step 4: final summary
├── listener/
│   ├── JobCompletionListener.java Export + archive
│   ├── BatchSkipListener.java     Skip handling
│   ├── LoggingStepListener.java   Step tracing
│   └── ProcessingContext.java     Results accumulator
├── data/
│   ├── ImportRecord.java          JPA entity
│   ├── ImportRecordPK.java        Composite PK
│   ├── EnrichedRecord.java        Enriched entity
│   └── *Repository.java           Spring Data repos
├── dto/
│   └── CsvLine.java               Read-side model
└── service/
    ├── FileHelperService.java     File I/O
    └── ErrorCode.java             Error enum
```

## How It Works

### Input Format

Each CSV file contains one value per line, terminated by `;`:

```
PC2126HAM;
PC21260000V;
```

Files are classified by prefix:
- `PC*.csv` → List Point Collecte (IAM)
- `PM*.csv` → List Point Mutualisation (IAM)

### Validation Rules

| Rule | Result |
|---|---|
| Line doesn't end with `;` | REJECTED |
| Multiple `;` in line | REJECTED |
| Empty value (just `;`) | REJECTED |
| Value > 100 characters | REJECTED |
| Empty file | REJECTED (file-level) |

### Output Files

For each input file, two output files are generated:

```
WORK/OUT/
├── PC001_RESULTAT_12072026_2036.csv    Successful inserts
├── PC001_REJ_12072026_2036.csv         Rejected lines
├── PM001_RESULTAT_12072026_2036.csv
├── PM001_REJ_12072026_2036.csv
└── RAPPORT_12072026_2036.txt           Summary report
```

**RESULTAT content:**
```
PC2126HAM;OK
PC21260000V;OK
```

**REJ content:**
```
PC212600000002;Format de ligne incorrect
```

## Getting Started

### Prerequisites

- Java 17+
- Maven 3.8+

### Run

```bash
mvn compile
mvn spring-boot:run
```

Or from IntelliJ: run `BatchApplication.main()`

### Add Test Data

Place CSV files in `WORK/in/`:

```bash
echo "PC001HAM;" > WORK/in/PC001.csv
echo "PM002ABCD;" > WORK/in/PM001.csv
```

### Check Output

Results appear in `WORK/OUT/`, input files are archived to `WORK/in/archive/`.

## Configuration

`batch.properties`:
```properties
ligne.separator=;
batch.local.import.folder=WORK/in/
batch.local.export.result.folder=WORK/OUT/
batch.local.archive.folder=WORK/in/archive/
```

`application.properties`:
```properties
spring.datasource.url=jdbc:h2:mem:batchdb;DB_CLOSE_DELAY=-1
spring.jpa.hibernate.ddl-auto=create-drop
```

## Key Concepts

| Concept | Where |
|---|---|
| Chunk-oriented processing | `importStep` |
| Tasklet pattern | `enrichStep`, `reportStep`, `cleanupStep` |
| Conditional flow | `.on("COMPLETED").to(nextStep)` |
| StepExecutionListener | `LoggingStepListener` |
| SkipListener | `BatchSkipListener` |
| ExecutionContext | Data passing between steps |
| Composite primary key | `ImportRecordPK` |
| Per-file output tracking | `ProcessingContext` |
