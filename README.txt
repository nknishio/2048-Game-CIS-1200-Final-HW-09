=:=:=:=:=:=:=:=:=:=:=:=:=:=:=:=:=:=:=
CIS 1200 Game Project README
PennKey: nkn
=:=:=:=:=:=:=:=:=:=:=:=:=:=:=:=:=:=:=

===================
=: Core Concepts :=
===================

- List the four core concepts, the features they implement, and why each feature
  is an appropriate use of the concept. Incorporate the feedback you got after
  submitting your proposal.

  1.2D Arrays
     The current board is a 4x4 array, which in the game is used to read cells
     by row and column and look at neighbours (the cell next to it in the
     direction of the move), so a 2D array matches the shape of the game
     and gives constant-time access to any cell.

  2. Collections (undo)
     Every successful move pushes a snapshot of the board and score
     (GameState) onto history, a private Deque<GameState>.
     Undo pops the most recent snapshot and restores it.
     Why a Collection: the number of moves in a game is
     not known in advance, so the history has to grow on every move and
     shrink on every undo.

  3. File I/O (save / load)
     Save writes the game to files/save.txt in a plain text format:
     the score on the first line, then 4 lines of 4 space-separated tile
     values. Load reads it back and loads it as current state. FileIO lets a player
     quit a game and reload where they left off, which is something
     that'd require the state to be stored when the program is off.

  4. JUnit Testable Component
     All the game rules are in TwentyFourtyEight, which has no Swing code
     so the tests can play the game without opening a window. This lets us
     test more complicated rules like merge more easily. TwentyFourtyEightTest
     has 14 tests including edge cases (invalid moves, full boards, undo with
     no history, broken save files).

===============================
=: File Structure Screenshot :=
===============================
- Include a screenshot of your project's file structure. This should include
  all of the files in your project, and the folders they are in. You can
  upload this screenshot in your homework submission to gradescope, named 
  "file_structure.png".
=========================
=: Your Implementation :=
=========================

- Provide an overview of each of the classes in your code, and what their
  function is in the overall game.

  Direction - the four move directions (LEFT, RIGHT, UP, DOWN).
  TwentyFourtyEight - the model: board, score, undo stack, moves, game
  over, save/load. Each move reads every row or column as a line,
  slides it (compress, merge, compress), and writes it back.
  GameBoard - view and controller: arrow keys, drawing, status line, and
  the Reset/Undo/Save/Load actions.
  Run2048 - builds the window, buttons and instructions.

- Were there any significant stumbling blocks while you were implementing your
  game (related to your design, or otherwise)?

  My first version had separate merge code for each direction, and the
  copies had some bugs (merging from the wrong end, deleting a tile
  instead of merging it). I replaced them with one slideLine method that
  every direction uses.

- Evaluate your design. Is there a good separation of functionality? How well is
  private state encapsulated? What would you refactor, if given the chance?

  The model knows nothing about the GUI, and the GUI only changes the game
  through the model's public methods. All fields are private; getBoard()
  and the undo snapshots use deep copies, so no outside code shares the
  board's arrays. If I had more time I would animate tiles sliding.

========================
=: External Resources :=
========================

- Cite any external resources (images, tutorials, etc.) that you may have used
  while implementing your game.
