package mazesolver

import scala.annotation.nowarn

// ═══════════════════════════════════════════════════════════════════════════════
// Part 1 — State and procedural abstraction
// ═══════════════════════════════════════════════════════════════════════════════

@nowarn("id=E176") // ignore unused warnings in test code
class MazeSolverTest extends munit.FunSuite:

  // Small 5×5 maze used by most unit tests
  //
  //   #####
  //   #R.C#
  //   #.#.#
  //   #..E#
  //   #####
  //
  val smallLines: Array[String] = Array(
    "#####",
    "#R.C#",
    "#.#.#",
    "#..E#",
    "#####"
  )

  // ─── parseMaze / findChar ────────────────────────────────────────────────

  test("parseMaze produces correct dimensions"):
    val maze = parseMaze(smallLines)
    assertEquals(maze.length, 5)
    assertEquals(maze(0).length, 5)

  test("findChar locates the robot start"):
    val maze = parseMaze(smallLines)
    assertEquals(findChar(maze, 'R'), Some((1, 1)))

  test("findChar locates the exit"):
    val maze = parseMaze(smallLines)
    assertEquals(findChar(maze, 'E'), Some((3, 3)))

  test("findChar returns None for absent character"):
    val maze = parseMaze(smallLines)
    assertEquals(findChar(maze, 'Z'), None)

  // ─── initGame ────────────────────────────────────────────────────────────

  test("initGame clears the robot marker and sets position"):
    val (maze, robot, energy, cells) = initGame(smallLines, 10)
    assertEquals(maze(1)(1), '.', "Robot marker should be replaced with '.'")
    assertEquals(robot(0), 1)
    assertEquals(robot(1), 1)
    assertEquals(energy, 10)
    assertEquals(cells, 0)

  // ─── isWalkable ──────────────────────────────────────────────────────────

  test("isWalkable: floor cell is walkable".tag(ExpectedFail)):
    val maze = parseMaze(smallLines)
    assert(isWalkable(maze, 1, 2))

  test("isWalkable: wall cell is not walkable"):
    val maze = parseMaze(smallLines)
    assert(!isWalkable(maze, 0, 0))

  test("isWalkable: out of bounds is not walkable"):
    val maze = parseMaze(smallLines)
    assert(!isWalkable(maze, -1, 0))
    assert(!isWalkable(maze, 5, 0))
    assert(!isWalkable(maze, 0, -1))
    assert(!isWalkable(maze, 0, 5))

  test("isWalkable: energy cell is walkable".tag(ExpectedFail)):
    val maze = parseMaze(smallLines)
    assert(isWalkable(maze, 1, 3))

  test("isWalkable: exit is walkable".tag(ExpectedFail)):
    val maze = parseMaze(smallLines)
    assert(isWalkable(maze, 3, 3))

  // ─── directionDelta ──────────────────────────────────────────────────────

  test("directionDelta returns correct deltas".tag(ExpectedFail)):
    assertEquals(directionDelta('U'), Some((-1, 0)))
    assertEquals(directionDelta('D'), Some((1, 0)))
    assertEquals(directionDelta('L'), Some((0, -1)))
    assertEquals(directionDelta('R'), Some((0, 1)))

  test("directionDelta returns None for invalid direction"):
    assertEquals(directionDelta('X'), None)

  // ─── moveRobot ───────────────────────────────────────────────────────────

  test("moveRobot moves right on open floor".tag(ExpectedFail)):
    val (maze, robot, _, _) = initGame(smallLines)
    assert(moveRobot(maze, robot, 'R'))
    assertEquals(robot(0), 1)
    assertEquals(robot(1), 2)

  test("moveRobot blocked by wall returns false"):
    val (maze, robot, _, _) = initGame(smallLines)
    assert(!moveRobot(maze, robot, 'U'))
    // position unchanged
    assertEquals(robot(0), 1)
    assertEquals(robot(1), 1)

  test("moveRobot with invalid direction returns false"):
    val (maze, robot, _, _) = initGame(smallLines)
    assert(!moveRobot(maze, robot, 'Z'))

  test("moveRobot: sequence of moves updates position correctly".tag(ExpectedFail)):
    val (maze, robot, _, _) = initGame(smallLines)
    // R(1,1) → R → (1,2) → D → (2,2) blocked by #, stays (1,2)
    assert(moveRobot(maze, robot, 'R'))
    assertEquals(robot(0), 1)
    assertEquals(robot(1), 2)
    // (1,2) → D → (2,2) which is '#' in smallLines
    assert(!moveRobot(maze, robot, 'D'))
    assertEquals(robot(0), 1)
    assertEquals(robot(1), 2)

  // ─── collectCell ─────────────────────────────────────────────────────────

  test("collectCell picks up an energy cell".tag(ExpectedFail)):
    val (maze, robot, _, _) = initGame(smallLines)
    // move to (1,3) where 'C' lives: R R
    moveRobot(maze, robot, 'R')
    moveRobot(maze, robot, 'R')
    assertEquals(collectCell(maze, robot), 1)
    assertEquals(maze(1)(3), '.', "Cell should become floor after collection")

  test("collectCell on empty floor returns 0"):
    val (maze, robot, _, _) = initGame(smallLines)
    assertEquals(collectCell(maze, robot), 0)

  test("collectCell cannot collect same cell twice".tag(ExpectedFail)):
    val (maze, robot, _, _) = initGame(smallLines)
    moveRobot(maze, robot, 'R')
    moveRobot(maze, robot, 'R')
    assertEquals(collectCell(maze, robot), 1)
    assertEquals(collectCell(maze, robot), 0)

  // ─── isAtExit ────────────────────────────────────────────────────────────

  test("isAtExit is false when not at exit"):
    val (maze, robot, _, _) = initGame(smallLines)
    assert(!isAtExit(maze, robot))

  test("isAtExit is true when robot reaches E".tag(ExpectedFail)):
    val (maze, robot, _, _) = initGame(smallLines)
    // Navigate to (3,3): D D R R
    moveRobot(maze, robot, 'D')
    moveRobot(maze, robot, 'D')
    moveRobot(maze, robot, 'R')
    moveRobot(maze, robot, 'R')
    assert(isAtExit(maze, robot))

  // ─── render ──────────────────────────────────────────────────────────────

  test("render shows robot as '@' at current position".tag(ExpectedFail)):
    val (maze, robot, energy, cells) = initGame(smallLines, 10)
    val output = render(maze, robot, energy, cells)
    assert(output.contains("@"), "Render should show '@' for the robot")
    assert(output.contains("Energy: 10"), "Render should show energy")

  test("render does not mutate maze"):
    val (maze, robot, energy, cells) = initGame(smallLines, 10)
    render(maze, robot, energy, cells)
    assertEquals(maze(robot(0))(robot(1)), '.', "Render should not change maze cells")

  // ─── playGame (integration) ──────────────────────────────────────────────

  test("playGame: reach exit via D D R R".tag(ExpectedFail)):
    val (maze, robot, _, _) = initGame(smallLines, 10)
    val (energy, cells, escaped) = playGame(maze, robot, "DDRR", 10)
    assert(escaped)
    assertEquals(energy, 6, "4 moves cost 4 energy → 10 - 4 = 6")
    assertEquals(cells, 0)

  test("playGame: collect cell then exit via R R D D R".tag(ExpectedFail)):
    val (maze, robot, _, _) = initGame(smallLines, 10)
    // path: R(1,1)→(1,2)→(1,3)collect C→D blocked by #→ we need another path
    // R R picks up C at (1,3), then D blocked by wall at (2,3)='.'? Let's check
    // smallLines row 2 = "#.#.#" so (2,3)='.' — walkable
    // (1,3)→D→(2,3)→D→(3,3) exit
    val (energy, cells, escaped) = playGame(maze, robot, "RRDDE", 10)
    // 4 moves executed (R,R,D,D) before exit; exit detected after 4th move
    assert(escaped)
    assertEquals(cells, 1, "Should collect 1 energy cell")
    // 10 - 4 moves + 3 bonus = 9
    assertEquals(energy, 9)

  test("playGame: energy runs out".tag(ExpectedFail)):
    // Use a maze with no energy cells so the robot truly runs out
    val noCellLines = Array(
      "#####",
      "#...#",
      "#...#",
      "#..E#",
      "#####"
    )
    val maze = parseMaze(noCellLines)
    val robot = Array(1, 1)
    val (energy, _, escaped) = playGame(maze, robot, "RRRRRR", 2)
    assert(!escaped)
    assertEquals(energy, 0)

  test("playGame: blocked moves do not cost energy"):
    val (maze, robot, _, _) = initGame(smallLines, 10)
    // U is blocked (wall), robot stays put, no energy cost
    val (energy, _, _) = playGame(maze, robot, "U", 10)
    assertEquals(energy, 10)

  // ─── State-transition table for three moves (Part 4 requirement) ─────────

  test("state transitions: three-move trace R, D, D".tag(ExpectedFail)):
    val (maze, robot, _, _) = initGame(smallLines, 10)
    // Move 1: R → (1,1)→(1,2), energy 10→9
    assert(moveRobot(maze, robot, 'R'))
    assertEquals(robot.toSeq, Seq(1, 2))

    // Move 2: D → (1,2)→(2,2) which is '#' → blocked
    assert(!moveRobot(maze, robot, 'D'))
    assertEquals(robot.toSeq, Seq(1, 2))

    // Move 3: D again — still blocked
    assert(!moveRobot(maze, robot, 'D'))
    assertEquals(robot.toSeq, Seq(1, 2))

