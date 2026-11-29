package org.group;
import java.io.IOException;
import java.io.OutputStream;

import com.google.gson.Gson;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import com.sun.net.httpserver.HttpServer;

import java.net.InetSocketAddress;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.Executor;

public class Main {

    public static void main(String[] args) throws Exception {
        String json = AviationstackClient.getFlights("DMM");
        List<boardentry> board = AviationstackParser.parseFlights(json);

        System.out.println("Flights found: " + board.size());
        for (boardentry e : board) {
            if (!e.isCodeshare()) {
                System.out.println(e.getFlightNumber() + "  " + e.getOriginCode() + " -> "
                        + e.getDestinationCode() + "  " + e.getScheduled()
                        + "  delay: " + e.getDelay() + "  " + e.getStatus());
            }
        }
        HttpServer server = HttpServer.create(new InetSocketAddress(8000), 0);
        server.createContext("/", new MyHandler());
        server.setExecutor(null);
        server.start();
    }

    static class MyHandler implements HttpHandler {
        private List<boardentry> board;
        private long lastFetch = 0;

        private synchronized List<boardentry> getBoard() throws Exception {
            if (board == null || System.currentTimeMillis() - lastFetch > 60_000) {
                board = AviationstackParser.parseFlights(AviationstackClient.getFlights("DMM"));
                lastFetch = System.currentTimeMillis();
            }
            return board;
        }

        @Override
        public void handle(HttpExchange t) throws IOException {
            try {
                System.out.println("REQUEST: " + t.getRequestURI().getPath());
                String path = t.getRequestURI().getPath();
                if(path.equals("/api/dashboard")) {
                    List<boardentry> b = getBoard();
                    boardstats boardstats = new boardstats(b);
                    List<boardentry> flights = new ArrayList<>();
                    for (boardentry e : b) {
                        if (!e.isCodeshare()) {
                            flights.add(e);
                        }
                    }
                    Map<String, Object> info = new HashMap<>();
                    info.put("total", boardstats.getTotal());
                    info.put("delayed", boardstats.getDelayed());
                    info.put("cancelled", boardstats.getCancelled());
                    info.put("perine", boardstats.getPerline());
                    info.put("flights", flights);

                    byte[] bytes = new Gson().toJson(info).getBytes(java.nio.charset.StandardCharsets.UTF_8);
                    t.sendResponseHeaders(200, bytes.length);
                    OutputStream os = t.getResponseBody();
                    os.write(bytes);
                    os.close();
                    return;
                }
                if (path.equals("/")){
                    path = "/index.html";
                }
                Path filePath = Path.of("src/main/resources" + path);
                if (!Files.exists(filePath)) {
                    t.sendResponseHeaders(404, -1);
                    return;
                }

                String type = "text/html";
                if (path.endsWith(".css")) type = "text/css";
                if (path.endsWith(".js")) type = "application/javascript";
                byte[] bytes = Files.readAllBytes(filePath);
                t.sendResponseHeaders(200, bytes.length);
                OutputStream os = t.getResponseBody();
                os.write(bytes);
                os.close();
            } catch (Exception e) {
                e.printStackTrace();
                t.sendResponseHeaders(500, -1);
            }
        }
    }


    public static String getMessage() {
        return "dashboard is running!";
    }
}

