package branchvars

import scala.collection.mutable

/**
 * Functions that handle branch variable modification (setting, deleting, etc)
 */
object VariableProcessing:

  def deleteBranchVarEntriesForMissingBranchOrTags(
    branchVars: Map[String, Map[String, String]],
    gitRemoteBranchTagsOutput: String,
    gitLocalBranchOuput: String,
    protectedBranches: Set[String]
  ): Map[String, Map[String, String]] = {
    val remoteBranchAndTags = gitRemoteBranchTagsOutput.replaceAll(".*?refs/(heads|tags)/", "").split("\n").toList
    val localBranches = gitLocalBranchOuput.split("\n").toList

    val allTagAndBranches = (remoteBranchAndTags ++ localBranches)
      .map(_.trim)
      .filter(_.nonEmpty)
      .toSet
      .++(protectedBranches)

    val toKeep = mutable.ArrayBuffer.empty[(String, Map[String, String])]
    for ((b, keyVals) <- branchVars)
      if allTagAndBranches.contains(b) then toKeep += (b -> keyVals)
    toKeep.toMap
  }

  def deleteBranchKey(
    branchVars: Map[String, Map[String, String]],
    branch: String,
    key: String
  ): Map[String, Map[String, String]] =
    if branchVars.get(branch).flatMap(_.get(key)).nonEmpty then
      branchVars.updatedWith(branch)((keyValsOpt: Option[Map[String, String]]) =>
        keyValsOpt.flatMap: keyVals =>
          val res = keyVals - key
          // If we deleted the last key for this branch, then entry for this whole branch
          if res.isEmpty then None else Some(res)
      )
    else sys.error(s"Key $key not found for branch $branch")
