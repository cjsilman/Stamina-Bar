![stamina_bar_logo.gif](images/stamina_bar_logo.gif)

# Stamina Bar for Minecraft 1.21.1
Stamina Bar is an independent Minecraft add-on featuring a newly added stamina bar that is used in lieu of hunger to
determine sprinting status. The objective of this mode is to not feel limiting, but enhance the movement experience.

# Features
The stamina bar drains as the player takes an action that uses stamina (i.e. running/swimming) and begins filling after
a delay once the player stops taking any stamina draining actions.

![sprinting.gif](images/sprinting.gif)

### Boosting
The make the stamina bar feel less hindering, there is a marker located on the stamina bar that when reached gives the 
player a movement speed boost for as long as you maintain your current sprint. Stopping stops the boost. The location 
of the marker is dynamic whose location is determined based on the following formula (0.2 is configurable):
 * currentStamina - (0.2*maxStamina)

This helps the stamina bar not feel as limiting when running long distances but makes it beneficial for shorter 
distances (e.g. looting a structure).

![boosting.gif](images/boosting.gif)

### Exhaustion
Running until you are completely out of stamina makes you "exhausted", giving the player a **longer** stamina regen delay 
(which is the period of time it makes before you stop running and start regaining stamina).

![exhaustion.gif](images/exhaustion.gif)

### Increasing Attributes
Attributes can be increased through in-game loot. Currently only two items are added as an example.

![helmet_item.png](images/helmet_item.png)

![boots_item.png](images/boots_item.png)

#### For Modpack Developers
More items can be created and configured via a datapack. A new LootModifier type was created to assist with the 
creation of attributed items. An explanation is provided below:
```JSON
{
  "type": "staminabar:armor_attribute_loot_modifier", // LootModifier Type
  "conditions": [ // Standard minecraft loot modifier conditions (https://docs.neoforged.net/docs/resources/server/loottables/lootconditions)
    {
      "condition": "neoforge:loot_table_id",
      "loot_table_id": "minecraft:chests/village/village_armorer"
    },
    {
      "condition": "minecraft:random_chance",
      "chance": 0.25
    }
  ],
  "armor_item_parameters":
    {
      "item": "minecraft:iron_helmet", // Name of item to add to loot table
      "item_suffix": "of Max Stamina", // OPTIONAL suffix of item
      "item_rarity": "uncommon", // OPTIONAL rarity of item - common, uncommon, rare, epic
      "attributes": [ // You can specify multiple attributes
        {
          "modifier_id": "staminabar:loot/iron_helmet_of_max_stamina/max_stamina", // Custom modifier ID
          "attribute": "staminabar:max_stamina", // Attribute to edit - see names below
          "operation": "add_value", // add_value, add_multiplied_base, add_multiplied_total
          "value": 50.0,
          "slot": "head" // slot to take effect in - head, chest, legs, feet
        }
      ]
    }
}
```

# Configuration
There are a large number of configurable parameters to help the mode feel how you want it to. Through configuration, you
can modify:
- Maximum stamina _(attribute: max_stamina)_
- Stamina regeneration rate _(attribute: stamina_regen)_
- Stamina drain rate (attribute: stamina_drain)
- Stamina regen delay _(attribute: stamina_regen_delay)_
  - Number of ticks before stamina starts to regen after stopping stamina use
- Exhausted regen delay scale 
  - When exhausted, (this * staminaRegenDelay) determines how long exhaustion lasts
- Stamina recover percent _(attribute: stamina_recover_percent)_
  - After exhausting, % of maximum stamina that needs to be reached before being able to run again
- Enable/disable boosting
- Boosted speed increase 
  - How much of a speed boost you get when boosting
- Boosted calculation percent _(attribute: stamina_boost_calculation_percent)_
  - Determines "how long" it takes to become boosted as a factor of your maximum stamina
- Boosted falloff ticks _(attribute: stamina_boost_falloff_delay)_
  - How long boosted will last until it gets turn off
- X/Y locations of the stamina bar

# Credits
 * csilman - Programming