// ═══════════════════════════════════════════════════════════════════════════════
// Part 2 — Parameter passing and aliasing
// ═══════════════════════════════════════════════════════════════════════════════

class ParameterPassingTest extends munit.FunSuite:

  test("moveNorth mutates the shared array".tag(ExpectedFail)):
    val pos = Array(3, 4)
    moveNorth(pos)
    assertEquals(pos(0), 2, "Row should decrease by 1")
    assertEquals(pos(1), 4, "Column should be unchanged")

  test("localReset does NOT change caller's array"):
    val pos = Array(3, 4)
    localReset(pos)
    assertEquals(pos(0), 3, "Row should remain 3")
    assertEquals(pos(1), 4, "Column should remain 4")

  test("aliasing: two references to same array see mutations".tag(ExpectedFail)):
    val a = Array(5, 5)
    val b = a // alias — same underlying array
    moveNorth(a)
    assertEquals(b(0), 4, "b sees a's mutation because they alias the same array")

  test("Int parameter is copied — caller's value unchanged"):
    val energy = 10
    def consumeEnergy(e: Int): Int = e - 1
    val result = consumeEnergy(energy)
    assertEquals(energy, 10, "Original energy unchanged")
    assertEquals(result, 9)

  // ─── Call by name ────────────────────────────────────────────────────────

  test("repeatUntilStopped re-evaluates by-name argument".tag(ExpectedFail)):
    var counter = 5
    val attempts = repeatUntilStopped {
      counter -= 1
      counter > 0
    }
    // counter goes 4,3,2,1,0 — action returns true 4 times, then false
    assertEquals(attempts, 4)
    assertEquals(counter, 0)

  test("repeatUntilStopped with always-false returns 0"):
    val attempts = repeatUntilStopped(false)
    assertEquals(attempts, 0)

  test("repeatUntilStopped with energy-consuming action".tag(ExpectedFail)):
    var energy = 3
    val steps = repeatUntilStopped {
      energy -= 1
      energy > 0
    }
    assertEquals(steps, 2)
    assertEquals(energy, 0)

