package branchvars

import cats.implicits.*
import com.monovore.decline.*
import io.circe.*
import io.circe.syntax.*
import branchvars.commands.*

import scala.collection.mutable
import scala.util.Random

object BranchVars
    extends CommandApp(
      name = "bvars",
      header = "Utility to help manage branch-specific variables for Github Actions",
      main = setCommand
        .orElse(getCommand)
        .orElse(exportCommand)
        .orElse(deleteCommand)
        .orElse(clearCommand)
        .orElse(listCommand)
    )
