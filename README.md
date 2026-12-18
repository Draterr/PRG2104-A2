# PRG2104 Assignment 2 — Group 39

## License
CC0: Public Domain

- Dataset: # — Crop Production Statistics India,  https://www.kaggle.com/datasets/nikhilmahajan29/crop-production-statistics-india 
- data/dataset.csv is:  The first 20,000 records of the data sorted by state, therefore only holds 3 states (Andaman and Nicobar, Andhra Pradesh, Arunachal Pradesh)
- Roles: Architect Jordan Ooi ZiXian (23103732); Coder Poon Chun Lok (24134157); Documenter Jordan Ooi ZiXian(23103732) & Poon Chun Lok(24134157)
- Group Parameters: N = 7 , AGG = mean, P = 35%, Q4 twist = buckets
- Q4 interpretation (one sentence): Out of all the row, the min is 0 and max is 898057000.00, each bucket width is 179611400.00 wide, the first bucket has the majority with 19755 followed by 18,6,10,7 subsequently, this shows that the production is extremely skewed.
- csv header name (district and area) extra space was trimmed towards the end

## How to run
sbt "run data/dataset.csv"
