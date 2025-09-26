# My Personal Project

# Cave Lantern

### A tiny 2D, 8-bit-style cave exploration game about light, risk, and navigation

**What will the application do?**  
*Cave Lantern* is a Java desktop game where you explore a dark cave using a lantern and placeable torches. Light reveals terrain, hazards, and resources; darkness is dangerous. You manage fuel, create safe “light pockets,” and explore deeper by staging torch relays, marking paths, and solving simple light-gated puzzles (later phases).

**Who will use it?**  
Players who enjoy minimalist resource-management and exploration games, and students who want an offline, lightweight desktop experience.

**Why is this project interesting to me?**  
I have always wanted to build a playable game. I want to build a fun to play 8-bit game, then layer on persistence (save/load) and a GUI. Light simulation and “tick-based” where the game updates each tick instead of continuesly, are a great fit for phased construction.

**Core experiences (initial scope)**
- *Explore* a grid cave with parts of the map you haven't seen yet; visible tiles depend on your light sources
- *Place torches* to extend visibility and create checkpoints
- *Manage fuel* to keep your lantern alive; decide when to advance or retreat
- *Create checkpoints* at visited tiles and *view your checkpoint list* to plan routes

---

## User Stories
- As a user, I want to **add a checkpoint at my current location** so I can return to important spots later. *(add X to Y)*
- As a user, I want to **view a list of all checkpoints** (with names and coordinates) so I can choose where to head next. *(view a list)*
- As a user, I want to **place a torch** so I can create a safe lit area and push the frontier forward.
- As a user, I want to **refuel my lantern from my inventory** so I can keep exploring deeper.
- As a user, I want to **advance time by one tick** to see how light decays and how the cave state changes.
