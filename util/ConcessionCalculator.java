package oop_2.maluti_airline.util;

public class ConcessionCalculator {

    /**
     * Calculate concession discount based on type
     */
    public static double calculateDiscount(double baseFare, String concessionType) {
        double discountRate = getDiscountRate(concessionType);
        return baseFare * discountRate;
    }

    /**
     * Get discount rate for concession type
     */
    public static double getDiscountRate(String concessionType) {
        if (concessionType == null) return 0.0;

        switch (concessionType.toLowerCase()) {
            case "student": return 0.15;
            case "senior citizen": return 0.20;
            case "cancer patient": return 0.25;
            case "government employee": return 0.10;
            default: return 0.0;
        }
    }

    /**
     * Calculate final fare after concession and location premium
     */
    public static double calculateFinalFare(double baseFare, String concessionType, String location) {
        double fareAfterLocation = applyLocationPremium(baseFare, location);
        double discountRate = getDiscountRate(concessionType);
        return fareAfterLocation * (1 - discountRate);
    }

    /**
     * Apply location-based premium
     */
    private static double applyLocationPremium(double baseFare, String location) {
        if (location == null) return baseFare;

        switch (location.toLowerCase()) {
            case "window": return baseFare * 1.1;
            case "aisle": return baseFare * 1.05;
            case "middle": return baseFare;
            default: return baseFare;
        }
    }

    /**
     * Format fare with Maluti currency
     */
    public static String formatFare(double fare) {
        return String.format("M%.2f", fare);
    }

    /**
     * Get concession details as formatted string
     */
    public static String getConcessionDetails(double baseFare, String concessionType, String location) {
        double discountRate = getDiscountRate(concessionType);
        double discountAmount = baseFare * discountRate;
        double locationPremium = applyLocationPremium(baseFare, location) - baseFare;
        double finalFare = calculateFinalFare(baseFare, concessionType, location);

        StringBuilder details = new StringBuilder();
        details.append(String.format("Base Fare: %s\n", formatFare(baseFare)));

        if (locationPremium > 0) {
            details.append(String.format("Location Premium: +%s\n", formatFare(locationPremium)));
        }

        if (discountRate > 0) {
            details.append(String.format("Concession (%s): -%s (%.0f%%)\n",
                    concessionType, formatFare(discountAmount), discountRate * 100));
        }

        details.append(String.format("Final Fare: %s", formatFare(finalFare)));

        return details.toString();
    }

    /**
     * Get discount percentage for display
     */
    public static double getDiscountPercentage(String concessionType) {
        return getDiscountRate(concessionType) * 100;
    }

    /**
     * Check if concession requires document verification
     */
    public static boolean requiresDocumentVerification(String concessionType) {
        return concessionType != null && !concessionType.equalsIgnoreCase("none");
    }

    /**
     * Get document requirements based on concession type
     */
    public static String getDocumentRequirements(String concessionType) {
        if (concessionType == null || concessionType.equalsIgnoreCase("none")) {
            return "No additional documents required for regular fare.";
        }

        switch (concessionType.toLowerCase()) {
            case "student":
                return "Required Documents:\n" +
                        "• Valid student ID card\n" +
                        "• Current year admission proof\n" +
                        "• Institution verification letter";

            case "senior citizen":
                return "Required Documents:\n" +
                        "• Government issued age proof (60+ years)\n" +
                        "• National ID or passport\n" +
                        "• Recent photograph";

            case "cancer patient":
                return "Required Documents:\n" +
                        "• Medical certificate from recognized hospital\n" +
                        "• Patient ID and treatment records\n" +
                        "• Doctor's recommendation letter";

            case "government employee":
                return "Required Documents:\n" +
                        "• Government employee ID card\n" +
                        "• Department verification letter\n" +
                        "• Recent payslip";

            default:
                return "Please carry valid ID proof for verification.";
        }
    }
}