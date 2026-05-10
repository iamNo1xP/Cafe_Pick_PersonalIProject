/* db에서 공원 데이터를 가져와 출력하는 로직
 * 
 */

package o;

import java.sql.Connection;        // DB연결
import java.sql.DriverManager;     // 연결을 생성할 때 사용
import java.sql.ResultSet;         // SQL문 실행
import java.sql.Statement;         // SQL 결과 집합

public class _ParkLoader {

    public static void main(String[] args) {  // DB URL
    	String jdbcUrl = "jdbc:mysql://localhost:3306/cafe_reviews_db?serverTimezone=Asia/Seoul&useSSL=false&allowPublicKeyRetrieval=true";

        String dbUser = "root";      // DB 사용자명
        String dbPassword = "Zbzbdpf!4";

        try {
            //드라이버 로드
            Class.forName("com.mysql.cj.jdbc.Driver");

            //DB 연결
            Connection connection = DriverManager.getConnection(jdbcUrl, dbUser, dbPassword);

            //SQL 실행 준비
            Statement statement = connection.createStatement();

            //조건문 추가 - 묘지공원, 역사공원, 어린이공원은 제외
            String query1 = "SELECT park_name, longitude, latitude FROM park_inform " +
                           "WHERE park_type NOT IN ('묘지공원', '역사공원', '어린이공원')";

            //SQL 실행
            ResultSet resultSet = statement.executeQuery(query1);
            
            //접근성 판단 구현 변수 선언
            double minDistance = Double.MAX_VALUE;
            String closestParkName = "";

            //결과 출력
            while (resultSet.next()) {
                String parkName = resultSet.getString("park_name");
                double longitude = resultSet.getDouble("longitude");
                double latitude = resultSet.getDouble("latitude");

                System.out.println("공원명: " + parkName);

                // 미터 단위로 거리 계산
                double distanceMeter = distance(latitude, longitude, 35.813083, 127.089611, "meter");

                // 거리 출력
                if (distanceMeter >= 1000) {
                    double km = distanceMeter / 1000.0;
                    System.out.println("공원과의 거리는 " + km + " Km 입니다.\n");
                } else {
                    System.out.println("공원과의 거리는 " + distanceMeter + " m 입니다.\n");
                }

                // minDistance는 무조건 미터 기준으로 비교
                if (distanceMeter < minDistance) {
                    minDistance = distanceMeter;
                    closestParkName = parkName;
                }
            }

            //  가장 가까운 공원 출력
            if (minDistance >= 1000) {
                System.out.println("가장 가까운 공원은 \"" + closestParkName + "\"이며, 거리는 " + (minDistance / 1000) + " Km 입니다.");
            } else {
                System.out.println("가장 가까운 공원은 \"" + closestParkName + "\"이며, 거리는 " + minDistance + " m 입니다.");
            }

            
            resultSet.close();
            statement.close();
            connection.close();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    
    
    private static double distance(double lat1, double lon1, double lat2, double lon2, String unit) {
        double R = 6371.0; // 지구 반지름 (km)

        double dLat = deg2rad(lat2 - lat1);
        double dLon = deg2rad(lon2 - lon1);

        double a = Math.sin(dLat / 2) * Math.sin(dLat / 2) + Math.cos(deg2rad(lat1)) * Math.cos(deg2rad(lat2)) * Math.sin(dLon / 2) * Math.sin(dLon / 2);

        double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
        double dist = R * c; // km 단위

        if ("meter".equalsIgnoreCase(unit)) {
            dist *= 1000;
        }

        return dist;
    }


	// 십진수를 라디안으로 리턴
	private static double deg2rad(double deg) {
		return (deg * Math.PI / 180.0);
	}
}
