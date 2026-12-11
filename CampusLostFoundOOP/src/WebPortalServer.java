package campuslostfound;

import com.sun.net.httpserver.Headers;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import com.sun.net.httpserver.HttpServer;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.Inet4Address;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.net.NetworkInterface;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Enumeration;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Embedded pure-Java HTTP server providing a responsive Mobile & PC Web App (PWA)
 * backed by the exact same OOP domain managers and exception hierarchy.
 *
 * Allows phones/tablets on the same Wi-Fi and desktop browsers to use the
 * Campus Lost & Found system simultaneously.
 */
public class WebPortalServer {

    public static final int DEFAULT_PORT = 8080;

    private final ReportManager reportManager;
    private final AuthManager authManager;
    private final ClaimManager claimManager;
    private final ActivityLogger activityLogger;
    private final NotificationManager notificationManager;
    private final MatchEngine matchEngine;

    private final Object lock = new Object();
    private final ConcurrentHashMap<String, UserAccount> sessions = new ConcurrentHashMap<String, UserAccount>();

    private final int requestedPort;
    private HttpServer server;
    private ExecutorService executor;
    private boolean running = false;
    public WebPortalServer(ReportManager reportManager, AuthManager authManager,
                           ClaimManager claimManager, ActivityLogger activityLogger,
                           NotificationManager notificationManager, int port) {
        this.reportManager = reportManager != null ? reportManager : new ReportManager();
        this.authManager = authManager != null ? authManager : new AuthManager();
        this.claimManager = claimManager != null ? claimManager : new ClaimManager();
        this.activityLogger = activityLogger != null ? activityLogger : new ActivityLogger();
        this.notificationManager = notificationManager != null
                ? notificationManager
                : new NotificationManager();
        this.matchEngine = new MatchEngine(this.reportManager);
        this.requestedPort = port;
    }

    public static void main(String[] args) {
        int port = DEFAULT_PORT;
        if (args != null && args.length > 0) {
            try {
                port = Integer.parseInt(args[0]);
            } catch (NumberFormatException ignored) {
                port = DEFAULT_PORT;
            }
        }
        WebPortalServer portal = new WebPortalServer(
                new ReportManager(), new AuthManager(), new ClaimManager(),
                new ActivityLogger(), new NotificationManager(), port
        );
        try {
            portal.start();
            System.out.println("Campus Lost & Found Mobile/PC Portal running:");
            for (String url : portal.getAccessUrls()) {
                System.out.println("  -> " + url);
            }
        } catch (DataStorageException ex) {
            System.err.println("Could not start WebPortalServer: " + ex.getMessage());
        }
    }

    public synchronized void start() throws DataStorageException {
        if (running) {
            return;
        }
        try {
            server = HttpServer.create(new InetSocketAddress(requestedPort), 0);
            executor = Executors.newFixedThreadPool(8);
            server.setExecutor(executor);
            registerRoutes(server);
            server.start();
            running = true;
        } catch (IOException ex) {
            throw new DataStorageException("Failed to start Mobile/PC Web Portal on port "
                    + requestedPort + ": " + ex.getMessage(), ex);
        }
    }

    public synchronized void stop() {
        if (server != null) {
            server.stop(0);
            server = null;
        }
        if (executor != null) {
            executor.shutdownNow();
            executor = null;
        }
        running = false;
    }

    public synchronized boolean isRunning() {
        return running;
    }

