package gym.server;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import gym.dao.MemberDAO;
import gym.dao.TrainerDAO;
import gym.exception.GymException;
import gym.model.Member;
import gym.model.Trainer;
import gym.service.BackupService;

import java.io.IOException;
import java.io.OutputStream;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class GymHandler implements HttpHandler {

    private final MemberDAO memberDAO = new MemberDAO();
    private final TrainerDAO trainerDAO = new TrainerDAO();

    @Override
    public void handle(HttpExchange exchange) throws IOException {
        addCorsHeaders(exchange);

        if ("OPTIONS".equalsIgnoreCase(exchange.getRequestMethod())) {
            exchange.sendResponseHeaders(204, -1);
            exchange.close();
            return;
        }

        String path = exchange.getRequestURI().getPath();
        String method = exchange.getRequestMethod();

        try {
            if ("/api/members".equals(path) && "GET".equals(method)) {
                sendJson(exchange, 200, membersToJson(memberDAO.getAllMembers()));
            } else if ("/api/members".equals(path) && "POST".equals(method)) {
                Map<String, String> data = readForm(exchange);
                memberDAO.addMember(value(data, "name"), value(data, "phone"),
                        data.getOrDefault("plan", "Monthly"));
                sendMessage(exchange, 201, "Member added successfully.");
            } else if (path.startsWith("/api/members/") && "PUT".equals(method)) {
                int id = readId(path);
                Map<String, String> data = readForm(exchange);
                memberDAO.updateMember(id, value(data, "name"), value(data, "phone"),
                        data.getOrDefault("plan", "Monthly"));
                sendMessage(exchange, 200, "Member updated successfully.");
            } else if (path.startsWith("/api/members/") && "DELETE".equals(method)) {
                memberDAO.deleteMember(readId(path));
                sendMessage(exchange, 200, "Member deleted successfully.");
            } else if ("/api/trainers".equals(path) && "GET".equals(method)) {
                sendJson(exchange, 200, trainersToJson(trainerDAO.getAllTrainers()));
            } else if ("/api/trainers".equals(path) && "POST".equals(method)) {
                Map<String, String> data = readForm(exchange);
                trainerDAO.addTrainer(value(data, "name"), value(data, "phone"),
                        value(data, "speciality"));
                sendMessage(exchange, 201, "Trainer added successfully.");
            } else if (path.startsWith("/api/trainers/") && "PUT".equals(method)) {
                int id = readId(path);
                Map<String, String> data = readForm(exchange);
                trainerDAO.updateTrainer(id, value(data, "name"), value(data, "phone"),
                        value(data, "speciality"));
                sendMessage(exchange, 200, "Trainer updated successfully.");
            } else if (path.startsWith("/api/trainers/") && "DELETE".equals(method)) {
                trainerDAO.deleteTrainer(readId(path));
                sendMessage(exchange, 200, "Trainer deleted successfully.");
            } else if ("/api/backup".equals(path) && "POST".equals(method)) {
                new BackupService().start();
                sendMessage(exchange, 202, "Member backup started. Check the project folder.");
            } else {
                sendMessage(exchange, 404, "Requested API endpoint was not found.");
            }
        } catch (GymException e) {
            sendMessage(exchange, 400, e.getMessage());
        } catch (NumberFormatException e) {
            sendMessage(exchange, 400, "Please provide a valid record ID.");
        } catch (SQLException e) {
            e.printStackTrace();
            sendMessage(exchange, 500, "Database error. Check the MySQL service and database tables.");
        } catch (Exception e) {
            e.printStackTrace();
            sendMessage(exchange, 500, "Something went wrong while processing the request.");
        } finally {
            exchange.close();
        }
    }

    private int readId(String path) {
        int id = Integer.parseInt(path.substring(path.lastIndexOf('/') + 1));
        if (id <= 0) {
            throw new NumberFormatException("ID must be positive.");
        }
        return id;
    }

    private Map<String, String> readForm(HttpExchange exchange) throws IOException {
        String body = new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
        Map<String, String> values = new HashMap<>();

        if (body.isBlank()) {
            return values;
        }

        for (String part : body.split("&")) {
            String[] pair = part.split("=", 2);
            String key = decode(pair[0]);
            String value = pair.length == 2 ? decode(pair[1]) : "";
            values.put(key, value);
        }
        return values;
    }

    private String decode(String value) {
        return URLDecoder.decode(value, StandardCharsets.UTF_8);
    }

    private String value(Map<String, String> data, String key) {
        return data.getOrDefault(key, "");
    }

    private String membersToJson(List<Member> members) {
        StringBuilder json = new StringBuilder("[");
        for (int i = 0; i < members.size(); i++) {
            Member member = members.get(i);
            if (i > 0) json.append(',');
            json.append("{\"id\":").append(member.getId())
                    .append(",\"name\":\"").append(jsonEscape(member.getName()))
                    .append("\",\"phone\":\"").append(jsonEscape(member.getPhone()))
                    .append("\",\"plan\":\"").append(jsonEscape(member.getPlan()))
                    .append("\"}");
        }
        return json.append(']').toString();
    }

    private String trainersToJson(List<Trainer> trainers) {
        StringBuilder json = new StringBuilder("[");
        for (int i = 0; i < trainers.size(); i++) {
            Trainer trainer = trainers.get(i);
            if (i > 0) json.append(',');
            json.append("{\"id\":").append(trainer.getId())
                    .append(",\"name\":\"").append(jsonEscape(trainer.getName()))
                    .append("\",\"phone\":\"").append(jsonEscape(trainer.getPhone()))
                    .append("\",\"speciality\":\"").append(jsonEscape(trainer.getSpeciality()))
                    .append("\"}");
        }
        return json.append(']').toString();
    }

    private String jsonEscape(String value) {
        if (value == null) return "";

        StringBuilder escaped = new StringBuilder();
        for (char character : value.toCharArray()) {
            switch (character) {
                case '"' -> escaped.append("\\\"");
                case '\\' -> escaped.append("\\\\");
                case '\b' -> escaped.append("\\b");
                case '\f' -> escaped.append("\\f");
                case '\n' -> escaped.append("\\n");
                case '\r' -> escaped.append("\\r");
                case '\t' -> escaped.append("\\t");
                default -> {
                    if (character < 0x20) {
                        escaped.append(String.format("\\u%04x", (int) character));
                    } else {
                        escaped.append(character);
                    }
                }
            }
        }
        return escaped.toString();
    }

    private void sendMessage(HttpExchange exchange, int status, String message) throws IOException {
        sendJson(exchange, status, "{\"message\":\"" + jsonEscape(message) + "\"}");
    }

    private void sendJson(HttpExchange exchange, int status, String body) throws IOException {
        byte[] response = body.getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().set("Content-Type", "application/json; charset=UTF-8");
        exchange.sendResponseHeaders(status, response.length);
        try (OutputStream output = exchange.getResponseBody()) {
            output.write(response);
        }
    }

    private void addCorsHeaders(HttpExchange exchange) {
        exchange.getResponseHeaders().set("Access-Control-Allow-Origin", "*");
        exchange.getResponseHeaders().set("Access-Control-Allow-Methods",
                "GET, POST, PUT, DELETE, OPTIONS");
        exchange.getResponseHeaders().set("Access-Control-Allow-Headers", "Content-Type");
    }
}
