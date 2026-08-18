package branchvars

import branchvars.commands.ValueInputType
import com.monovore.decline.Opts
import cats.syntax.all.*

object CommandLineOptions:
  val branchOpt: Opts[Option[String]] =
    Opts
      .option[String](
        "branch",
        short = "b",
        metavar = "branch",
        help = "Branch name override (Defaults to current git branch if not provided)"
      )
      .orNone

  val allOpt: Opts[Boolean] =
    Opts
      .flag(
        "all",
        short = "a",
        help = "List branch variables for all branches"
      )
      .orFalse

  val missingBranchesOpt: Opts[Boolean] =
    Opts
      .flag(
        "missing-branches",
        short = "m",
        help = "Automatically remove their branch vars where the branches/tags don't exist anymore (locally nor remote)"
      )
      .orFalse

  val dryRunOpt: Opts[Boolean] =
    Opts
      .flag(
        "dry-run",
        short = "n",
        help = "Perform a trial run with no changes made"
      )
      .orFalse

  val keyArg: Opts[String] =
    Opts.argument[String](metavar = "key")

  val valueArg: Opts[Option[String]] =
    Opts.argument[String](metavar = "value").orNone

  val stdInOpt: Opts[Boolean] =
    Opts.flag("in", help = "Use stdin").orFalse

  val inputComb: Opts[ValueInputType] =
    (valueArg, stdInOpt).mapN:
      case (None, true) => ValueInputType.UseStdIn
      case (Some(value), false) => ValueInputType.Str(value)
      case _ =>
        sys.error("You must provide one of <value> path argument or specify --in option to read value from stdin")
