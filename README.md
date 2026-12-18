# PRG2104 Assignment 2 — Group 39

- Dataset: # — Crop Production Statistics India,  https://www.kaggle.com/datasets/nikhilmahajan29/crop-production-statistics-india 
- data/dataset.csv is:  a random sample of 20,000 records 
- Roles: Architect — ; Coder — ; Documenter —
- Group Parameters: N = 7 , AGG = mean, P = 35%, Q4 twist = buckets
- Q4 interpretation (one sentence): Given a range of production values , find the min and the max and calculate the width which determines the range of each bucket, then calculate how many production value belong to each bucket, most rows end up in the first bucket.

## How to run
sbt "run data/dataset.csv"
