import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.io.IOException;

public class Main {
    public static void main(String[] args) {
        System.out.println("Connecting to Exchange Rate API...");

        // 1. Create a Client
        HttpClient client = HttpClient.newHttpClient();

        // 2. Create a Request (GET url)
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create("https://api.exchangerate-api.com/v4/latest/USD"))
                .GET()
                .build();

        try {
            // 3. Send the request and store response
            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

            // 4. Parse execution
            
            // Ask for User Input
            java.util.Scanner scanner = new java.util.Scanner(System.in);
            
            System.out.println("--------------------------------");
            System.out.print("Enter Amount in USD: ");
            double amount = scanner.nextDouble();
            
            System.out.print("Enter Target Currency Code (e.g. EUR, INR, JPY): ");
            String targetCurrency = scanner.next().toUpperCase();
            
            String responseBody = response.body();
            double rate = getRateFromJSON(responseBody, targetCurrency);
            
            if (rate != -1.0) {
                double convertedAmount = amount * rate;
                System.out.println("--------------------------------");
                System.out.printf("Converted: %.2f USD = %.2f %s%n", amount, convertedAmount, targetCurrency);
                System.out.println("Exchange Rate: 1 USD = " + rate + " " + targetCurrency);
                System.out.println("--------------------------------");
            } else {
                System.out.println("Error: Could not find rate for '" + targetCurrency + "'. Check your spelling.");
            }
            
            scanner.close();

        } catch (IOException | InterruptedException e) {
            e.printStackTrace();
        }
    }

    // A simple method to extract rate from JSON string manually
    private static double getRateFromJSON(String json, String currencyCode) {
        // Look for "CURRENCY": RATE in the string
        // Example: "INR": 83.50,
        String searchKey = "\"" + currencyCode + "\":";
        int index = json.indexOf(searchKey);

        if (index == -1) {
            return -1.0; // Not found
        }

        // Find the start of the number (after the colon)
        int start = index + searchKey.length();
        
        // Find the end of the number (comma or closing brace)
        int endComma = json.indexOf(",", start);
        int endBrace = json.indexOf("}", start);
        
        // Take the smaller index that isn't -1
        int end = -1;
        if (endComma == -1) end = endBrace;
        else if (endBrace == -1) end = endComma;
        else end = Math.min(endComma, endBrace);

        if (end == -1) return -1.0;

        String rateString = json.substring(start, end);
        try {
            return Double.parseDouble(rateString);
        } catch (NumberFormatException e) {
            return -1.0;
        }
    }
}

