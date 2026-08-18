import java.nio.charset.StandardCharsets
import java.nio.file.{Files, Paths}

import sbt._

val scala3Version = "3.7.3"

lazy val `bvars` = project
  .in(file("."))
  .enablePlugins(GraalVMNativeImagePlugin)
  .settings(commonSettings)
  .settings(
    organization := "com.mdsol",
    moduleName := "bvars",
    libraryDependencies ++= Seq(
      "com.monovore"  %% "decline"      % "2.4.1",
      "io.circe"      %% "circe-parser" % "0.14.9",
      "com.lihaoyi"   %% "os-lib"       % "0.10.4",
      "com.lihaoyi"   %% "fansi"        % "0.5.0",
      "org.scalameta" %% "munit"        % "1.0.1" % Test
    ),
    graalVMNativeImageOptions ++= Seq("--no-fallback")
  )

lazy val commonSettings: Seq[Def.Setting[_]] = Seq(
  scalaVersion := scala3Version,
  crossScalaVersions := Seq(scala3Version),
  Compile / packageDoc / publishArtifact := false,
)
