
# Stamina Bar for Minecraft 1.21.1
Stamina Bar is an independent Minecraft add-on featuring a newly added stamina bar that is used in lieu of hunger to
determine sprinting status. The objective of this mode is to not feel limiting, but enhance the movement experience.

# Features
The stamina bar drains as the player takes an action that uses stamina (i.e. running/swimming) and begins filling after
a delay once the player stops taking any stamina draining actions.

### Boosting
The make the stamina bar feel less hindering, there is a marker located on the stamina bar that when reached gives the 
player a movement speed boost for as long as you maintain your current sprint. Stopping stops the boost. The location 
of the marker is dynamic whose location is determined based on the following formula (0.2 is configurable):
 * currentStamina - (0.2*maxStamina)

This helps the stamina bar not feel as limiting when running long distances but makes it beneficial for shorter 
distances (e.g. looting a structure).

### Exhaustion
Running until you are completely out of stamina makes you "exhausted", giving the player a **longer** stamina regen delay 
(which is the period of time it makes before you stop running and start regaining stamina).

# Configuration
There are a large number of configurable parameters to help the mode feel how you want it to. Through configuration, you
can modify:
- Maximum stamina
- Stamina regeneration rate
- Stamina drain rate
- Stamina regen delay
  - Number of ticks before stamina starts to regen after stopping stamina use
- Exhausted regen delay scale
  - When exhausted, (this * staminaRegenDelay) determines how long exhaustion lasts
- Stamina recover percent
  - After exhausting, % of maximum stamina that needs to be reached before being able to run again
- Enable/disable boosting
- Boosted speed increase
  - How much of a speed boost you get when boosting
- Boosted calculation percent
  - Determines "how long" it takes to become boosted as a factor of your maximum stamina
- Boosted falloff ticks 
  - How long boosted will last until it gets turn off
- X/Y locations of the stamina bar

# Credits
 * csilman - Programming