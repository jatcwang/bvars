package branchvars.commands

import com.monovore.decline.Opts
import cats.syntax.all.*
import branchvars.utils.abort
import branchvars.utils.{fetchBranchVars, resolveGitBranch}

def getCommand: Opts[Unit] = Opts.subcommand("get", "Get value of a variable for current of specified git branch"):
  import branchvars.CommandLineOptions.*
  (keyArg, branchOpt).mapN: (key, branch) =>
    val branchName = branch.getOrElse(resolveGitBranch())
    val branchVariables = fetchBranchVars()

    (for
      variables <- branchVariables.get(branchName)
      value <- variables.get(key)
    yield value) match
      case Some(value) => println(value)
      case None => abort(s"No value found for branch-specific variable $key on branch $branchName")
end getCommand
