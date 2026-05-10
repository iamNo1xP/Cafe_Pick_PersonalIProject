// 후기 데이터를 가져와 한국어로 번역하는 코드
package o;

import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

import com.google.gson.*;

public class PlaceReviewFetcher {
    private static final String PLACE_API_KEY     = "***************************************";
    private static final String TRANSLATE_API_KEY = "***************************************";

    public static List<String> fetchReviews(String placeId) throws Exception {
        // 1) 장소 상세 API 호출
        String url = "https://maps.googleapis.com/maps/api/place/details/json"
            + "?place_id=" + placeId
            + "&fields=name,rating,reviews"
            + "&key=" + PLACE_API_KEY;

        String json = HttpClient.newHttpClient()
            .send(HttpRequest.newBuilder(URI.create(url)).GET().build(),
                  HttpResponse.BodyHandlers.ofString())
            .body();

        JsonObject result = JsonParser.parseString(json)
            .getAsJsonObject().getAsJsonObject("result");

        JsonArray reviews = result.getAsJsonArray("reviews");
        if (reviews == null) return List.of();

        List<String> originals = new ArrayList<>();
        List<String> authors   = new ArrayList<>();
        List<Double> ratings   = new ArrayList<>();

        for (JsonElement el : reviews) {
            JsonObject r = el.getAsJsonObject();
            authors.add(r.get("author_name").getAsString());
            ratings.add(r.get("rating").getAsDouble());
            originals.add(r.get("text").getAsString());
        }

        // 2) 번역
        List<String> translated = new ArrayList<>();
        for (String text : originals) {
            translated.add(translateText(text, "en", "ko"));
            Thread.sleep(200);
        }

        // 3) DB 저장
        for (int i = 0; i < originals.size(); i++) {
            ReviewSaverf.saveReview(
                placeId,
                authors.get(i),
                ratings.get(i),
                originals.get(i),
                translated.get(i)
            );
        }

        return originals;
    }

    private static String translateText(String text,
                                        String src, String tgt) throws Exception {
        String q = URLEncoder.encode(text, StandardCharsets.UTF_8);
        String url = "https://translation.googleapis.com/language/translate/v2"
            + "?q=" + q
            + "&source=" + src
            + "&target=" + tgt
            + "&format=text"
            + "&key=" + TRANSLATE_API_KEY;

        String body = HttpClient.newHttpClient()
            .send(HttpRequest.newBuilder(URI.create(url)).GET().build(),
                  HttpResponse.BodyHandlers.ofString())
            .body();

        JsonObject data = JsonParser.parseString(body)
            .getAsJsonObject()
            .getAsJsonObject("data")
            .getAsJsonArray("translations")
            .get(0).getAsJsonObject();

        return data.get("translatedText").getAsString();
    }
}
