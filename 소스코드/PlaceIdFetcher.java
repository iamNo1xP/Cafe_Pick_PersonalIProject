//장소id를 가져오는 코드
package o;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;

public class PlaceIdFetcher {

 private static final String API_KEY = "***************************************"; // API키

 public static void main(String[] args) {
     String placeName = "대설효자전주대점";
     String placeId = fetchPlaceId(placeName);
     if (placeId != null) {
         System.out.println("Place ID: " + placeId);
     } else {
         System.out.println("Place ID를 찾을 수 없습니다.");
     }
 }

 
 
 public static String fetchPlaceId(String placeName) {
     OkHttpClient client = new OkHttpClient();

     String url = String.format(
         "https://maps.googleapis.com/maps/api/place/findplacefromtext/json?input=%s&inputtype=textquery&fields=place_id&key=%s",
         placeName.replace(" ", "+"), API_KEY
     );

     Request request = new Request.Builder()
         .url(url)
         .build();

     try (Response response = client.newCall(request).execute()) {
         if (!response.isSuccessful()) {
             System.out.println("요청 실패: " + response.code());
             return null;
         }

         String responseBody = response.body().string();
         JsonObject json = JsonParser.parseString(responseBody).getAsJsonObject();
         JsonArray candidates = json.getAsJsonArray("candidates");

         if (candidates.size() > 0) {
             JsonObject firstCandidate = candidates.get(0).getAsJsonObject();
             return firstCandidate.get("place_id").getAsString();
         }

     } catch (Exception e) {
         e.printStackTrace();
     }

     return null;
 }
}
