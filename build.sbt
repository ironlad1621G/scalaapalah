ThisBuild / scalaVersion := "3.3.7"

lazy val root = project
  .in(file("."))
  .enablePlugins(ScalaJSPlugin)
  .settings(
    name := "harvestflow",
    // Menjalankan harvestflow.Main saat main.js dimuat di browser
    scalaJSUseMainModuleInitializer := true,
    // Dikunci supaya file lain yang punya main/@main tidak membuat error "Multiple main classes"
    Compile / mainClass := Some("harvestflow.Main"),
    libraryDependencies ++= Seq(
      "org.scala-js"  %%% "scalajs-dom" % "2.8.1",
      "org.scalameta" %%% "munit"       % "1.3.6" % Test
    )
  )