    public synchronized int getPort() {
        if (server != null) {
            return server.getAddress().getPort();
        }
        return requestedPort;
    }
     /**
     * Returns localhost and active LAN IPv4 URLs for PC and Mobile devices.
     */
    public ArrayList<String> getAccessUrls() {
        ArrayList<String> urls = new ArrayList<String>();
        int p = getPort();
        urls.add("http://localhost:" + p);
        try {
            Enumeration<NetworkInterface> interfaces = NetworkInterface.getNetworkInterfaces();
            while (interfaces != null && interfaces.hasMoreElements()) {
                NetworkInterface ni = interfaces.nextElement();
                if (!ni.isUp() || ni.isLoopback() || ni.isVirtual()) {
                    continue;
                }
                Enumeration<InetAddress> addrs = ni.getInetAddresses();
                while (addrs.hasMoreElements()) {
                    InetAddress addr = addrs.nextElement();
                    if (addr instanceof Inet4Address && !addr.isLoopbackAddress()) {
                        urls.add("http://" + addr.getHostAddress() + ":" + p);
                    }
                }
            }
        } catch (Exception ignored) {
            // Fall back to localhost only
        }
        return urls;
    }

    private void registerRoutes(HttpServer s) {
        s.createContext("/", new StaticHandler("text/html; charset=UTF-8", WebPortalFrontend.INDEX_HTML));
        s.createContext("/manifest.webmanifest", new StaticHandler("application/manifest+json; charset=UTF-8", MANIFEST_JSON));
        s.createContext("/icon.svg", new StaticHandler("image/svg+xml; charset=UTF-8", ICON_SVG));
        s.createContext("/api/login", new JsonHandler(new RouteAction() {
            @Override
            public void handle(HttpExchange ex, Map<String, String> query, Map<String, String> body) throws CampusSystemException {
                handleLogin(ex, body);
            }
        }));
        s.createContext("/api/register", new JsonHandler(new RouteAction() {
            @Override
            public void handle(HttpExchange ex, Map<String, String> query, Map<String, String> body) throws CampusSystemException {
                handleRegister(ex, body);
            }
        }));
        s.createContext("/api/logout", new JsonHandler(new RouteAction() {
            @Override
            public void handle(HttpExchange ex, Map<String, String> query, Map<String, String> body) {
                handleLogout(ex);
            }
        }));
        s.createContext("/api/dashboard", new JsonHandler(new RouteAction() {
            @Override
            public void handle(HttpExchange ex, Map<String, String> query, Map<String, String> body) throws CampusSystemException {
                handleDashboard(ex);
            }
        }));
        s.createContext("/api/reports", new JsonHandler(new RouteAction() {
            @Override
            public void handle(HttpExchange ex, Map<String, String> query, Map<String, String> body) throws CampusSystemException {
                handleReports(ex, query, body);
            }
        }));
        s.createContext("/api/reports/resolve", new JsonHandler(new RouteAction() {
            @Override
            public void handle(HttpExchange ex, Map<String, String> query, Map<String, String> body) throws CampusSystemException {
                handleResolveReport(ex, body);
            }
        }));
        s.createContext("/api/reports/delete", new JsonHandler(new RouteAction() {
            @Override
            public void handle(HttpExchange ex, Map<String, String> query, Map<String, String> body) throws CampusSystemException {
                handleDeleteReport(ex, body);
            }
        }));
        s.createContext("/api/matches", new JsonHandler(new RouteAction() {
            @Override
            public void handle(HttpExchange ex, Map<String, String> query, Map<String, String> body) throws CampusSystemException {
                handleMatches(ex, query);
            }
        }));
        s.createContext("/api/claims", new JsonHandler(new RouteAction() {
            @Override
            public void handle(HttpExchange ex, Map<String, String> query, Map<String, String> body) throws CampusSystemException {
                handleClaims(ex, body);
            }
        }));
        s.createContext("/api/claims/review", new JsonHandler(new RouteAction() {
            @Override
            public void handle(HttpExchange ex, Map<String, String> query, Map<String, String> body) throws CampusSystemException {
                handleReviewClaim(ex, body);
            }
        }));
        s.createContext("/api/notifications", new JsonHandler(new RouteAction() {
            @Override
            public void handle(HttpExchange ex, Map<String, String> query, Map<String, String> body) throws CampusSystemException {
                handleNotifications(ex, body);
            }
        }));
        s.createContext("/api/demo", new JsonHandler(new RouteAction() {
            @Override
            public void handle(HttpExchange ex, Map<String, String> query, Map<String, String> body) throws CampusSystemException {
                handleLoadDemo(ex);
            }
        }));
        s.createContext("/api/export.csv", new HttpHandler() {
            @Override
            public void handle(HttpExchange ex) throws IOException {
                handleExportCsv(ex);
            }
        });
    }
    private UserAccount requireAuth(HttpExchange ex) throws AuthenticationException {
        String token = ex.getRequestHeaders().getFirst("X-Auth-Token");
        if (token == null || token.trim().isEmpty()) {
            throw new AuthenticationException("Missing authentication token. Please sign in.");
        }
        UserAccount user = sessions.get(token.trim());
        if (user == null) {
            throw new AuthenticationException("Session expired. Please sign in again.");
        }
        return user;
    }

