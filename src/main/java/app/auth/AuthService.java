package app.auth;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.sql.*;

public class AuthService {

    public static boolean login(Connection conn, String username, String password) throws Exception {
        String sql = "SELECT password_hash FROM Users WHERE username=?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, username);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) return false;
                String expectedHash = rs.getString(1);
                return expectedHash != null && expectedHash.equalsIgnoreCase(sha256(password));
            }
        }
    }

    private static String sha256(String input) throws Exception {
        MessageDigest md = MessageDigest.getInstance("SHA-256");
        byte[] bytes = md.digest(input.getBytes(StandardCharsets.UTF_8));
        StringBuilder sb = new StringBuilder();
        for (byte b : bytes) sb.append(String.format("%02x", b));
        return sb.toString();
    }
}