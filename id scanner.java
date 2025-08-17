import net.sourceforge.tess4j.ITesseract;
import net.sourceforge.tess4j.Tesseract;
import net.sourceforge.tess4j.TesseractException;

import java.io.File;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class IDScannerDetector {

    // Database connection details
    static final String DB_URL = "jdbc:mysql://localhost:3306/id_scanner";
    static final String USER = "root";
    static final String PASS = "password";

    public static void main(String[] args) {
        // Path to the ID card image
        File imageFile = new File("idcard.jpg");

        // Create OCR instance
        ITesseract instance = new Tesseract();

        try {
            // Extract text from ID image
            String result = instance.doOCR(imageFile);
            System.out.println("Extracted Text:\n" + result);

            // Fraud checks
            if (result.contains("FAKE") || result.contains("SAMPLE")) {
                System.out.println("⚠️ Fraudulent ID detected!");
            } else {
                System.out.println("✅ ID looks valid, proceeding with database verification...");
                verifyWithDatabase(result);
            }

        } catch (TesseractException e) {
            System.err.println("Error during OCR: " + e.getMessage());
        }
    }

    // Database verification
    public static void verifyWithDatabase(String extractedText) {
        try (Connection conn = DriverManager.getConnection(DB_URL, USER, PASS)) {
            String query = "SELECT * FROM valid_ids WHERE id_number = ?";
            PreparedStatement stmt = conn.prepareStatement(query);

            // Example: Extracting an ID number (basic regex)
            String idNumber = extractedText.replaceAll("[^0-9]", "").substring(0, 6); // first 6 digits
            stmt.setString(1, idNumber);

            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                System.out.println("✅ ID verified in database: " + rs.getString("name"));
            } else {
                System.out.println("⚠️ ID not found in database!");
            }
        } catch (Exception e) {
            System.err.println("Database error: " + e.getMessage());
        }
    }
}
