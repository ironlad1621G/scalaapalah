ThisBuild / scalaVersion := "3.3.7"

lazy val root = project
  .in(file("."))
  .enablePlugins(ScalaJSPlugin)
  .settings(
    name := "harvestflow",
    // Menjalankan Main.main saat main.js dimuat di browser
    scalaJSUseMainModuleInitializer := true,
    libraryDependencies ++= Seq(
      "org.scala-js"  %%% "scalajs-dom" % "2.8.1",
      "org.scalameta" %%% "munit"       % "1.3.6" % Test
    )
  )
