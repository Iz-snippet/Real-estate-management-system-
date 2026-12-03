import com.sun.net.httpserver.*;
import java.io.*;
import java.net.InetSocketAddress;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;

public class RealEstateServer {

    private static final String DATA_FILE = "real_estate_data.ser";

    static class Property implements Serializable {
        int id;
        String title, type, location, status;
        double price, areaSqft;

        Property(int id, String title, String type, String location, double price, double areaSqft, String status) {
            this.id = id; this.title = title; this.type = type;
            this.location = location; this.price = price; this.areaSqft = areaSqft; this.status = status;
        }
    }

    static class Buyer implements Serializable {
        int id;
        String name, phone, email, preferredLocation;
        double budget;

        Buyer(int id, String name, String phone, String email, double budget, String preferredLocation) {
            this.id = id; this.name = name; this.phone = phone;
            this.email = email; this.budget = budget; this.preferredLocation = preferredLocation;
        }
    }

    static class Appointment implements Serializable {
        int id, propertyId, buyerId;
        String date, time, notes, status;

        Appointment(int id, int propertyId, int buyerId, String date, String time, String notes, String status) {
            this.id = id; this.propertyId = propertyId; this.buyerId = buyerId;
            this.date = date; this.time = time; this.notes = notes; this.status = status;
        }
    }

    static class Database implements Serializable {
        List<Property> properties = new ArrayList<>();
        List<Buyer> buyers = new ArrayList<>();
        List<Appointment> appointments = new ArrayList<>();
        int nextPropertyId = 1, nextBuyerId = 1, nextAppointmentId = 1;
    }

    private static Database db;

    public static void main(String[] args) throws IOException {
        db = loadData();
        HttpServer server = HttpServer.create(new InetSocketAddress(8080), 0);

        // Serve index.html
        server.createContext("/", ex -> {
            byte[] html = Files.readAllBytes(Path.of("index.html"));
            ex.getResponseHeaders().set("Content-Type", "text/html; charset=UTF-8");
            ex.sendResponseHeaders(200, html.length);
            ex.getResponseBody().write(html);
            ex.close();
        });

        // Get all data as JSON
        server.createContext("/api/data", ex -> sendJson(ex, buildJson()));

        // Add Property
        server.createContext("/api/properties/add", ex -> {
            Map<String, String> f = parseForm(ex);
            db.properties.add(new Property(
                db.nextPropertyId++, f.get("title"), f.get("type"), f.get("location"),
                Double.parseDouble(f.get("price")), Double.parseDouble(f.get("area")), "Available"
            ));
            saveData();
            sendJson(ex, "{\"ok\":true}");
        });

        // Update Property Status
        server.createContext("/api/properties/status", ex -> {
            Map<String, String> f = parseForm(ex);
            int id = Integer.parseInt(f.get("id"));
            db.properties.stream().filter(p -> p.id == id).findFirst()
                .ifPresent(p -> p.status = f.get("status"));
            saveData();
            sendJson(ex, "{\"ok\":true}");
        });

        // Delete Property
        server.createContext("/api/properties/delete", ex -> {
            Map<String, String> f = parseForm(ex);
            int id = Integer.parseInt(f.get("id"));
            db.properties.removeIf(p -> p.id == id);
            saveData();
            sendJson(ex, "{\"ok\":true}");
        });

        // Add Buyer
        server.createContext("/api/buyers/add", ex -> {
            Map<String, String> f = parseForm(ex);
            db.buyers.add(new Buyer(
                db.nextBuyerId++, f.get("name"), f.get("phone"), f.get("email"),
                Double.parseDouble(f.get("budget")), f.get("location")
            ));
            saveData();
            sendJson(ex, "{\"ok\":true}");
        });

        // Schedule Appointment
        server.createContext("/api/appointments/add", ex -> {
            Map<String, String> f = parseForm(ex);
            db.appointments.add(new Appointment(
                db.nextAppointmentId++, Integer.parseInt(f.get("propertyId")),
                Integer.parseInt(f.get("buyerId")), f.get("date"), f.get("time"),
                f.getOrDefault("notes", ""), "Scheduled"
            ));
            saveData();
            sendJson(ex, "{\"ok\":true}");
        });

        // Update Appointment Status
        server.createContext("/api/appointments/status", ex -> {
            Map<String, String> f = parseForm(ex);
            int id = Integer.parseInt(f.get("id"));
            db.appointments.stream().filter(a -> a.id == id).findFirst()
                .ifPresent(a -> a.status = f.get("status"));
            saveData();
            sendJson(ex, "{\"ok\":true}");
        });

        server.start();
        System.out.println("Server running! Open http://localhost:8080 in your browser.");
    }

    // -------------------- HELPERS --------------------

