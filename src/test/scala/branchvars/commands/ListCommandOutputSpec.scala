package branchvars.commands

import fansi.Bold

class ListCommandOutputSpec extends munit.FunSuite:

  test("formatBranchVariables: Empty map returns 'No branch variables found'") {
    val result = formatBranchVariables(Map.empty, 40)
    assertEquals(result, "No branch variables found")
  }

  test("formatBranchVariables: Single branch with single variable") {
    val branchVars = Map(
      "main" -> Map("API_KEY" -> "secret123")
    )
    val result = formatBranchVariables(branchVars, 40)

    val expected = s"""|${Bold.On("main")}:
                       |API_KEY │ secret123
                       |
                       |""".stripMargin
    assertEquals(result, expected)
  }

  test("formatBranchVariables: Single branch with multiple variables") {
    val branchVars = Map(
      "develop" -> Map(
        "API_KEY" -> "key123",
        "DB_HOST" -> "localhost"
      )
    )
    val result = formatBranchVariables(branchVars, 40)

    val expected = s"""|${Bold.On("develop")}:
                       |API_KEY │ key123
                       |DB_HOST │ localhost
                       |
                       |""".stripMargin
    assertEquals(result, expected)
  }

  test("formatBranchVariables: Variables within branch sorted alphabetically") {
    val branchVars = Map(
      "main" -> Map(
        "ZEBRA_VAR" -> "z",
        "ALPHA_VAR" -> "a",
        "MIDDLE_VAR" -> "m"
      )
    )
    val result = formatBranchVariables(branchVars, 40)

    val expected = s"""|${Bold.On("main")}:
                       |ALPHA_VAR  │ a
                       |MIDDLE_VAR │ m
                       |ZEBRA_VAR  │ z
                       |
                       |""".stripMargin
    assertEquals(result, expected)
  }

  test("formatBranchVariables: Branch with no variables shows '(no variables)'") {
    val branchVars = Map(
      "empty-branch" -> Map.empty[String, String]
    )
    val result = formatBranchVariables(branchVars, 40)

    val expected = s"""|${Bold.On("empty-branch")}:
                       |  (no variables)
                       |
                       |""".stripMargin
    assertEquals(result, expected)
  }

  test("formatBranchVariables: Value truncated if longer than 40 characters") {
    val longValue = "a" * 50
    val branchVars = Map(
      "main" -> Map("LONG_VAR" -> longValue)
    )
    val result = formatBranchVariables(branchVars, 40)

    val expected = s"""|${Bold.On("main")}:
                       |LONG_VAR │ ${"a" * 26}...
                       |
                       |""".stripMargin
    assertEquals(result, expected)
  }

  test("formatBranchVariables: Multiline value shows first 3 lines") {
    val multilineValue = "line1\\nline2\\nline3\\nline4\\nline5"
    val branchVars = Map(
      "main" -> Map("MULTI" -> multilineValue)
    )
    val result = formatBranchVariables(branchVars, 40)

    val expected = s"""|${Bold.On("main")}:
                       |MULTI │ line1
                       |      │ line2
                       |      │ line3
                       |      | ...
                       |
                       |""".stripMargin
    assertEquals(result, expected)
  }

  test("formatBranchVariables: Multiline value truncated both vertically and horizontally") {
    val longLine = "b" * 50
    val multilineValue = s"${"a" * 50}\\n$longLine\\n${"c" * 50}\\n${"d" * 50}\\n${"e" * 50}"
    val branchVars = Map(
      "main" -> Map("LONG_MULTI" -> multilineValue)
    )
    val result = formatBranchVariables(branchVars, 40)

    val expected = s"""|${Bold.On("main")}:
                       |LONG_MULTI │ ${"a" * 24}...
                       |           │ ${"b" * 24}...
                       |           │ ${"c" * 24}...
                       |           | ...
                       |
                       |""".stripMargin
    assertEquals(result, expected)
  }

end ListCommandOutputSpec
