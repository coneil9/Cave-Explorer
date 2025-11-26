# My Personal Project

# Cave Explorer

### A Java desktop console game about light, exploration, and checkpoints

**What will the application do?**  
This console-based Java app lets a player explore a small cave grid. The player’s lantern and placed torches illuminate nearby tiles using a simple radius rule. The player can move, place torches, refuel the lantern, advance time (lights decay each tick), and create named checkpoints at visited tiles, then list those checkpoints.

**Who will use it?**  
Players who want a minimalist, offline, text-based exploration experience and students who prefer a clean, testable Java model with a simple UI.

**Why is this interesting to me?**  
Because I have always wanted to build a game that’s feasible for a beginner but still demonstrates strong software construction

## User Stories
- As a user, I want to add checkpoints, with a given name at the player location. (Add X to Y)
- As a user, I want to view a list of my checkpoints (name + coordinates) so remember my destinations. (List of X's in my Y)
- As a user, I want to place a torch so I can create a safe lit area. 
- As a user, I want to refuel my lantern so I can keep exploring deeper.  
- As a user, I want to advance time by one tick to see lights decay.
- As a user, I want to be able to save the entire cave state (map, player, lantern, inventory, visible tiles, checkpoints) to a JSON File when I choose to so I dont lose progress.
- As a user, I want to be able to load a saved state from a JSON File and resume exactly where I left off. 


## Phase 4: Task 2

Sample Event Log:

Wed Nov 26 14:03:21 PST 2025
    Player moved EAST to (3,2)
Wed Nov 26 14:03:21 PST 2025
    World tick: time=1
Wed Nov 26 14:03:25 PST 2025
    Torch placed at (4,2)
Wed Nov 26 14:03:26 PST 2025
    Player moved EAST to (4,2)
Wed Nov 26 14:03:26 PST 2025
    World tick: time=2
Wed Nov 26 14:03:27 PST 2025
    Player moved EAST to (5,2)
Wed Nov 26 14:03:27 PST 2025
    World tick: time=3
Wed Nov 26 14:03:30 PST 2025
    Checkpoint added: "Alpha" at (5,2) @t=3
Wed Nov 26 14:03:35 PST 2025
    Lantern refueled by 10 (intensity=50)
Wed Nov 26 14:03:40 PST 2025
    Player moved South to (5,3)
Wed Nov 26 14:03:41 PST 2025
    World tick: time=4


## Phase 4: Task 3

See UML_Design_Diagram.pdf at the project root.

**Reflection / Possible Refactoring:**
- I would extract a small interface, something around the lines of `ICaveView` (getWidth, getHeight, tileAt, visibleNow, getTorches, listCheckpoints), and make `MapPanel` depend on that interface rather than the concrete `Cave`. This reduces coupling between UI and model, and would make testing of UI logic easier.
- I would move JSON encoding out of model classes into small, dedicated “adapter” classes in persistence (e.x: `CaveJsonAdapter`). This improves single-responsibility (model knows behavior; persistence knows representation). It slightly increases the overall amount of code but allows me to have clearer separation and easier format changes.
- I would encapsulate discovered tiles and visibility calculation into a `Visibility` helper to simplify `Cave` and keep methods shorter as features grow.