    private static Database loadData() {
        File file = new File(DATA_FILE);
        if (file.exists()) {
            try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(file))) {
                return (Database) ois.readObject();
            } catch (Exception ignored) {}
        }
        Database fresh = new Database();
        fresh.properties.add(new Property(fresh.nextPropertyId++, "3BHK Lakeview Apartment", "Apartment",
                "Salt Lake, Kolkata", 8500000, 1450, "Available"));
        fresh.properties.add(new Property(fresh.nextPropertyId++, "Modern Duplex Villa", "Villa",
                "New Town, Kolkata", 16500000, 2600, "Available"));
        fresh.properties.add(new Property(fresh.nextPropertyId++, "2BHK Metro-View Flat", "Apartment",
                "Dum Dum, Kolkata", 4800000, 980, "Available"));
        fresh.properties.add(new Property(fresh.nextPropertyId++, "Luxury Sky Penthouse", "Penthouse",
                "Park Street, Kolkata", 32000000, 3400, "Available"));
        fresh.properties.add(new Property(fresh.nextPropertyId++, "Heritage Independent House", "House",
                "Ballygunge, Kolkata", 24000000, 2850, "Sold"));
        fresh.properties.add(new Property(fresh.nextPropertyId++, "IT Hub Office Space", "Commercial",
                "Sector V, Salt Lake", 12500000, 1800, "Rented"));
        fresh.properties.add(new Property(fresh.nextPropertyId++, "Gated Community 4BHK", "Apartment",
                "EM Bypass, Kolkata", 19500000, 2250, "Available"));
        fresh.properties.add(new Property(fresh.nextPropertyId++, "Residential Corner Plot", "Plot",
                "Rajarhat, Kolkata", 6200000, 2160, "Available"));
        fresh.properties.add(new Property(fresh.nextPropertyId++, "Cozy Studio Apartment", "Apartment",
                "Gariahat, Kolkata", 3600000, 550, "Rented"));
        fresh.properties.add(new Property(fresh.nextPropertyId++, "Riverside Bungalow", "Villa",
                "Alipore, Kolkata", 45000000, 4200, "Available"));
        fresh.properties.add(new Property(fresh.nextPropertyId++, "Retail Showroom Unit", "Commercial",
                "Camac Street, Kolkata", 28000000, 1600, "Available"));
        fresh.properties.add(new Property(fresh.nextPropertyId++, "3BHK Garden Residency", "Apartment",
                "Tollygunge, Kolkata", 7400000, 1320, "Sold"));
        fresh.buyers.add(new Buyer(fresh.nextBuyerId++, "Aarav Sen", "9876543210",
                "aarav.sen@example.com", 10000000, "Salt Lake"));
        return fresh;
    }

    private static void saveData() {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(DATA_FILE))) {
            oos.writeObject(db);
        } catch (IOException e) {
            System.out.println("Save error: " + e.getMessage());
        }
    }

    private static Map<String, String> parseForm(HttpExchange ex) throws IOException {
        String body = new String(ex.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
        Map<String, String> map = new HashMap<>();
        for (String pair : body.split("&")) {
            String[] kv = pair.split("=", 2);
            if (kv.length == 2) {
                map.put(URLDecoder.decode(kv[0], StandardCharsets.UTF_8),
                        URLDecoder.decode(kv[1], StandardCharsets.UTF_8));
            }
        }
        return map;
    }

    private static void sendJson(HttpExchange ex, String json) throws IOException {
        byte[] bytes = json.getBytes(StandardCharsets.UTF_8);
        ex.getResponseHeaders().set("Content-Type", "application/json; charset=UTF-8");
        ex.sendResponseHeaders(200, bytes.length);
        ex.getResponseBody().write(bytes);
        ex.close();
    }

    private static String esc(String s) {
        return s == null ? "" : s.replace("\\", "\\\\").replace("\"", "\\\"");
    }

    private static String buildJson() {
        StringBuilder sb = new StringBuilder("{\"properties\":[");
        for (int i = 0; i < db.properties.size(); i++) {
            Property p = db.properties.get(i);
            if (i > 0) sb.append(",");
            sb.append(String.format(Locale.US,
                "{\"id\":%d,\"title\":\"%s\",\"type\":\"%s\",\"location\":\"%s\",\"price\":%.0f,\"area\":%.0f,\"status\":\"%s\"}",
                p.id, esc(p.title), esc(p.type), esc(p.location), p.price, p.areaSqft, esc(p.status)));
        }
        sb.append("],\"buyers\":[");
        for (int i = 0; i < db.buyers.size(); i++) {
            Buyer b = db.buyers.get(i);
            if (i > 0) sb.append(",");
            sb.append(String.format(Locale.US,
                "{\"id\":%d,\"name\":\"%s\",\"phone\":\"%s\",\"email\":\"%s\",\"budget\":%.0f,\"location\":\"%s\"}",
                b.id, esc(b.name), esc(b.phone), esc(b.email), b.budget, esc(b.preferredLocation)));
        }
        sb.append("],\"appointments\":[");
        for (int i = 0; i < db.appointments.size(); i++) {
            Appointment a = db.appointments.get(i);
            if (i > 0) sb.append(",");
            sb.append(String.format(Locale.US,
                "{\"id\":%d,\"propertyId\":%d,\"buyerId\":%d,\"date\":\"%s\",\"time\":\"%s\",\"notes\":\"%s\",\"status\":\"%s\"}",
                a.id, a.propertyId, a.buyerId, esc(a.date), esc(a.time), esc(a.notes), esc(a.status)));
        }
        return sb.append("]}").toString();
    }
}