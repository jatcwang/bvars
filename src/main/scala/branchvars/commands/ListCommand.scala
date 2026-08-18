package branchvars.commands

import cats.syntax.all.*
import com.monovore.decline.Opts
import branchvars.utils.{fetchBranchVars, getTerminalWidth, resolveGitBranch}
import branchvars.CommandLineOptions.{allOpt, branchOpt}
import fansi.Bold

def listCommand: Opts[Unit] = Opts.subcommand("list", "List all branch variables"):
  (branchOpt, allOpt).tupled
    .validate("Cannot specify both --branch and --all"):
      case (Some(_), true) => false
      case _ => true
    .map: (maybeBranch, showAll) =>
      val allBranchVariables = fetchBranchVars()
      val branchVariables =
        if showAll then allBranchVariables
        else
          val targetBranch = maybeBranch.getOrElse(resolveGitBranch())
          allBranchVariables.filter((name, _) => name == targetBranch)
      val terminalWidth = getTerminalWidth()
      val output = formatBranchVariables(branchVariables, terminalWidth)
      println(output)

def formatBranchVariables(branchVars: Map[String, Map[String, String]], terminalWidth: Int): String =
  if branchVars.isEmpty then "No branch variables found"
  else
    val output = new StringBuilder()
    val keyColumnWidth = branchVars.values.flatMap(_.keys.map(_.length)).maxOption.getOrElse(10)
    val maxValueWidth = {
      val w = terminalWidth - keyColumnWidth - 3 // 3 for " │ "
      if w > 0 then w else 20
    }

    branchVars.toSeq.sortBy(_._1).foreach {
      case (branchName, variables) =>
        output.append(Bold.On(branchName) ++ ":")
        output.append("\n")

        if variables.isEmpty then output.append("  (no variables)\n")
        else
          variables.toSeq.sortBy(_._1).foreach {
            case (key, value) =>
              output.append(formatVariableRow(key, value, keyColumnWidth, maxValueWidth))
          }
        output.append("\n")
    }
    output.toString

private def formatVariableRow(key: String, value: String, keyWidth: Int, maxValueWidth: Int): String =
  val output = new StringBuilder()
  val lines = value.split(raw"\\n")
  val maxLinesToShow = 3
  val linesToDisplay = lines.take(maxLinesToShow)

  linesToDisplay.zipWithIndex.foreach {
    case (line, index) =>
      if index == 0 then
        val truncatedValue = truncateWithEllipsis(line, maxValueWidth)
        output.append(s"${key.padTo(keyWidth, ' ')} │ $truncatedValue\n")
      else
        val truncatedValue = truncateWithEllipsis(line, maxValueWidth)
        output.append(s"${"".padTo(keyWidth, ' ')} │ $truncatedValue\n")
  }

  if lines.length > maxLinesToShow then output.append(s"${"".padTo(keyWidth, ' ')} | ...\n")
  output.toString

private def truncateWithEllipsis(str: String, maxWidth: Int): String =
  if str.length <= maxWidth then str
  else str.take(maxWidth - 3) + "..."
