// 가장 가까운 카페와의 거리와 그 카페와 가까운 공원 이름, 거리 출력

package o;

import java.sql.Connection;        // DB연결
import java.sql.DriverManager;     // 연결을 생성할 때 사용
import java.sql.ResultSet;         // SQL문 실행
import java.sql.Statement;         // SQL 결과 집합

public class _CafePark {

    public static void main(String[] args) {  // DB URL
    	String jdbcUrl = "jdbc:mysql://localhost:3306/cafe_reviews_db"
    					+"?serverTimezone=Asia/Seoul"
    					+"&useSSL=false"
    					+"&allowPublicKeyRetrieval=true";

        String dbUser = "root";      // DB 사용자명
        String dbPassword = "Zbzbdpf!4";

        try {
            //드라이버 로드
            Class.forName("com.mysql.cj.jdbc.Driver");

            Connection connection = DriverManager.getConnection(jdbcUrl, dbUser, dbPassword);	//DB 연결

            Statement cafeStatement = connection.createStatement();
            Statement parkStatement = connection.createStatement();

            String query = "SELECT store_name, longitude, latitude FROM cafe_store_information";	//cafesqul명령문
            String query1 = "SELECT park_name, longitude, latitude FROM park_inform " +
                    "WHERE park_type NOT IN ('묘지공원', '역사공원', '어린이공원')";

     
            ResultSet resultSet = cafeStatement.executeQuery(query);	// cafe SQL 실행
            ResultSet resultSet1 = parkStatement.executeQuery(query1);	// park SQL 실행
            
           //접근성 판단 구현 변수 선언
            double minDistance = Double.MAX_VALUE;
            double PminDistance = Double.MAX_VALUE;
            String closestCafeName = "";
            String closestParkName = "";
            double closestClon = 0;
            double closestClat = 0;

            // 카페
            while (resultSet.next()) {
                String CafeName = resultSet.getString("store_name");
                double longitude = resultSet.getDouble("longitude");
                double latitude = resultSet.getDouble("latitude");
                
                double distanceMeter = distance(latitude, longitude, 35.813083, 127.089611);	// 미터 단위로 거리 계산
                
                if (distanceMeter < minDistance) {		// minDistance는 무조건 미터 기준으로 비교
                    minDistance = distanceMeter;
                    closestCafeName = CafeName;
                    closestClon = longitude;
                    closestClat = latitude;
                }
            }

            //  가장 가까운 카페 출력
            if (minDistance >= 1000) {
                System.out.printf("공학 1관과 가장 가까운 카페는 \"%s\"이며, 거리는 %.2f Km 입니다.%n", closestCafeName, minDistance / 1000);
            } else {
                System.out.printf("공학 1관과 가장 가까운 카페는 \"%s\"이며, 거리는 %.2f m 입니다.%n", closestCafeName, minDistance);
            }
            
            
            // 공원
            while (resultSet1.next()) {
                String parkName = resultSet1.getString("park_name");
                double Plongitude = resultSet1.getDouble("longitude");
                double Platitude = resultSet1.getDouble("latitude");
                
            	double PdistanceMeter = distance(Platitude, Plongitude, closestClat, closestClon);	// 미터 단위로 거리 계산
            	
                    if (PdistanceMeter < PminDistance){
                        PminDistance = PdistanceMeter;
                        closestParkName = parkName;
                    }    
            }
                
            //  가장 가까운 공원 출력
                if (PminDistance >= 1000) {
                    System.out.printf("카페와 가장 가까운 공원은 \"%s\"이며, 거리는 %.2f Km 입니다.%n", closestParkName, PminDistance / 1000);
                } else {
                    System.out.printf("카페와 가장 가까운 공원은 \"%s\"이며, 거리는 %.2f m 입니다.%n", closestParkName, PminDistance);
                }
            
            resultSet.close();
            resultSet1.close();
            cafeStatement.close();
            parkStatement.close();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    
    
    // 거리 리턴 값 m단위임
    private static double distance(double lat1, double lon1, double lat2, double lon2) {
        double R = 6371.0; // 지구 반지름 (km)

        double dLat = deg2rad(lat2 - lat1); // 위도 차이를 라디안으로 변환
        double dLon = deg2rad(lon2 - lon1); // 경도 차이를 라디안으로 변환
        // 두 점 간 각도에 해당하는 값
        double a = Math.sin(dLat / 2) * Math.sin(dLat / 2) + Math.cos(deg2rad(lat1)) * Math.cos(deg2rad(lat2)) * Math.sin(dLon / 2) * Math.sin(dLon / 2);

        double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a)); //최종 중심각 계산
        double dist = R * c; 
        dist *= 1000; // m단위
            
        return dist;
    }


	// 십진수를 라디안으로 리턴
	private static double deg2rad(double deg) {
		return (deg * Math.PI / 180.0);
	}
}