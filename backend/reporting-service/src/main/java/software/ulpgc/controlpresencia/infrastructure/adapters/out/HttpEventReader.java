package software.ulpgc.controlpresencia.infrastructure.adapters.out;

import com.google.gson.Gson;
import software.ulpgc.controlpresencia.architecture.model.TrackingInfo;
import software.ulpgc.controlpresencia.architecture.model.TrackingType;
import software.ulpgc.controlpresencia.architecture.ports.out.EventReader;

import java.net.http.HttpClient;
import java.net.http.HttpResponse;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;
import java.util.concurrent.CompletableFuture;

public class HttpEventReader implements EventReader {
    private final HttpClient client;
    private final String baseUrl;
    private final Gson gson;

    public HttpEventReader(HttpClient client, String baseUrl, Gson gson) {
        this.client = client;
        this.baseUrl = baseUrl;
        this.gson = gson;
    }

    @Override
    public CompletableFuture<List<TrackingInfo>> getEvents(String employeeId, LocalDate date) {
        return HttpGetHelper.get(client, baseUrl + "/", response -> parseEvents(response, employeeId, date), List.of());
    }

    private List<TrackingInfo> parseEvents(HttpResponse<String> response, String employeeId, LocalDate date) {
        if (response.statusCode() != 200 || response.body() == null) return List.of();
        return response.body().lines()
                .filter(line -> !line.isBlank())
                .map(this::separateFields)
                .filter(fields -> fields.length >= 4)
                .filter(fields -> fields[1].equals(employeeId))
                .filter(fields -> LocalDate.ofInstant(Instant.parse(fields[0]), ZoneId.systemDefault()).equals(date))
                .map(this::toTrackingInfo)
                .toList();
    }

    private TrackingInfo toTrackingInfo(String[] fields) {
        return new TrackingInfo(
                Instant.parse(fields[0]),
                fields[1],
                fields[2],
                TrackingType.valueOf(fields[3])
        );
    }

    private String[] separateFields(String line) {
        return gson.fromJson(line, String[].class);
    }
}
