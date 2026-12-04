// Aspen is not published to a public repository yet: run "sbt publishLocal" in a checkout of it, and again after every
// change to it that should be seen here
val aspenVersion = "0.1-SNAPSHOT"

lazy val root = (project in file(".")).
  settings(

    name         := "amoeba-disk",
    version      := "0.1-SNAPSHOT",
    scalaVersion := "3.7.3",
    organization := "io.github.aspen-ddp",
    homepage     := Some(url("https://github.com/aspen-ddp/amoeba-disk")),

    scalacOptions ++= Seq("-feature", "-deprecation"),

    // scaffeine, scribe, scopt, os-lib and the like come with Aspen, in the versions it uses
    libraryDependencies ++= Seq(
      // The test part has the fixtures that run a whole Aspen system in memory (IntegrationTestSuite, TestNetwork)
      "io.github.aspen-ddp"  %% "aspen"          % aspenVersion % "compile->compile;test->test",
      // serve's org.kernel.TCMUService1 D-Bus service (targetcli)
      "com.github.hypfvieh"  %  "dbus-java-core" % "5.2.2",
      "com.github.hypfvieh"  %  "dbus-java-transport-native-unixsocket" % "5.2.2",
      "org.scalatest"        %% "scalatest"      % "3.2.18" % "test",
    ),

    // Keep Markdown (CLAUDE.md, DESIGN.md) out of the jar. sbt never copies it, but IDE builds that share the classes
    // directory copy non-source files from source roots, and packageBin ships whatever is there
    Compile / packageBin / mappings ~= (_.filterNot { case (_, path) => path.endsWith(".md") }),

    Test / testOptions += Tests.Argument(TestFrameworks.ScalaTest, "-W", "10", "5"),
    // Aspen's test fixtures: silences logging
    Test / testOptions += Tests.Setup(cl => cl.loadClass("io.github.aspen_ddp.aspen.TestLoggingConfig$").getField("MODULE$").get(null)),
  )