// ═══════════════════════════════════════════════════════════════════════════════
// Part 3 — Recursive flood-fill scanner
// ═══════════════════════════════════════════════════════════════════════════════

class FloodFillTest extends munit.FunSuite:

  // 4×4 maze for focused scanner tests
  //
  //   ####
  //   #..#
  //   #.##
  //   ####
  //
  val tinyLines: Array[String] = Array(
    "####",
    "#..#",
    "#.##",
    "####"
  )

  test("revealReachable counts all reachable floor cells".tag(ExpectedFail)):
    val maze = parseMaze(tinyLines)
    val revealed = makeRevealed(maze)
    val count = revealReachable(maze, revealed, 1, 1)
    assertEquals(count, 3, "3 floor cells: (1,1),(1,2),(2,1)")

  test("revealReachable marks cells as revealed".tag(ExpectedFail)):
    val maze = parseMaze(tinyLines)
    val revealed = makeRevealed(maze)
    revealReachable(maze, revealed, 1, 1): Unit
    assert(revealed(1)(1))
    assert(revealed(1)(2))
    assert(revealed(2)(1))
    assert(!revealed(0)(0), "Walls should not be revealed")
    assert(!revealed(2)(2), "Walls should not be revealed")

  test("revealReachable on wall returns 0"):
    val maze = parseMaze(tinyLines)
    val revealed = makeRevealed(maze)
    assertEquals(revealReachable(maze, revealed, 0, 0), 0)

  test("revealReachable out of bounds returns 0"):
    val maze = parseMaze(tinyLines)
    val revealed = makeRevealed(maze)
    assertEquals(revealReachable(maze, revealed, -1, 0), 0)
    assertEquals(revealReachable(maze, revealed, 0, -1), 0)

  test("revealReachable already-revealed cell returns 0"):
    val maze = parseMaze(tinyLines)
    val revealed = makeRevealed(maze)
    revealReachable(maze, revealed, 1, 1): Unit // first pass
    val secondPass = revealReachable(maze, revealed, 1, 1)
    assertEquals(secondPass, 0, "No new cells on second pass")

  test("revealReachable on default maze from robot start".tag(ExpectedFail)):
    val (maze, robot, _, _) = initGame()
    val revealed = makeRevealed(maze)
    val count = revealReachable(maze, revealed, robot(0), robot(1))
    // Count all non-wall cells in the default maze (connected region from R)
    // Row 1: R . . | . . . . E → 8 non-wall (but R replaced with .)
    // Row 2: . # . | . # # . . → 5 non-wall
    // Row 3: . # . . . C # . . → 6 non-wall
    // Row 4: . # # # # # . # . → 3 non-wall
    // Row 5: . . . C . . . # . → 6 non-wall
    // Total reachable from (1,1): all 28 non-wall cells are connected
    assert(count > 0)
    // Verify the exit is reachable
    assert(revealed(1)(9), "Exit at (1,9) should be reachable")

  // ─── Iterative flood fill (stretch goal) ─────────────────────────────────

  test("iterative flood fill matches recursive result"):
    val maze1 = parseMaze(tinyLines)
    val revealed1 = makeRevealed(maze1)
    val countRec = revealReachable(maze1, revealed1, 1, 1)

    val maze2 = parseMaze(tinyLines)
    val revealed2 = makeRevealed(maze2)
    val countIter = revealReachableIterative(maze2, revealed2, 1, 1)

    assertEquals(countIter, countRec, "Iterative and recursive should reveal same count")

    // Same cells should be revealed
    for
      r <- maze1.indices
      c <- maze1(r).indices
    do assertEquals(revealed2(r)(c), revealed1(r)(c), s"Mismatch at ($r,$c)")

  test("iterative flood fill on default maze".tag(ExpectedFail)):
    val (maze, robot, _, _) = initGame()
    val revealed = makeRevealed(maze)
    val count = revealReachableIterative(maze, revealed, robot(0), robot(1))
    assert(count > 0)
    assert(revealed(1)(9), "Exit should be reachable")

  // ─── Disconnected region ─────────────────────────────────────────────────

  test("revealReachable does not cross walls to disconnected region".tag(ExpectedFail)):
    // Two rooms separated by a wall column
    val lines = Array(
      "#####",
      "#.#.#",
      "#.#.#",
      "#####"
    )
    val maze = parseMaze(lines)
    val revealed = makeRevealed(maze)
    val count = revealReachable(maze, revealed, 1, 1)
    assertEquals(count, 2, "Only left room: (1,1) and (2,1)")
    assert(!revealed(1)(3), "Right room should not be revealed")
    assert(!revealed(2)(3), "Right room should not be revealed")

