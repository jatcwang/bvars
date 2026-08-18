package branchvars

import io.circe.parser.*
import scala.sys.process.*
import scala.util.Try

object Constants:
  val BRANCH_VARS = "BRANCH_VARS"

object utils:
  def fetchBranchVars(): Map[String, Map[String, String]] =
    val cmdResult = os.call(cmd = ("gh", "variable", "get", Constants.BRANCH_VARS), check = false, stderr = os.Pipe)
    if cmdResult.exitCode != 0 then
      val errMsg = cmdResult.err.text()
      if errMsg.contains("variable BRANCH_VARS was not found") then Map.empty
      else abort(errMsg)
    else decodeToBranchVarsMapOrFail(cmdResult.out.text())

  def decodeToBranchVarsMapOrFail(str: String): Map[String, Map[String, String]] =
    decode[Map[String, Map[String, String]]](str) match
      case Left(e) => sys.error(s"Failed to parse BRANCH_VARS value: $e")
      case Right(value) => value

  def validateVariableName(str: String): Unit =
    if !"^[a-zA-Z0-9_]+$".r.matches(str) then
      abort("Variable name can only contain alphanumeric or underscore character")

  def abort(msg: String): Nothing =
    System.err.println(s"Error: $msg")
    sys.exit(1)

  def resolveGitBranch(): String =
    val n = os.call(cmd = ("git", "branch", "--show-current")).out.text().trim()
    if n.isEmpty then sys.error("No branch name detected on git HEAD. Are you on a branch?")
    else n

  def getTerminalWidth(): Int =
    Try("tput cols".!!.trim.toInt).getOrElse(40)