    private void handleLogin(HttpExchange ex, Map<String, String> body) throws CampusSystemException {
        if (!"POST".equalsIgnoreCase(ex.getRequestMethod())) {
            throw new InvalidInputException("POST required for login.");
        }
        UserAccount user;
        synchronized (lock) {
            user = authManager.loginChecked(body.get("username"), body.get("password"));
            activityLogger.log(user, "WEB_LOGIN", user.getFullName() + " signed in via Web/Mobile portal.");
        }
        String token = UUID.randomUUID().toString();
        sessions.put(token, user);
        sendJson(ex, 200, "{\"token\":" + q(token) + ",\"user\":" + userToJson(user) + "}");
    }

    private void handleRegister(HttpExchange ex, Map<String, String> body) throws CampusSystemException {
        if (!"POST".equalsIgnoreCase(ex.getRequestMethod())) {
            throw new InvalidInputException("POST required for registration.");
        }
        StudentUser created;
        synchronized (lock) {
            created = authManager.registerStudentChecked(
                    body.get("fullName"),
                    body.get("studentId"),
                    body.get("department"),
                    body.get("program"),
                    body.get("email"),
                    body.get("username"),
                    body.get("password"),
                    body.get("confirmPassword")
            );
            activityLogger.log(created, "WEB_REGISTER",
                    "Registered student account via Web/Mobile: " + created.getUsername());
        }
        String token = UUID.randomUUID().toString();
        sessions.put(token, created);
        sendJson(ex, 200, "{\"token\":" + q(token) + ",\"user\":" + userToJson(created) + "}");
    }

    private void handleLogout(HttpExchange ex) {
        String token = ex.getRequestHeaders().getFirst("X-Auth-Token");
        if (token != null) {
            UserAccount removed = sessions.remove(token.trim());
            if (removed != null) {
                synchronized (lock) {
                    activityLogger.log(removed, "WEB_LOGOUT", removed.getFullName() + " signed out.");
                }
            }
        }
        sendJsonSafe(ex, 200, "{\"ok\":true}");
    }

