package branchvars.commands
import branchvars.Constants
import branchvars.utils.{fetchBranchVars, resolveGitBranch}
import com.monovore.decline.Opts
import cats.syntax.all.*
import branchvars.VariableProcessing.deleteBranchKey
import io.circe.syntax.*

def deleteCommand: Opts[Unit] =
  import branchvars.CommandLineOptions.*
  Opts.subcommand("delete", "Clean up variables for branches/tags that no longer exist"):
    (branchOpt, keyArg).tupled
      .map:
        case (maybeBranch, key) =>
          val branchName = maybeBranch.getOrElse(resolveGitBranch())
          val branchVars = fetchBranchVars()

          println(s"Deleting branch var branch=$branchName key=$key")
          val updatedBranchVars = deleteBranchKey(branchVars, branchName, key)

          os.call(cmd = ("gh", "variable", "set", Constants.BRANCH_VARS), stdin = updatedBranchVars.asJson.spaces2)
          println("Deletion completed")

end deleteCommand
