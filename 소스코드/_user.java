//유저 선호 키워드 선택 gui창

package o;

import javax.swing.*;
import java.awt.*;
import java.sql.*;

public class _user {

    private static final String DB_URL = "jdbc:mysql://localhost:3306/cafe_reviews_db?serverTimezone=Asia/Seoul&useSSL=false&allowPublicKeyRetrieval=true";
    private static final String DB_USER = "root";
    private static final String DB_PASS = "Zbzbdpf!4";

    public static void main(String[] args) {

        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASS);
                 Statement stmt = conn.createStatement()) {

                String createTable = "CREATE TABLE IF NOT EXISTS user_keywords ("
                        + "id INT AUTO_INCREMENT PRIMARY KEY, "
                        + "keyword VARCHAR(255) NOT NULL UNIQUE"
                        + ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;";
                stmt.executeUpdate(createTable);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        SwingUtilities.invokeLater(_user::buildAndShowGUI);
    }

    private static void buildAndShowGUI() {
        JFrame frame = new JFrame("사용자 취향 키워드 선택");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(400, 500);

        JPanel outer = new JPanel();
        outer.setLayout(new BoxLayout(outer, BoxLayout.Y_AXIS));
        outer.add(Box.createRigidArea(new Dimension(0, 20)));

        JPanel grid = new JPanel(new GridLayout(3, 3, 10, 10));
        String[] keywords = {"스타벅스", "조용함", "분위기", "커피", "교통", "디저트", "대형", "소규모", "그 외"};
        JToggleButton[] toggles = new JToggleButton[keywords.length];
        for (int i = 0; i < keywords.length; i++) {
            toggles[i] = new JToggleButton(keywords[i]);
            grid.add(toggles[i]);
        }

        JPanel margin = new JPanel(new BorderLayout());
        margin.add(Box.createRigidArea(new Dimension(20, 0)), BorderLayout.WEST);
        margin.add(grid, BorderLayout.CENTER);
        margin.add(Box.createRigidArea(new Dimension(20, 0)), BorderLayout.EAST);

        outer.add(margin);
        outer.add(Box.createRigidArea(new Dimension(0, 20)));

        JButton selectBtn = new JButton("선택");
        selectBtn.addActionListener(e -> {
            for (JToggleButton toggle : toggles) {
                if (toggle.isSelected()) {
                    String kw = toggle.getText();
                    if ("그 외".equals(kw)) {
                        String input = JOptionPane.showInputDialog(frame, "키워드를 입력하세요:");
                        if (input != null && !input.trim().isEmpty()) {
                            insertKeyword(input.trim());
                        }
                    } else {
                        insertKeyword(kw);
                    }
                    toggle.setSelected(false); 
                }
            }
            JOptionPane.showMessageDialog(frame, "선택한 키워드가 저장되었습니다.");
        });
        JPanel bottom = new JPanel();
        bottom.add(selectBtn);
        outer.add(bottom);
        outer.add(Box.createRigidArea(new Dimension(0, 20)));

        frame.setContentPane(outer);
        frame.setVisible(true);
    }

    private static void insertKeyword(String keyword) {
        String sql = "INSERT IGNORE INTO user_keywords(keyword) VALUES(?)";
        try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASS);
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, keyword);
            ps.executeUpdate();
        } catch (SQLException ex) {
            ex.printStackTrace();
        }
    }
}
