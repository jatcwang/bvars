package branchvars
import branchvars.VariableProcessing.*
import VariableProcessingSpec.*

class VariableProcessingSpec extends munit.FunSuite:

  test("deleteBranchVarEntriesForMissingBranchOrTags: Keep entries that exist in local branch or remote branch/tag") {
    val orig = Map(
      "b1" -> Map("k" -> "v"),
      "b2" -> Map("k" -> "v"),
      "some/b3" -> Map("k" -> "v")
    )

    val gitRemoteBranchTagsOutput =
      """b15529230654878546c37cad7407bdd5a86c072e	refs/tags/b2
        |da3c7e96519d5431ba23b33e621350b126a61457	refs/heads/main""".stripMargin
    val gitLocalBranchOuput =
      """b1
        |b3""".stripMargin

    val result = deleteBranchVarEntriesForMissingBranchOrTags(
      branchVars = orig,
      gitRemoteBranchTagsOutput,
      gitLocalBranchOuput,
      protectedBranches = Set.empty
    )

    val expected = orig - "some/b3"
    assertEquals(result, expected)
  }

  test("deleteBranchVarEntriesForMissingBranchOrTags: Keep entries where branch is considered 'protected'") {
    val orig = Map(
      "protected_branch" -> Map("k" -> "v"),
      "main" -> Map("k" -> "v")
    )

    val gitRemoteBranchTagsOutput =
      """da3c7e96519d5431ba23b33e621350b126a61457	refs/heads/main""".stripMargin
    val gitLocalBranchOuput =
      """main""".stripMargin

    val result = deleteBranchVarEntriesForMissingBranchOrTags(
      branchVars = orig,
      gitRemoteBranchTagsOutput,
      gitLocalBranchOuput,
      protectedBranches = Set("protected_branch")
    )

    assertEquals(result, orig)
  }

  test("removeKeyValAtBranch: Remove specified key for the branch") {
    val result = deleteBranchKey(
      branchVars = exampleBranchVars,
      branch = "two_keyval",
      key = "k"
    )

    assertEquals(
      result,
      Map(
        "one_keyval" -> Map("k" -> "v"),
        "two_keyval" -> Map("k2" -> "v"),
      )
    )
  }

  test("removeKeyValAtBranch: Removing last key at branch will delete the whole branch entry") {
    val result = deleteBranchKey(
      branchVars = exampleBranchVars,
      branch = "one_keyval",
      key = "k"
    )

    assertEquals(
      result,
      Map(
        "two_keyval" -> Map("k" -> "v", "k2" -> "v"),
      )
    )
  }

object VariableProcessingSpec:
  val exampleBranchVars: Map[String, Map[String, String]] = Map(
    "one_keyval" -> Map("k" -> "v"),
    "two_keyval" -> Map("k" -> "v", "k2" -> "v"),
  )
