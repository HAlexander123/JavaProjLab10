import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.URL;
import java.net.URLConnection;
import java.nio.charset.Charset;
import java.util.Scanner;

public class Main {

    private static final String URL_ADDRESS =
            "https://ewib.nbp.pl/plewibnra?dokNazwa=plewibnra.txt";

    private static final Charset FILE_CHARSET = Charset.forName("IBM852");

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        System.out.print("Enter the first three digits of the bank account: ");
        String input = scanner.nextLine().trim();

        if (!input.matches("\\d{3}")) {
            System.out.println("Invalid input - please enter exactly three digits.");
            return;
        }

        try {
            String bankName = findBankName(input);
            if (bankName == null) {
                System.out.println("No bank found for number " + input + ".");
            } else {
                System.out.println("Your account is in: " + bankName);
            }
        } catch (IOException e) {
            System.out.println("Could not load the bank list: " + e.getMessage());
        }
    }

    private static String findBankName(String bankNumber) throws IOException {
        URLConnection connection = new URL(URL_ADDRESS).openConnection();
        connection.setConnectTimeout(10_000);
        connection.setReadTimeout(30_000);

        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(connection.getInputStream(), FILE_CHARSET))) {

            String line;
            while ((line = reader.readLine()) != null) {
                String[] columns = line.split("\t");
                if (columns.length < 2) {
                    continue;
                }
                if (columns[0].trim().equals(bankNumber)) {
                    return columns[1].trim();
                }
            }
        }
        return null;
    }
}