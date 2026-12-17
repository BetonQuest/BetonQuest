---
icon: material/calculator
---

## How to do mathematical calculations

Use [functions](../../../Documentation/Advanced/Functions.md) for calculations and logical expressions in BetonQuest.
Define them in a quest package's `functions` section, then call them from placeholders or conditions.

The goal is:

- Define a function and understand how to use it
- Calculate a value using a function
- Test against a function

## Define a function

Functions can use arithmetic operators (`+`, `-`, `*`, `/`, `%`, `^`), comparisons, logical operators, parentheses,
conditional expressions, and built-in subroutines such as `round`, `sqrt`, `min`, and `max`.
See the [Functions guide](../../../Documentation/Advanced/Functions.md) for the full syntax and subroutine list.
Use `rnd(min, max)` for a random value inside an expression, or the
[`randomnumber` placeholder](../../../Documentation/Reference/Placeholders-List.md#randomnumber) for a standalone random value.

```yaml
functions:
  price_with_tax: 'f(price, percent) = price * (1 + percent / 100)'
  meets_requirement: 'b(actual, required) = actual >= required'
```

## Use a function placeholder

The [`function` placeholder](../../../Documentation/Reference/Placeholders-List.md#function) returns a function's result.
Separate arguments with dots. Put arguments containing dots or another placeholder inside `{}`.

```yaml
functions:
  price_with_tax: 'f(price, percent) = price * (1 + percent / 100)'
actions:
  showPrice: 'notify Price: %function.price_with_tax.100.5%'
  showPlayerPrice: 'notify Price: %function.price_with_tax.{%point.price.amount%}.5%'
```

## Use a function condition

Use a Boolean function as a [`function` condition](../../../Documentation/Reference/Conditions-List.md#function).
Unlike a placeholder call, the condition takes the function identifier followed by a comma-separated argument list.

```yaml
functions:
  meets_requirement: 'b(actual, required) = actual >= required'
conditions:
  canBuy: 'function meets_requirement %point.coins.amount%,10'
```
