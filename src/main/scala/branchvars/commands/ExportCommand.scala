package branchvars.commands

import com.monovore.decline.Opts
import scala.util.Random
import branchvars.utils.{abort, decodeToBranchVarsMapOrFail, resolveGitBranch}
import branchvars.Constants

def exportCommand: Opts[Unit] = Opts.subcommand(
  "gha-export",
  "Export branch-specific variables to environment variables by appending to $GITHUB_ENV file"
):
  import branchvars.CommandLineOptions.*
  branchOpt.map: branch =>
    val branchName = branch.getOrElse(resolveGitBranch())
    val branchVariables =
      decodeToBranchVarsMapOrFail(sys.env.getOrElse(Constants.BRANCH_VARS, abort("BRANCH_VARS env var not found")))

    val githubEnvFile = sys.env
      .getOrElse("GITHUB_ENV", abort("GITHUB_ENV env var is required. (It is the file path to write new env var)"))

    var randStr = Random.alphanumeric.take(5).mkString("")

    val sb = new StringBuilder()

    branchVariables
      .getOrElse(branchName, Map.empty)
      .foreach: (key, value) =>
        if value.contains("\n") then
          // https://docs.github.com/en/actions/writing-workflows/choosing-what-your-workflow-does/workflow-commands-for-github-actions#example-of-a-multiline-string
          while value.contains(randStr) do // Ensure our "end" marker string doesn't accidentally occur in the value
            randStr = Random.alphanumeric.take(5).mkString("")
          sb.append(s"""$key<<$randStr
                       |$value
                       |$randStr\n""".stripMargin)
        else sb.append(s"$key=$value\n")
    val toWrite = sb.mkString
    println("Writing:")
    println(toWrite)
    os.write.append(os.Path(githubEnvFile), toWrite)
    println("Finished appending env vars to GITHUB_ENV file")
end exportCommand
