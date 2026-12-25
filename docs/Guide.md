# Cobblemon Daycare Player Guide

[Español](Guia.md)

## Find or craft a nursery

The Nursery Terminal is where you assign parents and collect eggs. Craft one with four iron ingots, two redstone dust, one copper ingot, one smooth stone and a Cobblemon Monitor. You may also find terminals in some Cobblemon Pokémon Centers. Craft an Incubation Nest with seven sticks and a hay bale.

![Nursery Terminal with its screen on](screenshots/terminal-in-world.png)

## Your first hatchling

1. Open the Nursery Terminal and move two compatible Pokémon from your party into the habitat. Usually, you need a male and a female that share an Egg Group. The mother usually determines the offspring’s species.
2. Select **Start**. The panel shows the expected offspring and any eligible Egg Moves. Click the egg slot to collect eggs as they appear.
3. Place an egg in an Incubation Nest. Right-click the egg to check its time remaining or collect the hatchling when it’s ready.

![Togepi in the offspring preview, two parents in the habitat, and one egg in the collection slot beside Stop](screenshots/first-hatchling.png)

## Egg Groups and Ditto

Select or hover over a Pokémon in the terminal to see its Egg Group or Groups in the left panel. Look for at least one shared group when choosing parents. Ditto can breed with an eligible Pokémon regardless of sex or Egg Group. The offspring comes from the other Pokémon’s evolutionary line. Two Ditto cannot breed with each other.

![Togekiss’s details, with Flying and Fairy listed under Egg Group at the bottom](screenshots/egg-group-detail.png)

*Example: Togekiss belongs to the Flying and Fairy Egg Groups.*

## Stats and inheritance

An individual value (IV) is a number from 0 to 31 that a Pokémon receives at birth for each stat. Higher IVs improve their corresponding stats. A minimum IV is the lowest value the offspring can get for that stat.

**Example:** If the minimum HP IV is 23, the offspring’s HP IV will be between 23 and 31.

- **Power Items:** There are six, one per stat. The equipped parent’s IV is the minimum for that stat. If both parents hold the same item, the higher IV sets the minimum. Different Power Items set both minimums. Use the arrow on the left panel to see the offspring’s **Minimum IVs**.

  **Example:** An Eevee with 12 HP IV holds a Power Weight. Its eggs can roll 12–31 HP IV. If one rolls 24, the same pair’s next egg still has a minimum of 12. To raise the minimum to 24, hatch that egg, use the offspring as a parent, and give it the Power Weight.

  ![Power Weight equipped and 12 HP in the offspring preview](screenshots/power-weight-minimum-ivs.png)

  The offspring keeps its inherited minimums and passes them on even without a Power Item, including when the offspring is a different species from the parent. A higher roll is not a new minimum unless you breed that Pokémon with the matching Power Item. If the parents carry different minimums for the same stat, the higher one applies.

- **Destiny Knot:** Increases the number of stats eligible for parental IV inheritance from three to five. It does not make those IVs perfect.
- **Everstone:** If just one parent holds an Everstone, the offspring inherits that parent’s nature. When both hold one and their natures differ, either nature can be inherited.
- **Egg Moves:** The offspring can inherit compatible Egg Moves known by its parents. The terminal can display up to four.
- **Ability and Poké Ball:** These can be inherited, but the exact outcome depends on the parents. The terminal does not guarantee a particular ability.

## Masuda method

Breed Pokémon originally caught or hatched by two different players to improve the shiny chance. With the default odds, each egg has about a **1 in 683** chance instead of 1 in 4096. The terminal shows the current odds below the breeding status. Trades don't change a Pokémon's original trainer. Parents do not need to be shiny.

## Mirror Herb

1. Give a Mirror Herb to the Pokémon you want to teach, and leave one of its active move slots empty.
2. Put it in a habitat with another Pokémon that knows an eligible Egg Move. The two Pokémon do not need to be compatible for breeding.
3. With breeding stopped, press **Teach**. One eligible move is learned per click; the herb is not consumed, and the donor keeps its move.

Only one of the two Pokémon should hold a Mirror Herb.

## Habitats and progress

The first habitat is unlocked by default. The terminal has four habitat tabs, and each unlocked habitat can run its own pair. Select a locked tab to see its price. Servers can configure those prices. The terminal’s heart indicates active breeding; the exclamation mark indicates that the egg tray needs attention.

Habitats 2, 3, and 4 cost **16, 32, and 64 Relic Coins** by default. No extra economy mod is needed.

## Incubation Nests

A nest holds up to four eggs. Incubation advances while you are offline, and eggs with higher IVs generally take longer. Put the nest on a supporting block. Scaffolding lets you stack nests vertically.

Right-click an egg to see the active incubation bonuses:

| Bonus | Condition | Extra progress |
| --- | --- | ---: |
| Shelter | The nest has a roof above it and protection on at least three sides | 15% |
| Light | Block light above the nest is at least 10 | 15% |
| Caregiver | An eligible Pokémon is within 16 blocks | 30% |

Caregivers include Togepi, Exeggcute, Chansey, Blissey, Happiny, Vullaby, Togetic, Kangaskhan, Maushold, and Pokémon with Flame Body. These bonuses can stack. The base timer still runs offline, but time spent unloaded does not receive retroactive bonus progress.

**Shelter example:** Build a small barn with a solid roof and fences along both sides and the back. Leave the front open. A roof alone does not count. Right-click an egg to verify the Shelter bonus.

![Open-front barn with roof and fences on three sides](screenshots/nest-shelter-example.png)

![Incubation nests with eggs and a stacked scaffolding setup](screenshots/stacked-incubation.png)

## Hopper automation

1. Place your own Nursery Terminal above a hopper.
2. Open the terminal, select an unlocked habitat, and turn on its hopper toggle. Export starts disabled. Only the person who placed the terminal can configure its export.
3. Route the hopper into storage or into an Incubation Nest. An Incubation Nest can accept matching-owner eggs when it already has eggs inside. To hatch an egg, still interact with it yourself.

Each habitat exports through at most one terminal at a time. A village terminal can still be used for breeding, but it cannot be configured for hopper export.

| Export off | Export on |
| --- | --- |
| ![Hopper with a red X](screenshots/hopper-off.png) | ![Hopper with a green check mark](screenshots/hopper-on.png) |
