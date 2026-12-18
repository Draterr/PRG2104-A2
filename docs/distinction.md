# PRG2104 Assignment 2 — Group 39
# Distinction 3 - Design

## Comparison
The normal benchmark shows the version that runs a list version, runs faster
compared to the Iteration. However, it takes up more memory space!
The Stream Version is slower but takes less memory and doesn't crash when
the memory is limited.

Depending on the needs of your program, using the List method ensures faster
execution at the expense of your memory while the Stream method is slower but
runs under limited memory space

## Limitation of Stream
`getLines()` splits on LineBreak (`\n`) but some of the district breaks have lines in them,
hence why some of the rows are marked as invalid because `getLines()` would mark those
rows as invalid incorrectly

## How to run the runner

Normal Benchmarking

In sbt shell run 

`runMain a2.stream.Runner data/APY.csv`

To trigger heap error, run :

In sbt shell run

`set run / javaOptions += "-Xmx64m"`

`"runMain a2.stream.Runner data/APY.csv"`


