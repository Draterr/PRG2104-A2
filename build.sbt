// ai-assisted: #1 (B)

ThisBuild / scalaVersion := "3.3.9"

lazy val root = (project in file("."))
  .settings(
    name := "prg2104-a2",
    scalacOptions ++= Seq("-Wunused:all", "-deprecation", "-feature"),
    libraryDependencies += "org.scalameta" %% "munit" % "1.3.6" % Test,
    // sbt "run file.csv" resolves relative paths from the project folder
    run / fork := true,
    run / baseDirectory := (ThisBuild / baseDirectory).value,
    run / connectInput := true,
    Compile / mainClass := Some("a2.Main")
  )
