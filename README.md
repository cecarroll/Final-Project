# Double-Sided Pit Auction: an Agent-Based Market in Java

An agent-based model of a double-sided "pit" auction, in which buyers and sellers who know nothing but their own valuation and recent bids grope their way toward a market price. This was my final project for CS 121 (Ball State University). I built it to show a market process emerging from methodologically individual agents, in the spirit of Austrian price theory, with no auctioneer and no equilibrium imposed from outside.

## The model

- **Agents.** `Game` creates *N* agents (default 10) with valuations evenly spaced from 2p/N up to 2p, where p is a reference price (default $10, so $2 to $20). The lower half are **sellers**, whose valuation is a reservation cost. The upper half are **buyers**, whose valuation is willingness to pay.
- **Bidding rule.** Each turn, every agent updates its posted bid from the last five bids on its side of the market, anchored to its own valuation:
  - Buyers bid toward the recent average plus a markup, and never above their valuation.
  - Sellers ask toward the recent average minus a markdown, and never below their cost.
  - An agent that has already traded resets once to 95% (buyers) or 105% (sellers) of the recent average.
- **Matching.** After each update the market scans for crossing pairs: a buyer whose valuation exceeds a seller's posted ask, or a seller whose cost is below a buyer's posted bid. The first crossing pair trades at the posted price, and both agents leave the round.
- **Accounting.** Buyer surplus = valuation − price. Seller surplus = price − cost. Cumulative surplus is tracked by side.
- **Rounds.** A round ends after N/2 trades, which is enough for every buyer–seller pair to have cleared once. Between rounds, everyone re-enters the market with their bid history intact, so prices across rounds show whether the market is converging.

```
HasMenu (interface)    start() / menu() contract, shared input reader
Agent                  valuation, bid, profit, turn state
 ├── Buyer             bid-update rule, Buy() settlement
 └── Seller            ask-update rule, Sell() settlement
Game                   agent creation, turn loop, matching, bid/sale history
Main                   new Game(true, 10.00, 10).start()
```

## Running it

Requires a JDK (8+).

```bash
make run        # compiles everything, then runs Main
make clean      # removes .class files
```

Or without make: `javac *.java && java Main`.

The simulation is menu-driven:
- **Between-rounds menu:** `0` starts a round, `1` prints the sale and bid history plus total surplus by side, `2` quits.
- **In-round menu:** `0` advances one turn, `1` shows the bid history.

Input can also be piped in, for example: `printf '0\n0\n0\n0\n0\n1\n2\n2\n' | java Main`.

## Design notes

The original working notes are kept here because they show how the design evolved:

> Bids can be accepted as soon as one is above the price that a prospective seller could sell at. There is only one commodity bought per round per buyer and sold per seller. Excess is a goal to maximize for each agent. This may eventually lead to strategy in time where someone waits for a better bid.

> Whenever agents place a bid, they make a bid object that has the value of it, and importantly, the agent gets a pointer to the bid. When the bid gets accepted, we can delete it and then at the start of the next turn, we can check whether it exists and just do the accounting and end the turn.

## Possible extensions

- Learning or strategic waiting: let agents hold out for a better price instead of following a fixed update rule.
- Non-uniform valuation distributions and supply/demand shocks between rounds.
- A batch mode that runs many rounds silently and plots price convergence against the competitive equilibrium (the crossing of the supply and demand curves implied by the valuations).

— Cole Carroll
