public class FraudDetectionSystem {

    public boolean detectFraud(
            String accountNumber,
            String customerName,
            double transactionAmount,
            String transactionLocation,
            String transactionType) {

        // Check account information
        if (accountNumber == null || accountNumber.isEmpty()) {
            System.out.println("Invalid account number");
            return false;
        }

        if (customerName == null || customerName.isEmpty()) {
            System.out.println("Customer name is missing");
            return false;
        }

        // Check transaction amount
        if (transactionAmount <= 0) {
            System.out.println("Invalid transaction amount");
            return false;
        }

        // Check unusual transaction amount
        boolean suspicious = false;

        if (transactionAmount > 100000) {
            suspicious = true;
        }

        // Check transaction location
        if (transactionLocation == null ||
                transactionLocation.isEmpty()) {
            System.out.println("Transaction location missing");
            suspicious = true;
        }

        // Check transaction type
        if (transactionType == null ||
                transactionType.isEmpty()) {
            System.out.println("Transaction type missing");
            suspicious = true;
        }

        // AI-based fraud detection simulation
        try {
            double aiRiskScore = evaluateUsingAI(
                    accountNumber,
                    transactionAmount,
                    transactionLocation,
                    transactionType);

            if (aiRiskScore > 0.75) {
                suspicious = true;
            }

            // Additional fraud checks
            if (transactionAmount > 50000 &&
                    transactionType.equalsIgnoreCase("TRANSFER")) {
                suspicious = true;
            }

            if (transactionLocation.equalsIgnoreCase("Unknown")) {
                suspicious = true;
            }

            // Print transaction result
            if (suspicious) {
                System.out.println(
                        "ALERT: Suspicious transaction detected!");
                System.out.println("Account: " + accountNumber);
                System.out.println("Amount: " + transactionAmount);
                return true;
            } else {
                System.out.println(
                        "Transaction is safe.");
                return false;
            }

        } catch (Exception e) {
            System.out.println(
                    "Error occurred during AI fraud evaluation");
            return false;
        }
    }

    // Simulated AI model evaluation
    private double evaluateUsingAI(
            String accountNumber,
            double amount,
            String location,
            String type) {

        // Simulated AI fraud risk calculation
        if (amount > 150000) {
            return 0.95;
        } else if (amount > 100000) {
            return 0.85;
        } else if (amount > 50000 &&
                type.equalsIgnoreCase("TRANSFER")) {
            return 0.80;
        } else if (location.equalsIgnoreCase("Unknown")) {
            return 0.90;
        } else {
            return 0.20;
        }
    }

    public static void main(String[] args) {

        FraudDetectionSystem system =
                new FraudDetectionSystem();

        // Example 1: Normal transaction
        system.detectFraud(
                "ACC1001",
                "Ali",
                5000,
                "Lahore",
                "PAYMENT");

        // Example 2: Suspicious transaction
        system.detectFraud(
                "ACC1002",
                "Ahmed",
                150000,
                "Karachi",
                "TRANSFER");

        // Example 3: Incomplete transaction details
        system.detectFraud(
                "ACC1003",
                "",
                2000,
                "",
                "PAYMENT");

        // Example 4: Invalid transaction amount
        system.detectFraud(
                "ACC1004",
                "Sara",
                -500,
                "Islamabad",
                "PAYMENT");
    }
}
