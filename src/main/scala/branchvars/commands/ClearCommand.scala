package branchvars.commands

import com.monovore.decline.Opts
import cats.syntax.all.*
import branchvars.utils.{abort, fetchBranchVars, resolveGitBranch}
import branchvars.Constants
import branchvars.VariableProcessing.deleteBranchVarEntriesForMissingBranchOrTags
import io.circe.syntax.*

def clearCommand: Opts[Unit] =
  import branchvars.CommandLineOptions.*
  Opts.subcommand("clear", "Clear all variables for a branch (or all missing branches)"):
    (branchOpt, missingBranchesOpt, dryRunOpt).tupled
      .map:
        case (Some(_), true, _) =>
          abort("Cannot specify both --branch and --missing-branches; please choose exactly one.")

        case (specifiedBranch, clearMissingBranches, dryRun) =>
          val branchVars = fetchBranchVars()

          val branchToClear =
            if clearMissingBranches then None
            else Some(specifiedBranch.getOrElse(resolveGitBranch()))

          val updatedBranchVars = branchToClear match
            case None =>
              deleteBranchVarEntriesForMissingBranchOrTags(
                branchVars,
                os.call(cmd = ("git", "ls-remote", "--heads", "--tags", "origin")).out.text(),
                os.call(cmd = ("git", "branch", "--format", "%(refname:short)")).out.text(),
                protectedBranches = Set("_default_")
              )
            case Some(branchName) => branchVars - branchName

          val removedBranchTagNames = branchVars.keySet -- updatedBranchVars.keySet

          if removedBranchTagNames.isEmpty then
            val prefix = if dryRun then "[Dry run] " else ""
            val reason = branchToClear match
              case Some(branchName) => s"No branch variable entry exists for ${branchName}"
              case None =>
                "No branch variable entries correspond to missing branches/tags (or there are no missing branches)"

            println(s"${prefix}Branch vars not updated: $reason")
          else
            val action = if dryRun then "[Dry run] Would remove" else "Removed"
            if !dryRun then
              os.call(cmd = ("gh", "variable", "set", Constants.BRANCH_VARS), stdin = updatedBranchVars.asJson.spaces2)

            println(s"$action entries for the following branch/tags:")
            removedBranchTagNames.toSeq.sorted.foreach(name => println(s"  $name"))

end clearCommand
