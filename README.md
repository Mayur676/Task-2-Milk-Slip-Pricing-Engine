# Task 2: Milk Slip Pricing Engine

A Java program that reads milk deliveries from `data/golden_cases.csv`, works out the amount for each accepted delivery and compares it with the expected amount.

## How to start

You need JDK 11 or newer. Run this from the project folder:

```
java src/MilkSlipPricer.java
```

## Result

20 of 20 amounts are correct. The total is Rs 4448.85. The full printed result is in [output.txt](output.txt).

## Explanation

I start the program from the project folder with the command `java src/MilkSlipPricer.java`. It reads `golden_cases.csv` line by line and separates the ACCEPTED rows from the other rows. For each accepted row, it rounds the litres to one decimal, multiplies by the rate and rounds the amount to two decimals using HALF_UP. It then compares my amount with the expected amount and prints OK or WRONG. I did not use double because it stores most decimal fractions only approximately. For money, this small error can change the rounding and underpay a farmer by a paisa. BigDecimal, created from the text in the file, keeps the exact value, so 8.35 litres correctly rounds to 8.4.