// ═══════════════════════════════════════════════════════════════════════════════
// Integration — full game scenario on default maze
// ═══════════════════════════════════════════════════════════════════════════════

class IntegrationTest extends munit.FunSuite:

  test("full game: solve default maze collecting one cell".tag(ExpectedFail)):
    val (maze, robot, _, _) = initGame()
    // Winning path on the default maze (robot starts at (1,1), exit at (1,9)):
    //
    //   ###########
    //   #@..#....E#    (1,1) → R → R → D → D → R → R → R(collect C at 3,6)
    //   #.#.#.##..#          → L → U → U → R → R → R → R(exit at 1,9)
    //   #.#...C#..#
    //   #.#####.#.#
    //   #...C...#.#
    //   ###########
    //
    // 14 moves total, 1 cell collected (+3 energy), energy = 12 - 14 + 3 = 1
    val winningPath = "RRDDRRRLUURRRR"

    val (energy, cells, escaped) = playGame(maze, robot, winningPath, 12)
    assert(escaped, "Robot should reach the exit")
    assertEquals(cells, 1, "Should collect 1 energy cell")
    assertEquals(energy, 1)

  test("render of initial default maze contains robot and exit".tag(ExpectedFail)):
    val (maze, robot, energy, cells) = initGame()
    val output = render(maze, robot, energy, cells)
    assert(output.contains("@"))
    assert(output.contains("E"))
    assert(output.contains("C"))
    assert(!output.contains("R"), "Robot marker should be replaced with '@'")

// ═══════════════════════════════════════════════════════════════════════════════
// External sample mazes verification
// ═══════════════════════════════════════════════════════════════════════════════

