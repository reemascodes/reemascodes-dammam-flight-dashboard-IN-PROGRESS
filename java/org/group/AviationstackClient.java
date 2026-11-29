package org.group;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.file.Files;
import java.nio.file.Path;

public class AviationstackClient {

    public static String getFlights(String airportCode) throws Exception {
        String key = Files.readString(Path.of("C:\\Users\\Admin\\Desktop\\key.txt")).trim();

        String url = "http://api.aviationstack.com/v1/flights?access_key=" + key + "&dep_iata=" + airportCode + "&limit=100";

        HttpClient client = HttpClient.newHttpClient();
        HttpRequest request = HttpRequest.newBuilder().uri(URI.create(url)).GET().build();

        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
        System.out.println(response.statusCode());

        return response.body();
    }
}