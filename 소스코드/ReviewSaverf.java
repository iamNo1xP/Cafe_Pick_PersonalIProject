// 리뷰를 db에 넣는 코드
package o;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ReviewSaverf {
    private static final String DB_URL  =
        "jdbc:mysql://localhost:3306/cafe_reviews_db?useSSL=false&serverTimezone=UTC";
    private static final String DB_USER = "root";
    private static final String DB_PASS = "Zbzbdpf!4";

    public static void saveReview(String placeId,
                                  String author,
                                  double rating,
                                  String originalText,
                                  String translatedText) {
        if (isPlaceIdExists(placeId, author)) return;

        // 키워드 추출
        List<String> kws = extractKeywordsFromDB(translatedText);
        String kwStr = String.join(",", kws);

        String sql = "INSERT INTO reviews "
                   + "(place_id, author_name, rating, original_text, translated_text, keywords) "
                   + "VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASS);
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, placeId);
            ps.setString(2, author);
            ps.setDouble(3, rating);
            ps.setString(4, originalText);
            ps.setString(5, translatedText);
            ps.setString(6, kwStr);
            ps.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private static boolean isPlaceIdExists(String placeId, String author) {
        String sql = "SELECT COUNT(*) FROM reviews WHERE place_id = ? AND author_name = ?";
        try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASS);
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, placeId);
            ps.setString(2, author);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    private static List<String> extractKeywordsFromDB(String text) {
        List<String> found = new ArrayList<>();
        String sql = "SELECT name FROM keyword";
        try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASS);
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                String kw = rs.getString("name");
                if (text.contains(kw)) found.add(kw);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return found;
    }
}
