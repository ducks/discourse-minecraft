package forum;

import com.google.gson.JsonParser;
import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;

final class Feed {
    record Notice(long id, String title, String author, String excerpt, int replies) {}

    private final HttpClient client = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(4)).build();
    private final HttpRequest request;

    Feed(String forum, int category) {
        var path = "/api/topic-summaries?page%5Bsize%5D=10";
        if (category > 0) path += "&filter%5BcategoryId%5D=" + category;
        request = HttpRequest.newBuilder(URI.create(forum).resolve(path))
                .header("Api-Version", "2026-08-31")
                .header("Accept", "application/vnd.api+json")
                .header("X-Requested-With", "XMLHttpRequest")
                .timeout(Duration.ofSeconds(8)).build();
    }

    List<Notice> read() throws IOException, InterruptedException {
        var response = client.send(request, HttpResponse.BodyHandlers.ofString());
        if (response.statusCode() != 200) throw new IOException("Discourse HTTP " + response.statusCode());
        var notices = new ArrayList<Notice>();
        for (var item : JsonParser.parseString(response.body()).getAsJsonObject().getAsJsonArray("data")) {
            var row = item.getAsJsonObject();
            var a = row.getAsJsonObject("attributes");
            notices.add(new Notice(row.get("id").getAsLong(), a.get("title").getAsString(),
                    a.get("username").isJsonNull() ? "unknown" : a.get("username").getAsString(),
                    a.get("excerpt").isJsonNull() ? "" : a.get("excerpt").getAsString(),
                    Math.max(0, a.get("postsCount").getAsInt() - 1)));
        }
        return List.copyOf(notices);
    }
}