class SampleMazesTest extends munit.FunSuite:

  test("sampleMazeNames contains 6 mazes"):
    assertEquals(sampleMazeNames.length, 6)

  test("load default.txt resource (11x7)"):
    val lines = loadMazeFromResource("default.txt")
    assertEquals(lines.length, 7, "Height should be 7")
    assertEquals(lines(0).length, 11, "Width should be 11")

  test("load tiny.txt resource (7x5)"):
    val lines = loadMazeFromResource("tiny.txt")
    assertEquals(lines.length, 5, "Height should be 5")
    assertEquals(lines(0).length, 7, "Width should be 7")

  test("load corridor.txt resource (15x5 non-square)"):
    val lines = loadMazeFromResource("corridor.txt")
    assertEquals(lines.length, 5, "Height should be 5")
    assertEquals(lines(0).length, 15, "Width should be 15")

  test("load chambers.txt resource (13x7 non-square)"):
    val lines = loadMazeFromResource("chambers.txt")
    assertEquals(lines.length, 7, "Height should be 7")
    assertEquals(lines(0).length, 13, "Width should be 13")

  test("load arena.txt resource (16x5 non-square)"):
    val lines = loadMazeFromResource("arena.txt")
    assertEquals(lines.length, 5, "Height should be 5")
    assertEquals(lines(0).length, 16, "Width should be 16")

  test("load labyrinth.txt resource (17x8 non-square)"):
    val lines = loadMazeFromResource("labyrinth.txt")
    assertEquals(lines.length, 8, "Height should be 8")
    assertEquals(lines(0).length, 17, "Width should be 17")

  test("all sample mazes contain R and E markers"):
    for name <- sampleMazeNames do
      val lines = loadMazeFromResource(name)
      val maze = parseMaze(lines)
      assert(findChar(maze, 'R').isDefined, s"$name missing 'R'")
      assert(findChar(maze, 'E').isDefined, s"$name missing 'E'")

  test("all sample mazes can be initialized and scanned".tag(ExpectedFail)):
    for name <- sampleMazeNames do
      val lines = loadMazeFromResource(name)
      val (maze, robot, _, _) = initGame(lines)
      val revealed = makeRevealed(maze)
      val count = revealReachable(maze, revealed, robot(0), robot(1))
      assert(count > 0, s"$name scanner revealed 0 cells")

  test("playMoves executes sequence and returns remaining energy"):
    val lines = loadMazeFromResource("tiny.txt")
    val (maze, robot, _, _) = initGame(lines, 10)
    val remaining = playMoves(maze, robot, "DDRR", 10)
    assert(remaining >= 0)

  test("loadMazeFromFile reads lines from local file"):
    val tempFile = java.io.File.createTempFile("test_maze", ".txt")
    tempFile.deleteOnExit()
    val writer = java.io.PrintWriter(tempFile)
    writer.println("#####")
    writer.println("#R.E#")
    writer.println("#####")
    writer.close()
    val lines = loadMazeFromFile(tempFile.getAbsolutePath.nn)
    assertEquals(lines.length, 3)
    assertEquals(lines(0).length, 5)

  test("helpMessage contains descriptions of all commands including H"):
    val help = helpMessage()
    assert(help.contains("H (help)"))
    assert(help.contains("U (up)"))
    assert(help.contains("D (down)"))
    assert(help.contains("L (left)"))
    assert(help.contains("R (right)"))
    assert(help.contains("S (scan)"))
    assert(help.contains("Q (quit)"))
    // verify printHelp executes without error
    printHelp()

// ═══════════════════════════════════════════════════════════════════════════════
// Student Tests — Test-Driven Development & Edge Cases
// ═══════════════════════════════════════════════════════════════════════════════

class StudentMazeSolverTest extends munit.FunSuite:

  // TODO: Add your own unit tests here to thoroughly test edge cases:
  // - Boundary conditions (robot trapped by walls on all 4 sides)
  // - Energy exhaustion before reaching the exit
  // - Mazes with multiple energy cells or alternate branches
  // - Emergency scanner on mazes with cyclic / loop-containing corridors

  test("TODO: student test for completely trapped robot"):
    // TODO: Construct a maze where the robot is enclosed by walls '#', attempt moves in all 4 directions,
    // and verify the robot cannot move and energy is preserved.
    assert(true)

  test("TODO: student test for energy exhaustion mid-journey"):
    // TODO: Verify that a robot running out of energy becomes stranded and returns (0, cells, false).
    assert(true)

  test("TODO: student test for scanner on cyclic corridors"):
    // TODO: Verify that recursive flood fill terminates correctly without infinite recursion
    // when corridors form loops.
    assert(true)
