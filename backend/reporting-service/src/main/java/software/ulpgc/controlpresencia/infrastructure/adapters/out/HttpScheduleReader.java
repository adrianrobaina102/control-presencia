package software.ulpgc.controlpresencia.infrastructure.adapters.out;

import com.google.gson.Gson;
import software.ulpgc.controlpresencia.architecture.model.ScheduleInfo;
import software.ulpgc.controlpresencia.architecture.ports.out.ScheduleReader;

import java.net.http.HttpClient;
import java.net.http.HttpResponse;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;

public class HttpScheduleReader implements ScheduleReader {
    private final HttpClient client;
    private final Gson gson;
    private final String baseUrl;

    public HttpScheduleReader(HttpClient client, String baseUrl, Gson gson) {
        this.client = client;
        this.gson = gson;
        this.baseUrl = baseUrl;
    }

    @Override
    public CompletableFuture<Optional<ScheduleInfo>> get(String id) {
        return HttpGetHelper.get(client, baseUrl + "/schedules/" + id, this::parseSchedule, Optional.empty());
    }

    private Optional<ScheduleInfo> parseSchedule(HttpResponse<String> response) {
        return response.statusCode() == 200
                ? Optional.ofNullable(gson.fromJson(response.body(), ScheduleInfo.class))
                : Optional.empty();
    }
}
