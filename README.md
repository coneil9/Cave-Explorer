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
