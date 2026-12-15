// ai-assisted: #N (B)  <- replace N with your Template 2 entry number

ThisBuild / scalaVersion := "3.3.9"

lazy val root = (project in file("."))
  .settings(
    name := "prg2104-a2",
    scalacOptions ++= Seq("-Wunused:all", "-deprecation", "-feature"),
    libraryDependencies += "org.scalameta" %% "munit" % "1.3.6" % Test,
    // sbt "run file.csv" resolves relative paths from the project folder
    run / fork := true,
    run / baseDirectory := (ThisBuild / baseDirectory).value,
    run / connectInput := true
  )
