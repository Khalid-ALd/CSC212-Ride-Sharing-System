# CSC212 – Ride-Sharing System

A Java command-line application for managing riders, drivers, and private or shared rides. The two phases illustrate how different data structures support searches over the same ride-sharing records.

## Compare the implementations

| Phase | Data structures | Example |
| --- | --- | --- |
| [Phase One](src/csc212) | Custom generic linked lists | Search for rides by pickup location and list rides alphabetically. |
| [Phase Two](phase-2/src) | Custom binary search trees with secondary indexes | Look up a ride by ID or find rides grouped by pickup location or pickup time. |

Both phases load the same [sample CSV files](data) at startup. To compare the implementation of a search, open the ride-sharing system in [Phase One](src/csc212/RideSharingSystem.java) and [Phase Two](phase-2/src/RideSharingSystem.java).

## Run locally

Use JDK 21. Start each command block from the repository root.

### Phase One

```bash
mkdir -p out/phase-1
javac -d out/phase-1 src/csc212/*.java
java -cp out/phase-1 csc212.Main
```

### Phase Two

```bash
mkdir -p out/phase-2
javac -d out/phase-2 phase-2/src/*.java
(cd data && java -cp ../out/phase-2 Main)
```

Phase Two reads CSV files from its working directory, so the launch command runs inside `data/`. Choose `0` to exit either menu.
