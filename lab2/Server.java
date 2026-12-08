import com.fastcgi.FCGIInterface;

import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;

public class Server {
    public static boolean checkHit(double x, double y, double r) {
        if (r <= 0) return false;

        boolean inSector = (x <= 0 && y >= 0) && (x * x + y * y <= r * r);
        boolean inTriangle = (x >= 0 && y >= 0) && (y <= r - 2 * x);
        boolean inRectangle = (x >= 0 && x <= r) && (y <= 0 && y >= -r);

        return inSector || inTriangle || inRectangle;
    }

    public static void sendResponse(int statusCode, String statusText, String jsonBody){
        try{
            byte[] responseBytes = jsonBody.getBytes(StandardCharsets.UTF_8);
            System.out.print("HTTP/1.1 "+ statusCode + " "+ statusText +"\r\n");
            System.out.print("Content-Type: application/json; charset=utf-8\r\n");
            System.out.print("Content-Length: " + responseBytes.length + "\r\n\r\n");
            System.out.print(jsonBody);
            System.out.flush();
        } catch(Exception e){
            e.printStackTrace();
        }
    }

    public static void sendError(int statusCode, String statusText, String errorMessage){
        String safeMessage = errorMessage.replace("\"", "'").replace("\n", " ");
        String json = "{\"error\": \"" + safeMessage + "\"}";
        sendResponse(statusCode, statusText, json);
    }

    public static void main(String[] args) {
        FCGIInterface fcgi = new FCGIInterface();
        DateTimeFormatter timeFormatter = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm:ss");

        while (fcgi.FCGIaccept() >= 0) {
            long startTime = System.nanoTime();
            try {
                try{
                    String contentLengthStr = FCGIInterface.request.params.getProperty("CONTENT_LENGTH");
                    if (contentLengthStr != null && !contentLengthStr.trim().isEmpty()){
                        int contentLength = Integer.parseInt(contentLengthStr);
                        byte[] buffer = new byte[contentLength];
                        int bytesRead = 0;
                        while (bytesRead < contentLength){
                            int result = System.in.read(buffer, bytesRead, contentLength - bytesRead);
                            if (result == -1) break;
                            bytesRead += result;
                        }
                    } else{
                        while (System.in.available() > 0){
                            System.in.read();
                        }
                    }
                }catch(Exception ignored){ }

                String method = FCGIInterface.request.params.getProperty("REQUEST_METHOD");
                if (!"GET".equalsIgnoreCase(method)){
                    sendError(405, "Method Not Allowed", "Метод запрещен. Используйте GET");
                    continue;
                }
                String query = FCGIInterface.request.params.getProperty("QUERY_STRING");
                Double x = null, y = null, r = null;
                
                if (query != null && !query.isEmpty()) {
                    String[] pairs = query.split("&");
                    for (String pair : pairs) {
                        String[] kv = pair.split("=");
                        if (kv.length == 2) {
                            String val = kv[1].replace(",",".");
                            if (kv[0].equals("x")) x = Double.parseDouble(val);
                            if (kv[0].equals("y")) y = Double.parseDouble(val);
                            if (kv[0].equals("r")) r = Double.parseDouble(val);
                        }
                    }
                }
                
                if (x == null || y == null || r == null){
                    throw new IllegalArgumentException("X, Y, R обязательны для заполнения!");
                }
                if (y < -5 || y > 5){
                    throw new IllegalArgumentException("Y не в нужном диапазоне");
                }
                List<Double> validX = Arrays.asList(-2.0, -1.5, -1.0, -0.5, 0.0, 0.5, 1.0, 1.5, 2.0);
                if (!validX.contains(x)){
                    throw new IllegalArgumentException("X не в нужном диапазоне");
                }
                List<Double> validR = Arrays.asList(1.0, 1.5, 2.0, 2.5, 3.0);
                if (!validR.contains(r)){
                    throw new IllegalArgumentException("R не в нужном диапазоне");
                }

                boolean isHit = checkHit(x, y, r);
                long endTime = System.nanoTime();
                double execTime = (endTime - startTime) / 1_000_000.0;
                String currentTime = LocalDateTime.now().format(timeFormatter);

                String jsonResponse = String.format(Locale.US,
                    "{\"x\": %.2f, \"y\": %.2f, \"r\": %.2f, \"hit\": %b, \"currentTime\": \"%s\", \"executionTime\": \"%.3f ms\"}",
                    x, y, r, isHit, currentTime, execTime
                );

                sendResponse(200, "OK", jsonResponse);
            } catch (IllegalArgumentException e) {
                sendError(400, "Bad Request", e.getMessage());
            } catch (Exception e) {
                sendError(500, "Internal Server Error", "Внутренняя ошибка сервера: " + e.toString());
            }
    }
}}