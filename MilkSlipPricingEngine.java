import java.io.BufferedReader;
import java.io.IOException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public class MilkSlipPricingEngine {

    // Column positions in golden_cases.csv
    private static final int CASE_ID = 0;
    private static final int LITRES = 3;
    private static final int STATUS = 7;
    private static final int RATE = 8;
    private static final int AMOUNT = 9;
    private static final int WHY = 10;
    private static final int COLUMNS = 11;

    public static void main(String[] args) throws IOException {
        Path file = Path.of(args.length > 0 ? args[0] : "data/golden_cases.csv");

        List<String[]> accepted = new ArrayList<>();
        List<String[]> notAccepted = new ArrayList<>();

        // Read the file line by line
        try (BufferedReader reader = Files.newBufferedReader(file, StandardCharsets.UTF_8)) {
            reader.readLine(); // skip the header
            String line;
            int lineNumber = 1;
            while ((line = reader.readLine()) != null) {
                lineNumber++;
                if (line.isBlank()) {
                    continue;
                }
                // limit keeps any commas inside the last column ("why")
                String[] row = line.split(",", COLUMNS);
                if (row.length < COLUMNS) {
                    System.out.println("Skipped damaged line " + lineNumber);
                    continue;
                }
                if (row[STATUS].trim().equals("ACCEPTED")) {
                    accepted.add(row);
                } else {
                    notAccepted.add(row);
                }
            }
        }

        System.out.println("Task 2: Milk Slip Pricing Engine");
        System.out.println();
        System.out.println("ACCEPTED DELIVERIES");
        System.out.printf("%-5s %7s %7s %10s %10s %s%n",
                "Case", "Litres", "Rate", "Amount", "Expected", "Result");

        BigDecimal total = BigDecimal.ZERO;
        int correct = 0;

        for (String[] row : accepted) {
            BigDecimal litres = roundLitres(row[LITRES]);
            BigDecimal rate = new BigDecimal(row[RATE].trim());
            BigDecimal amount = amountFor(litres, rate);
            BigDecimal expected = new BigDecimal(row[AMOUNT].trim());

            // compareTo ignores scale, so 178.0 and 178.00 are equal
            boolean ok = amount.compareTo(expected) == 0;
            if (ok) {
                correct++;
            }
            total = total.add(amount);

            System.out.printf("%-5s %7s %7s %10s %10s %s%n",
                    row[CASE_ID], litres.toPlainString(), rate.toPlainString(),
                    amount.toPlainString(), expected.toPlainString(), ok ? "OK" : "WRONG");
        }

        System.out.println();
        System.out.println("Correct amounts: " + correct + " of " + accepted.size());
        System.out.println("Total amount: Rs " + total.toPlainString());

        System.out.println();
        System.out.println("NOT ACCEPTED (status is not ACCEPTED)");
        for (String[] row : notAccepted) {
            System.out.printf("%-5s %-18s %s%n", row[CASE_ID], row[STATUS].trim(), row[WHY].trim());
        }
    }

    // The String constructor keeps the exact decimal value, so 8.35 rounds to 8.4
    static BigDecimal roundLitres(String text) {
        return new BigDecimal(text.trim()).setScale(1, RoundingMode.HALF_UP);
    }

    static BigDecimal amountFor(BigDecimal litres, BigDecimal rate) {
        return litres.multiply(rate).setScale(2, RoundingMode.HALF_UP);
    }
}
