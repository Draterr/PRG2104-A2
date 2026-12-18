# PRG2104 Assignment 2 — Group 39

- Dataset: Crop Production Statistics India, https://www.kaggle.com/datasets/nikhilmahajan29/crop-production-statistics-india
- data/dataset.csv is The first 20,000 records of the data sorted by state, therefore only holds 3 states (Andaman and Nicobar, Andhra Pradesh, Arunachal Pradesh)
- Roles: Architect Jordan Ooi ; Coder Poon Chun Lok ; Documenter Jordan Ooi & Poon Chun Lok
- Group Parameters: N = 7 , AGG = mean, P = 35%, Q4 twist = buckets
- Q4 interpretation (one sentence): Given a range of production values , find the min and the max and calculate the width which determines the range of each bucket, then calculate how many production value belong to each bucket, most rows end up in the first bucket.

# Design — A2 Crop Data Loader

## Packages
- `a2.analysis`: Objects: `Q1TopN`, `Q2Groupagg`, `Q3TwoCond`, `Q4Buckets`,
- `a2.io`: Objects: `CsvSplitter`, `CsvLoader`, and `DataQualityReportBuilder`
- `a2.model`: Case Classes: `CropRecord`, `LoadResult`, `DataQualityReport` and `ParseError`
- `a2 report`:

## Traits & Core Types

- `CropRecord`: Typed fields for `State`, `District`, `Crop`, `Area`, `Production`.
- `LoadResult`: `rows`, `errors`, `read`
- `DataQualityReport`: `read`, `accepted`, `wrongColumnCount`, `emptyColumn`, `badNumber`, `duplicateRecord`

## Error ADT (`ParseError`)
Contains all the potential errors that can be found in the dataset
- `WrongColumnCount(expected, actual)`
- `EmptyColumn(column)`
- `BadNumber(column, raw)`
- `DuplicateRecord(rawRecord)`

## Parsing & Quality Rules
- Header-driven column lookup (`positions`) with trimmed text and finite `Double` checks.
- Short-circuit validation via `Option` -> `Either[ParseError, CropRecord]`, then duplicate check on `Right` rows.

## Distinction Challenge
- Selected challenge: *(name/ID)* — brief note on the extension or metric it adds.

## How to run
sbt "run data/dataset.csv"

