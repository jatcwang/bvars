package branchvars.commands

import branchvars.Constants
import branchvars.utils.{fetchBranchVars, resolveGitBranch, validateVariableName}
import com.monovore.decline.Opts
import cats.syntax.all.*
import io.circe.syntax.*

enum ValueInputType:
  case UseStdIn
  case Str(str: String)

def setCommand: Opts[Unit] = Opts.subcommand("set", "Set a branch variable"):
  import branchvars.CommandLineOptions.*
  (keyArg, inputComb, branchOpt).mapN: (key, input, branch) =>
    validateVariableName(key)
    val branchName = branch.getOrElse(resolveGitBranch())
    val branchVariables = fetchBranchVars()

    val vars = branchVariables.getOrElse(branchName, Map.empty)

    val value: String = input match
      case ValueInputType.Str(str) => str
      case ValueInputType.UseStdIn =>
        // System.console().isTerminal is only available in Java 22 which is too new
        // And currently we aren't able to build a graalvm native image so we disable the message
        //        if System.console().isTerminal then
        //          System.err.println("Enter the value and press Ctrl-D (EOF). (You may have to press Ctrl-D twice)")
        System.err.println("Reading value from stdin...")
        scala.io.Source.fromInputStream(System.in).mkString("")

    val updatedBranchVars = branchVariables +
      (branchName -> (vars + (key -> value)))

    os.call(cmd = ("gh", "variable", "set", Constants.BRANCH_VARS), stdin = updatedBranchVars.asJson.spaces2)
    println()
    println(s"""Branch-specific variable set successfully!
               |Variable name: $key
               |Branch: $branchName""".stripMargin)
end setCommand