    private void handleDashboard(HttpExchange ex) throws CampusSystemException {
        UserAccount user = requireAuth(ex);
        synchronized (lock) {
            StringBuilder catJson = new StringBuilder("[");
            LinkedHashMap<String, int[]> cats = reportManager.getCategoryLostFoundCounts();
            boolean first = true;
            for (Map.Entry<String, int[]> entry : cats.entrySet()) {
                int lost = entry.getValue()[0];
                int found = entry.getValue()[1];
                if (lost + found == 0) {
                    continue;
                }
                if (!first) {
                    catJson.append(',');
                }
                first = false;
                catJson.append("{\"category\":").append(q(entry.getKey()))
                        .append(",\"lost\":").append(lost)
                        .append(",\"found\":").append(found).append("}");
            }
            catJson.append("]");

            StringBuilder actJson = new StringBuilder("[");
            ArrayList<ActivityLogEntry> recent = activityLogger.getRecentEntries(6);
            for (int i = 0; i < recent.size(); i++) {
                if (i > 0) {
                    actJson.append(',');
                }
                ActivityLogEntry a = recent.get(i);
                actJson.append("{\"time\":").append(q(a.getTimestamp()))
                        .append(",\"actor\":").append(q(a.getActorUsername()))
                        .append(",\"action\":").append(q(a.getActionType()))
                        .append(",\"summary\":").append(q(a.getSummary())).append("}");
            }
            actJson.append("]");

            String json = "{"
                    + "\"total\":" + reportManager.getTotalReportsCount() + ","
                    + "\"lost\":" + reportManager.getLostReportsCount() + ","
                    + "\"found\":" + reportManager.getFoundReportsCount() + ","
                    + "\"resolved\":" + reportManager.getResolvedReportsCount() + ","
                    + "\"pendingClaims\":" + claimManager.getPendingClaimsCountForUser(user) + ","
                    + "\"unreadAlerts\":" + notificationManager.getUnreadCountForUser(user) + ","
                    + "\"categories\":" + catJson.toString() + ","
                    + "\"recentActivity\":" + actJson.toString()
                    + "}";
            sendJson(ex, 200, json);
        }
    }

    private void handleReports(HttpExchange ex, Map<String, String> query, Map<String, String> body)
            throws CampusSystemException {
        UserAccount user = requireAuth(ex);
        if ("GET".equalsIgnoreCase(ex.getRequestMethod())) {
            synchronized (lock) {
                ArrayList<ItemReport> list = reportManager.searchReports(
                        query.get("q"),
                        query.get("category"),
                        query.get("filter"),
                        user.getUniversityId()
                );
                StringBuilder sb = new StringBuilder("{\"reports\":[");
                for (int i = 0; i < list.size(); i++) {
                    if (i > 0) {
                        sb.append(',');
                    }
                    sb.append(reportToJson(list.get(i), user));
                }
                sb.append("]}");
                sendJson(ex, 200, sb.toString());
            }
            return;
        }
        if ("POST".equalsIgnoreCase(ex.getRequestMethod())) {
            String type = safeStr(body.get("type"), "LOST").toUpperCase();
            boolean isLost = !"FOUND".equalsIgnoreCase(type);
            String studentName = safeStr(body.get("reporterName"), user.getFullName());
            String studentId = safeStr(body.get("studentId"), user.getUniversityId());
            String contact = safeStr(body.get("contactInfo"), user.getEmail());
            String itemName = body.get("itemName");
            String category = safeStr(body.get("category"), "Other");
            String location = body.get("location");
            String date = safeStr(body.get("reportDate"), LocalDate.now().toString());
            String description = body.get("description");
            String extra = body.get("extraInfo");

            synchronized (lock) {
                String reportId = reportManager.generateUniqueReportId(isLost ? "LOST" : "FOUND");
                ItemReport report = isLost
                        ? new LostItem(reportId, studentName, studentId, contact, itemName,
                        category, description, location, date, ItemReport.STATUS_ACTIVE, extra)
                        : new FoundItem(reportId, studentName, studentId, contact, itemName,
                        category, description, location, date, ItemReport.STATUS_ACTIVE, extra);
                reportManager.addReportChecked(report);
                activityLogger.log(user, isLost ? "WEB_SUBMIT_LOST" : "WEB_SUBMIT_FOUND",
                        "Submitted " + reportId + " (" + report.getItemName() + ") via Web/Mobile.");
                ArrayList<MatchResult> matches = matchEngine.findMatches(report, reportManager.getAllReports());
                notificationManager.notifyMatchCandidates(report, matches, authManager);

                sendJson(ex, 200, "{\"report\":" + reportToJson(report, user)
                        + ",\"matchCount\":" + matches.size() + "}");
            }
            return;
        }

        throw new InvalidInputException("Unsupported HTTP method for /api/reports.");
    }
