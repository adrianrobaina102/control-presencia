package software.ulpgc.controlpresencia.infrastructure.adapters.out;

import com.google.gson.Gson;
import software.ulpgc.controlpresencia.architecture.model.TrackingInfo;
import software.ulpgc.controlpresencia.architecture.ports.out.EventReader;
import software.ulpgc.controlpresencia.architecture.ports.out.HistoricalEventReader;

import java.net.http.HttpClient;
import java.net.http.HttpResponse;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;
import java.util.concurrent.CompletableFuture;

public class HttpEventReader implements EventReader, HistoricalEventReader {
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
        return HttpGetHelper.get(client, baseUrl + "/", response -> filterEvents(parseAll(response), employeeId, date), List.of());
    }

    @Override
    public List<TrackingInfo> readAll() {
        return HttpGetHelper.get(client, baseUrl + "/", this::parseAll, List.<TrackingInfo>of()).join();
    }

    private List<TrackingInfo> filterEvents(List<TrackingInfo> events, String employeeId, LocalDate date) {
        return events.stream()
                .filter(event -> event.employeeId().equals(employeeId))
                .filter(event -> LocalDate.ofInstant(event.ts(), ZoneId.systemDefault()).equals(date))
                .toList();
    }

    private List<TrackingInfo> parseAll(HttpResponse<String> response) {
        if (response.statusCode() != 200 || response.body() == null) return List.of();
        return response.body().lines()
                .filter(line -> !line.isBlank())
                .map(this::separateFields)
                .filter(fields -> fields.length >= 4)
                .map(TrackingInfo::fromFields)
                .toList();
    }

    private String[] separateFields(String line) {
        return gson.fromJson(line, String[].class);
    }
}
