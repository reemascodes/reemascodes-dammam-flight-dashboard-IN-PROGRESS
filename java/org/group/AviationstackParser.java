package org.group;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.util.ArrayList;
import java.util.List;

public class AviationstackParser {

    public static List<boardentry> parseFlights(String json) {
        List<boardentry> list = new ArrayList<>();

        JsonObject root = JsonParser.parseString(json).getAsJsonObject();
        if (root.get("data") == null || root.get("data").isJsonNull()) {
            return list;
        }

        JsonArray data = root.getAsJsonArray("data");

        for (JsonElement element : data) {
            JsonObject flight = element.getAsJsonObject();

            JsonObject dep = getObject(flight, "departure");
            JsonObject arr = getObject(flight, "arrival");
            JsonObject airline = getObject(flight, "airline");
            JsonObject flightInfo = getObject(flight, "flight");
            JsonObject aircraft = getObject(flight, "aircraft");

            boolean codeshare = flightInfo != null
                    && flightInfo.has("codeshared")
                    && !flightInfo.get("codeshared").isJsonNull();

            boardentry entry = new boardentry(getString(flightInfo, "iata"), getString(airline, "name"), getString(dep, "airport"), getString(dep, "iata"), getString(arr, "airport"), getString(arr, "iata"), getString(dep, "scheduled"), getString(dep, "estimated"), getInt(dep, "delay"), getString(flight, "flight_status"), getString(dep, "terminal"), getString(dep, "gate"), getString(aircraft, "icao24"), codeshare);
            list.add(entry);
        }
        return list;
    }

    private static JsonObject getObject(JsonObject parent, String key) {
        if (parent == null ||!parent.has(key) || parent.get(key).isJsonNull()) {
            return null;
        }
        return parent.getAsJsonObject(key);
    }
    private static String getString(JsonObject obj, String key) {
        if (obj == null || !obj.has(key) || obj.get(key).isJsonNull()) {
            return null;
        }
        return obj.get(key).getAsString();
    }
    private static Integer getInt(JsonObject obj, String key) {
        if (obj == null || !obj.has(key) || obj.get(key).isJsonNull()) {
            return null;
        }
        return obj.get(key).getAsInt();
    }
}