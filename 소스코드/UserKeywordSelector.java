package o;

import javax.swing.*;

import java.awt.*;
import java.sql.*;
import java.util.*;
import java.util.List;
import java.sql.SQLException;
import java.util.LinkedHashSet;
import java.util.Set;

public class UserKeywordSelector {
    // DB 연결 정보
    private static final String DB_URL  =
        "jdbc:mysql://localhost:3306/cafe_reviews_db?serverTimezone=Asia/Seoul&useSSL=false&allowPublicKeyRetrieval=true";
    private static final String DB_USER = "root";
    private static final String DB_PASS = "Zbzbdpf!4";

    private static int currentUserId;
    private static JFrame frame;
    private static final Map<String,Integer> keywordMap = new LinkedHashMap<>();

    public static void main(String[] args) {
        initDB();
        initUser();
        SwingUtilities.invokeLater(UserKeywordSelector::buildAndShowGUI);
        
    }

    // 테이블 생성
    private static void initDB() {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASS);
                 Statement stmt = conn.createStatement()) {

                String ddlUsers = """
                    CREATE TABLE IF NOT EXISTS users (
                      user_id   INT AUTO_INCREMENT PRIMARY KEY,
                      username  VARCHAR(50) NOT NULL UNIQUE
                    ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;""";

                String ddlKeywords = """
                    CREATE TABLE IF NOT EXISTS keywords (
                      keyword_id INT AUTO_INCREMENT PRIMARY KEY,
                      keyword    VARCHAR(255) NOT NULL UNIQUE
                    ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;""";

                String ddlMap = """
                    CREATE TABLE IF NOT EXISTS user_keywords_map (
                      user_id    INT NOT NULL,
                      keyword_id INT NOT NULL,
                      PRIMARY KEY(user_id, keyword_id),
                      FOREIGN KEY(user_id)    REFERENCES users(user_id)    ON DELETE CASCADE,
                      FOREIGN KEY(keyword_id) REFERENCES keywords(keyword_id) ON DELETE CASCADE
                    ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;""";

                String ddlLocations = """
                    CREATE TABLE IF NOT EXISTS user_locations (
                      user_id   INT PRIMARY KEY,
                      latitude  DOUBLE NOT NULL,
                      longitude DOUBLE NOT NULL,
                      FOREIGN KEY(user_id) REFERENCES users(user_id) ON DELETE CASCADE
                    ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;""";

                String ddlReviews = """
                    CREATE TABLE IF NOT EXISTS reviews (
                      place_id        VARCHAR(100) NOT NULL,
                      author_name     VARCHAR(100),
                      rating          DOUBLE,
                      original_text   TEXT,
                      translated_text TEXT,
                      keywords        VARCHAR(500),
                      PRIMARY KEY(place_id, author_name)
                    ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;""";

                String ddlStoreMap = """
                    CREATE TABLE IF NOT EXISTS store_keywords_map (
                      store_id   VARCHAR(50) NOT NULL,
                      keyword_id INT         NOT NULL,
                      PRIMARY KEY(store_id, keyword_id),
                      FOREIGN KEY(store_id)   REFERENCES cafe_store_information(store_id) ON DELETE CASCADE,
                      FOREIGN KEY(keyword_id) REFERENCES keywords(keyword_id)            ON DELETE CASCADE
                    ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;""";

                stmt.executeUpdate(ddlUsers);
                stmt.executeUpdate(ddlKeywords);
                stmt.executeUpdate(ddlMap);
                stmt.executeUpdate(ddlLocations);
                stmt.executeUpdate(ddlReviews);
                stmt.executeUpdate(ddlStoreMap);
                String populateSql = """
                		  INSERT IGNORE INTO store_keywords_map(store_id, keyword_id)
                		    SELECT s.store_id, kw.keyword_id
                		      FROM cafe_store_information AS s
                		      JOIN keywords AS kw
                		        ON s.small_category_name = kw.keyword
                		        OR  s.mid_category_name   = kw.keyword
                		        OR  s.large_category_name = kw.keyword
                		""";
                		stmt.executeUpdate(populateSql);
            }
            populateStoreKeywordsMap();
        } catch (Exception e) {
            e.printStackTrace();
            System.exit(1);
        }
    }
    
    private static void populateStoreKeywordsMap() {
        String sql = """
          INSERT IGNORE INTO store_keywords_map(store_id, keyword_id)
            SELECT DISTINCT s.store_id, k.id
              FROM cafe_store_information AS s
              JOIN keyword AS k
                ON  s.small_category_name = k.name
                OR  s.mid_category_name   = k.name
                OR  s.large_category_name = k.name
          """;
        try ( Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASS);
              Statement stmt = conn.createStatement() ) {
            stmt.executeUpdate("TRUNCATE TABLE store_keywords_map");
            int cnt = stmt.executeUpdate(sql);
            System.out.println("store_keywords_map에 " + cnt + "개 매핑을 추가했습니다.");
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
    
    // 사용자 등록 및 로그인
    private static void initUser() {
        String name;
        do {
            name = JOptionPane.showInputDialog(null, "사용자 이름을 입력하세요:");
            if (name == null) System.exit(0);
            name = name.trim();
        } while (name.isEmpty());

        try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASS)) {
            String upsert = "INSERT IGNORE INTO users(username) VALUES(?)";
            try (PreparedStatement ps = conn.prepareStatement(upsert)) {
                ps.setString(1, name);
                ps.executeUpdate();
            }
            String select = "SELECT user_id FROM users WHERE username = ?";
            try (PreparedStatement ps = conn.prepareStatement(select)) {
                ps.setString(1, name);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) currentUserId = rs.getInt("user_id");
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
            System.exit(1);
        }
    }
    
    private static Set<String> recommendRelatedKeywords(int userId) throws SQLException {
        String sql = """
          SELECT DISTINCT COALESCE(p.name, s.name) AS related_name
            FROM user_keywords_map ukm
            JOIN keywords       kw ON ukm.keyword_id = kw.keyword_id
            JOIN keyword         c ON c.name = kw.keyword
            LEFT JOIN keyword   p ON p.id = c.parent_id
            LEFT JOIN keyword   s ON c.parent_id = s.parent_id
                                 AND s.id <> c.id
           WHERE ukm.user_id = ?
          """;

        Set<String> result = new LinkedHashSet<>();
        try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASS);
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    result.add(rs.getString("related_name"));
                }
            }
        }
        return result;
    }

    // 메인 GUI
    private static void buildAndShowGUI() {
        frame = new JFrame("사용자 취향 키워드 선택");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(400, 700);

        loadAllKeywords();
        Set<Integer> selectedIds = loadUserKeywords();

        JPanel outer = new JPanel();
        outer.setLayout(new BoxLayout(outer, BoxLayout.Y_AXIS));
        outer.add(Box.createRigidArea(new Dimension(0, 20)));

        // 토글 그리드
        JPanel grid = new JPanel(new GridLayout(0, 3, 10, 10));
        List<JToggleButton> toggles = new ArrayList<>();
        for (var entry : keywordMap.entrySet()) {
            JToggleButton btn = new JToggleButton(entry.getKey());
            if (selectedIds.contains(entry.getValue())) btn.setSelected(true);
            toggles.add(btn);
            grid.add(btn);
        }
        JScrollPane scroll = new JScrollPane(grid);
        scroll.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
        scroll.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        scroll.setBorder(BorderFactory.createEmptyBorder(0, 20, 0, 20));
        outer.add(scroll);
        outer.add(Box.createRigidArea(new Dimension(0, 20)));

        // 버튼
        JButton saveBtn    = new JButton("키워드 저장");
        JButton locBtn     = new JButton("내 위치 설정");
        JButton searchBtn  = new JButton("주변 카페 검색");
        JButton relatedBtn = new JButton("특성 기반 추천");
        JButton byAllBtn   = new JButton("내 키워드 기반 추천");
        JButton byOneBtn   = new JButton("선택 키워드 추천");

        saveBtn.addActionListener(e -> {
            saveUserKeywords(toggles);
            JOptionPane.showMessageDialog(frame, "선택한 키워드가 저장되었습니다.");
        });

        locBtn.addActionListener(e -> {
            String latStr = JOptionPane.showInputDialog(frame, "위도를 입력하세요:");
            String lngStr = JOptionPane.showInputDialog(frame, "경도를 입력하세요:");
            try {
                double lat = Double.parseDouble(latStr);
                double lng = Double.parseDouble(lngStr);
                saveUserLocation(currentUserId, lat, lng);
                JOptionPane.showMessageDialog(frame, "위치가 저장되었습니다.");
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(frame, "숫자 형식이 잘못되었습니다.");
            }
        });

        searchBtn.addActionListener(e -> {
            String radStr = JOptionPane.showInputDialog(frame, "몇 m 반경을 검색할까요?", "300");
            if (radStr != null) {
                try {
                    double radius = Double.parseDouble(radStr);
                    List<Cafe> cafes = recommendNearbyCafes(currentUserId, radius);
                    showCafesDialog(cafes);
                } catch (NumberFormatException nf) {
                    JOptionPane.showMessageDialog(frame, "올바른 숫자를 입력해주세요.");
                } catch (SQLException ex) {
                    ex.printStackTrace();
                    JOptionPane.showMessageDialog(frame, "검색 중 오류가 발생했습니다.");
                }
            }
        });

        relatedBtn.addActionListener(e -> {
            try {
                Set<String> recs = recommendRelatedKeywords(currentUserId);
                String msg = recs.isEmpty() 
                    ? "추천된 키워드가 없습니다."
                    : String.join("\n", recs);
                JOptionPane.showMessageDialog(frame,
                    msg,
                    "추천된 키워드 (" + recs.size() + "건)",
                    JOptionPane.PLAIN_MESSAGE
                );
            } catch (SQLException ex) {
                ex.printStackTrace();
                JOptionPane.showMessageDialog(frame,
                    "키워드 추천 중 오류가 발생했습니다.",
                    "오류",
                    JOptionPane.ERROR_MESSAGE
                );
            }
        });
        

        byAllBtn.addActionListener(e -> {
            try {
                List<Cafe> cafes = recommendByAllUserKeywords(currentUserId);
                showCafesDialog(cafes);
            } catch (SQLException ex) {
                ex.printStackTrace();
                JOptionPane.showMessageDialog(frame,
                    "추천 중 오류가 발생했습니다.",
                    "오류",
                    JOptionPane.ERROR_MESSAGE
                );
            }
        });

        byOneBtn.addActionListener(e -> recommendBySelectedKeyword(toggles));

        JPanel btnPanel = new JPanel();
        btnPanel.add(saveBtn);
        btnPanel.add(locBtn);
        btnPanel.add(searchBtn);
        btnPanel.add(relatedBtn);
        btnPanel.add(byAllBtn);
        btnPanel.add(byOneBtn);

        outer.add(btnPanel);
        outer.add(Box.createRigidArea(new Dimension(0,20)));

        frame.setContentPane(outer);
        frame.setVisible(true);
    }

    // 키워드 전체 로딩
    private static void loadAllKeywords() {
        keywordMap.clear();
        String sql = "SELECT id AS keyword_id, name AS keyword FROM keyword ORDER BY id";
        try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASS);
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                keywordMap.put(rs.getString("keyword"), rs.getInt("keyword_id"));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        keywordMap.put("그 외", 0);
    }

    // 사용자 선택 키워드 로딩
    private static Set<Integer> loadUserKeywords() {
        Set<Integer> set = new HashSet<>();
        String sql = "SELECT keyword_id FROM user_keywords_map WHERE user_id = ?";
        try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASS);
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, currentUserId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) set.add(rs.getInt("keyword_id"));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return set;
    }

    // 키워드 저장
    private static void saveUserKeywords(List<JToggleButton> toggles) {
        String delSql   = "DELETE FROM user_keywords_map WHERE user_id = ?";
        String upsertKw = "INSERT IGNORE INTO keywords(keyword) VALUES(?)";
        String selKw    = "SELECT keyword_id FROM keywords WHERE keyword = ?";
        String insMap   = "INSERT INTO user_keywords_map(user_id, keyword_id) VALUES(?, ?)";

        try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASS);
             PreparedStatement del = conn.prepareStatement(delSql)) {
            conn.setAutoCommit(false);
            del.setInt(1, currentUserId);
            del.executeUpdate();

            for (JToggleButton btn : toggles) {
                if (!btn.isSelected()) continue;
                String kw = btn.getText();
                if ("그 외".equals(kw)) {
                    String input = JOptionPane.showInputDialog(frame, "키워드를 입력하세요:");
                    if (input == null || input.trim().isEmpty()) continue;
                    kw = input.trim();
                }
                try (PreparedStatement ps = conn.prepareStatement(upsertKw)) {
                    ps.setString(1, kw);
                    ps.executeUpdate();
                }
                int kwId = 0;
                try (PreparedStatement ps = conn.prepareStatement(selKw)) {
                    ps.setString(1, kw);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (rs.next()) kwId = rs.getInt("keyword_id");
                    }
                }
                if (kwId > 0) {
                    try (PreparedStatement ps = conn.prepareStatement(insMap)) {
                        ps.setInt(1, currentUserId);
                        ps.setInt(2, kwId);
                        ps.executeUpdate();
                    }
                }
            }
            conn.commit();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // 사용자 위치 저장
    private static void saveUserLocation(int userId, double lat, double lng) {
        String sql = """
          INSERT INTO user_locations(user_id, latitude, longitude)
          VALUES(?, ?, ?)
          ON DUPLICATE KEY UPDATE
            latitude  = VALUES(latitude),
            longitude = VALUES(longitude)
        """;
        try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASS);
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ps.setDouble(2, lat);
            ps.setDouble(3, lng);
            ps.executeUpdate();
        } catch (SQLException ex) {
            ex.printStackTrace();
        }
    }

    // 반경 내 추천
    public static List<Cafe> recommendNearbyCafes(int userId, double radius) throws SQLException {
        String sql = """
          SELECT
            s.store_id, s.store_name, s.branch_name,
            ST_Distance_Sphere(
              POINT(u.longitude, u.latitude),
              POINT(s.longitude, s.latitude)
            ) AS dist_m
          FROM user_locations AS u
          CROSS JOIN cafe_store_information AS s
          WHERE u.user_id = ?
            AND ST_Distance_Sphere(
                  POINT(u.longitude, u.latitude),
                  POINT(s.longitude, s.latitude)
                ) <= ?
        """;

        List<Cafe> list = new ArrayList<>();
        try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASS);
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ps.setDouble(2, radius);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(new Cafe(
                        rs.getString("store_id"),
                        rs.getString("store_name"),
                        rs.getString("branch_name"),
                        rs.getDouble("dist_m")
                    ));
                }
            }
        }
        return list;
    }

    // 내 키워드 기반 추천
    private static List<Cafe> recommendByAllUserKeywords(int userId) throws SQLException {
        String sql = """
          SELECT DISTINCT
            s.store_id,
            s.store_name,
            s.branch_name,
            NULL AS dist_m
          FROM user_keywords_map uk
          JOIN store_keywords_map sk
            ON uk.keyword_id = sk.keyword_id
          JOIN cafe_store_information s
            ON sk.store_id = s.store_id
          WHERE uk.user_id = ?
        """;

        List<Cafe> list = new ArrayList<>();
        try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASS);
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(new Cafe(
                        rs.getString("store_id"),
                        rs.getString("store_name"),
                        rs.getString("branch_name"),
                        0.0
                    ));                }
            }
        }
        return list;
    }

    // 선택 키워드 기반 추천
    private static void recommendBySelectedKeyword(List<JToggleButton> toggles) {
        // 팝업으로 키워드 선택
        String kw = (String) JOptionPane.showInputDialog(
            frame,
            "카페를 추천할 키워드를 선택하세요:",
            "키워드 선택",
            JOptionPane.PLAIN_MESSAGE,
            null,
            keywordMap.keySet().toArray(),
            null
        );
        if (kw == null) return;
        
        int kwId = 0;
        String idSql = "SELECT keyword_id FROM keywords WHERE keyword = ?";
        try (Connection conn = DriverManager.getConnection(DB_URL,DB_USER,DB_PASS);
             PreparedStatement psId = conn.prepareStatement(idSql)) {
            psId.setString(1, kw);
            try (ResultSet rs = psId.executeQuery()) {
                if (rs.next()) kwId = rs.getInt(1);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        if (kwId == 0) {
            JOptionPane.showMessageDialog(frame, "유효한 키워드를 선택해주세요.");
            return;
        }

        // ② 이제 store_keywords_map 과 조인
        String sql = """
          SELECT s.store_id, s.store_name, s.branch_name, NULL AS dist_m
            FROM cafe_store_information s
            JOIN store_keywords_map sk ON s.store_id = sk.store_id
           WHERE sk.keyword_id = ?
        """;

        List<Cafe> list = new ArrayList<>();
        try (Connection conn = DriverManager.getConnection(DB_URL,DB_USER,DB_PASS);
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, kwId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(new Cafe(
                        rs.getString("store_id"),
                        rs.getString("store_name"),
                        rs.getString("branch_name"),
                        0.0
                    ));
                }
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(frame, "추천 중 오류가 발생했습니다.", "오류", JOptionPane.ERROR_MESSAGE);
            return;
        }
        showCafesDialog(list);
    }

    // 카페 리스트 보여주는 다이얼로그 (거리 null 도 처리)
    private static void showCafesDialog(List<Cafe> cafes) {
        JDialog dialog = new JDialog(frame, "추천 카페 (" + cafes.size() + "건)", true);

        String[] cols = {"매장명","지점명","거리(m)"};
        Object[][] data = new Object[cafes.size()][3];
        for (int i = 0; i < cafes.size(); i++) {
            Cafe c = cafes.get(i);
            data[i][0] = c.getName();
            data[i][1] = c.getBranch();
            data[i][2] = c.getDist()>0 ? String.format("%.1f", c.getDist()) : "";
        }
        JTable table = new JTable(data, cols);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        JScrollPane scroll = new JScrollPane(table);
        scroll.setPreferredSize(new Dimension(450, 300));

        // 버튼 패널에 후기 버튼 추가
        JPanel btns = new JPanel();
        JButton reviewBtn = new JButton("후기");
        reviewBtn.addActionListener(e -> {
            int sel = table.getSelectedRow();
            if (sel < 0) {
                JOptionPane.showMessageDialog(dialog, "후기를 볼 카페를 선택하세요.");
                return;
            }
            int modelIdx = table.convertRowIndexToModel(sel);
            fetchAndSaveReviews(cafes.get(modelIdx));
        });
        JButton okBtn = new JButton("확인");
        okBtn.addActionListener(e -> dialog.dispose());
        btns.add(reviewBtn);
        btns.add(okBtn);

        dialog.setLayout(new BorderLayout());
        dialog.add(scroll, BorderLayout.CENTER);
        dialog.add(btns, BorderLayout.SOUTH);
        dialog.pack();
        dialog.setLocationRelativeTo(frame);
        dialog.setVisible(true);
    }


    // 리뷰 가져와 저장 후, 새 창에 번역리뷰만 보여주기
    private static void fetchAndSaveReviews(Cafe cafe) {
        try {
            String placeId = PlaceIdFetcher.fetchPlaceId(cafe.getName());
            if (placeId == null) {
                JOptionPane.showMessageDialog(frame, "Place ID를 찾을 수 없습니다.");
                return;
            }
            List<String> reviews = PlaceReviewFetcher.fetchReviews(placeId);
            JOptionPane.showMessageDialog(frame,
                "리뷰 저장이 완료되었습니다.\n총 " + reviews.size() + "건");
            showReviewsDialog(placeId);
        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(frame,
                "리뷰 처리 중 오류: " + ex.getMessage());
        }
    }

    // 저장된 번역리뷰만 보여주는 다이얼로그
    private static void showReviewsDialog(String placeId) {
        String sql = "SELECT translated_text FROM reviews WHERE place_id = ? ORDER BY author_name";
        List<String> list = new ArrayList<>();
        try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASS);
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, placeId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(rs.getString("translated_text"));
            }
        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(frame, "리뷰 로딩 중 오류가 발생했습니다.");
            return;
        }

        String[] cols = {"번역된 리뷰"};
        Object[][] data = new Object[list.size()][1];
        for (int i = 0; i < list.size(); i++) {
            data[i][0] = list.get(i);
        }
        JTable table = new JTable(data, cols);
        table.setAutoCreateRowSorter(true);
        JScrollPane scroll = new JScrollPane(table);
        scroll.setPreferredSize(new Dimension(500, 300));

        JDialog dlg = new JDialog(frame, "번역된 리뷰 (" + list.size() + "건)", true);
        JButton close = new JButton("닫기");
        close.addActionListener(e -> dlg.dispose());

        JPanel bp = new JPanel();
        bp.add(close);

        dlg.getContentPane().setLayout(new BorderLayout());
        dlg.getContentPane().add(scroll, BorderLayout.CENTER);
        dlg.getContentPane().add(bp, BorderLayout.SOUTH);
        dlg.pack();
        dlg.setLocationRelativeTo(frame);
        dlg.setVisible(true);
    }

    // DTO
    public static class Cafe {
        private final String storeId, name, branch;
        private final double dist;
        public Cafe(String storeId, String name, String branch, double dist) {
            this.storeId = storeId; 
            this.name = name;
            this.branch = branch;   
            this.dist = dist;
        }
        public String getStoreId() { return storeId; }
        public String getName()    { return name;    }
        public String getBranch()  { return branch;  }
        public double getDist()    { return dist;    }
    }
}
