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

    private void handleResolveReport(HttpExchange ex, Map<String, String> body) throws CampusSystemException {
        if (!"POST".equalsIgnoreCase(ex.getRequestMethod())) {
            throw new InvalidInputException("POST required.");
        }
        UserAccount user = requireAuth(ex);
        String reportId = body.get("reportId");
        synchronized (lock) {
            ItemReport report = reportManager.findReportById(reportId);
            if (report == null) {
                throw new InvalidInputException("Report not found: " + reportId);
            }
            if (!user.canManageReport(report)) {
                throw new AuthenticationException("You can only resolve your own reports. Use Submit Claim instead.");
            }
            reportManager.updateStatusChecked(reportId, ItemReport.STATUS_RESOLVED);
            activityLogger.log(user, "WEB_RESOLVE", "Marked " + reportId + " as Resolved via Web/Mobile.");
        }
        sendJson(ex, 200, "{\"ok\":true}");
    }

    private void handleDeleteReport(HttpExchange ex, Map<String, String> body) throws CampusSystemException {
        if (!"POST".equalsIgnoreCase(ex.getRequestMethod())) {
            throw new InvalidInputException("POST required.");
        }
        UserAccount user = requireAuth(ex);
        String reportId = body.get("reportId");
        synchronized (lock) {
            ItemReport report = reportManager.findReportById(reportId);
            if (report == null) {
                throw new InvalidInputException("Report not found: " + reportId);
            }
            if (!user.canManageReport(report)) {
                throw new AuthenticationException("Only Staff/Admin or report owner can delete this report.");
            }
            reportManager.deleteReportChecked(reportId);
            activityLogger.log(user, "WEB_DELETE", "Deleted " + reportId + " via Web/Mobile.");
        }
        sendJson(ex, 200, "{\"ok\":true}");
    }

    private void handleMatches(HttpExchange ex, Map<String, String> query) throws CampusSystemException {
        requireAuth(ex);
        String targetId = query.get("reportId");
        synchronized (lock) {
            ArrayList<MatchResult> matches;
            if (targetId != null && !targetId.trim().isEmpty()) {
                ItemReport target = reportManager.findReportById(targetId);
                matches = (target == null)
                        ? new ArrayList<MatchResult>()
                        : matchEngine.findMatches(target, reportManager.getAllReports());
            } else {
                matches = matchEngine.findAllMatches(reportManager.getAllReports());
            }
            StringBuilder sb = new StringBuilder("{\"matches\":[");
            for (int i = 0; i < matches.size(); i++) {
                if (i > 0) {
                    sb.append(',');
                }
                sb.append(matchToJson(matches.get(i)));
            }
            sb.append("]}");
            sendJson(ex, 200, sb.toString());
        }
    }

    private void handleClaims(HttpExchange ex, Map<String, String> body) throws CampusSystemException {
        UserAccount user = requireAuth(ex);
        if ("GET".equalsIgnoreCase(ex.getRequestMethod())) {
            synchronized (lock) {
                ArrayList<ClaimRequest> list = claimManager.getClaimsForUser(user);
                StringBuilder sb = new StringBuilder("{\"claims\":[");
                for (int i = 0; i < list.size(); i++) {
                    if (i > 0) {
                        sb.append(',');
                    }
                    sb.append(claimToJson(list.get(i)));
                }
                sb.append("]}");
                sendJson(ex, 200, sb.toString());
            }
            return;
        }
        if ("POST".equalsIgnoreCase(ex.getRequestMethod())) {
            String reportId = body.get("reportId");
            String contact = body.get("contactInfo");
            String proof = body.get("proofDetails");
            synchronized (lock) {
                ItemReport target = reportManager.findReportById(reportId);
                if (target == null) {
                    throw new InvalidInputException("Report not found: " + reportId);
                }
                ClaimRequest created = claimManager.submitClaimChecked(target, user, contact, proof);
                activityLogger.log(user, "WEB_CLAIM", "Submitted claim " + created.getClaimId() + " for " + reportId);
                notificationManager.notifyClaimSubmitted(created);
                sendJson(ex, 200, "{\"claim\":" + claimToJson(created) + "}");
            }
            return;
        }
        throw new InvalidInputException("Unsupported HTTP method for /api/claims.");
    }

    private void handleReviewClaim(HttpExchange ex, Map<String, String> body) throws CampusSystemException {
        if (!"POST".equalsIgnoreCase(ex.getRequestMethod())) {
            throw new InvalidInputException("POST required.");
        }
        UserAccount user = requireAuth(ex);
        String claimId = body.get("claimId");
        String action = safeStr(body.get("action"), "");
        String notes = body.get("notes");

        synchronized (lock) {
            if ("WITHDRAW".equalsIgnoreCase(action)) {
                claimManager.withdrawClaimChecked(claimId, user);
                activityLogger.log(user, "WEB_WITHDRAW_CLAIM", "Withdrew claim " + claimId);
            } else if ("APPROVE".equalsIgnoreCase(action)) {
                claimManager.approveClaimChecked(claimId, user, notes, reportManager);
                ClaimRequest updated = claimManager.findClaimById(claimId);
                notificationManager.notifyClaimReviewed(updated);
                activityLogger.log(user, "WEB_APPROVE_CLAIM", "Approved claim " + claimId);
            } else if ("REJECT".equalsIgnoreCase(action)) {
                claimManager.rejectClaimChecked(claimId, user, notes);
                ClaimRequest updated = claimManager.findClaimById(claimId);
                notificationManager.notifyClaimReviewed(updated);
                activityLogger.log(user, "WEB_REJECT_CLAIM", "Rejected claim " + claimId);
            } else {
                throw new InvalidInputException("Invalid claim review action: " + action);
            }
        }
        sendJson(ex, 200, "{\"ok\":true}");
    }

    private void handleNotifications(HttpExchange ex, Map<String, String> body) throws CampusSystemException {
        UserAccount user = requireAuth(ex);
        if ("GET".equalsIgnoreCase(ex.getRequestMethod())) {
            synchronized (lock) {
                ArrayList<NotificationItem> list = notificationManager.getNotificationsForUser(user);
                StringBuilder sb = new StringBuilder("{\"notifications\":[");
                for (int i = 0; i < list.size(); i++) {
                    if (i > 0) {
                        sb.append(',');
                    }
                    NotificationItem n = list.get(i);
                    sb.append("{\"id\":").append(q(n.getNotificationId()))
                            .append(",\"category\":").append(q(n.getCategory()))
                            .append(",\"title\":").append(q(n.getTitle()))
                            .append(",\"message\":").append(q(n.getMessage()))
                            .append(",\"reportId\":").append(q(n.getRelatedReportId()))
                            .append(",\"createdAt\":").append(q(n.getCreatedAt()))
                            .append(",\"read\":").append(n.isRead()).append("}");
                }
                sb.append("]}");
                sendJson(ex, 200, sb.toString());
            }
            return;
        }
        if ("POST".equalsIgnoreCase(ex.getRequestMethod())) {
            synchronized (lock) {
                String id = body.get("id");
                if (id == null || id.trim().isEmpty()) {
                    notificationManager.markAllAsRead(user);
                } else {
                    notificationManager.markAsRead(id);
                }
            }
            sendJson(ex, 200, "{\"ok\":true}");
            return;
        }
        throw new InvalidInputException("Unsupported HTTP method for /api/notifications.");
    }

    private void handleLoadDemo(HttpExchange ex) throws CampusSystemException {
        if (!"POST".equalsIgnoreCase(ex.getRequestMethod())) {
            throw new InvalidInputException("POST required.");
        }
        UserAccount user = requireAuth(ex);
        int added;
        synchronized (lock) {
            added = reportManager.loadSampleDemoData();
            if (added > 0) {
                activityLogger.log(user, "WEB_LOAD_DEMO", "Loaded " + added + " demo reports via Web/Mobile.");
            }
        }
        sendJson(ex, 200, "{\"added\":" + added + "}");
    }

    private void handleExportCsv(HttpExchange ex) throws IOException {
        try {
            String token = parseQueryParams(ex.getRequestURI().getRawQuery()).get("token");
            if (token == null || sessions.get(token) == null) {
                requireAuth(ex);
            }
            StringBuilder csv = new StringBuilder();
            csv.append("Report ID,Type,Item Name,Category,Location,Date,Status,Reporter Name,Student ID,Description\n");
            synchronized (lock) {
                ArrayList<ItemReport> all = reportManager.getAllReports();
                for (int i = 0; i < all.size(); i++) {
                    ItemReport r = all.get(i);
                    csv.append(CsvExporter.escapeCsv(r.getReportId())).append(',')
                            .append(CsvExporter.escapeCsv(r.getTypeLabel())).append(',')
                            .append(CsvExporter.escapeCsv(r.getItemName())).append(',')
                            .append(CsvExporter.escapeCsv(r.getCategory())).append(',')
                            .append(CsvExporter.escapeCsv(r.getLocation())).append(',')
                            .append(CsvExporter.escapeCsv(r.getReportDate())).append(',')
                            .append(CsvExporter.escapeCsv(r.getStatus())).append(',')
                            .append(CsvExporter.escapeCsv(r.getReporterName())).append(',')
                            .append(CsvExporter.escapeCsv(r.getStudentId())).append(',')
                            .append(CsvExporter.escapeCsv(r.getDescription())).append('\n');
                }
            }
            byte[] bytes = csv.toString().getBytes(StandardCharsets.UTF_8);
            Headers h = ex.getResponseHeaders();
            h.set("Content-Type", "text/csv; charset=UTF-8");
            h.set("Content-Disposition", "attachment; filename=\"campus_lost_found_reports.csv\"");
            ex.sendResponseHeaders(200, bytes.length);
            try (OutputStream os = ex.getResponseBody()) {
                os.write(bytes);
            }
        } catch (AuthenticationException authEx) {
            sendJsonSafe(ex, 401, "{\"error\":" + q(authEx.getMessage()) + "}");
        }
    }

    // --- JSON Serialization Helpers ---

    private static String userToJson(UserAccount u) {
        return "{"
                + "\"username\":" + q(u.getUsername()) + ","
                + "\"fullName\":" + q(u.getFullName()) + ","
                + "\"universityId\":" + q(u.getUniversityId()) + ","
                + "\"role\":" + q(u.getRoleLabel()) + ","
                + "\"roleDisplay\":" + q(u.getRoleDisplayName()) + ","
                + "\"hasAdminPrivileges\":" + u.hasAdminPrivileges() + ","
                + "\"department\":" + q(u.getDepartment()) + ","
                + "\"email\":" + q(u.getEmail())
                + "}";
    }

    private static String reportToJson(ItemReport r, UserAccount viewer) {
        String extra = "";
        if (r instanceof LostItem) {
            extra = ((LostItem) r).getOwnerNote();
        } else if (r instanceof FoundItem) {
            extra = ((FoundItem) r).getCustodyLocation();
        }
        return "{"
                + "\"reportId\":" + q(r.getReportId()) + ","
                + "\"type\":" + q(r.getTypeLabel()) + ","
                + "\"itemName\":" + q(r.getItemName()) + ","
                + "\"category\":" + q(r.getCategory()) + ","
                + "\"location\":" + q(r.getLocation()) + ","
                + "\"reportDate\":" + q(r.getReportDate()) + ","
                + "\"status\":" + q(r.getStatus()) + ","
                + "\"reporterName\":" + q(r.getReporterName()) + ","
                + "\"studentId\":" + q(r.getStudentId()) + ","
                + "\"description\":" + q(r.getDescription()) + ","
                + "\"extraInfo\":" + q(extra) + ","
                + "\"canManage\":" + (viewer != null && viewer.canManageReport(r))
                + "}";
    }

    private static String matchToJson(MatchResult mr) {
        return "{"
                + "\"percentage\":" + q(mr.getFormattedPercentage()) + ","
                + "\"score\":" + mr.getMatchPercentage() + ","
                + "\"lostId\":" + q(mr.getLostReport().getReportId()) + ","
                + "\"lostItem\":" + q(mr.getLostReport().getItemName()) + ","
                + "\"lostLocation\":" + q(mr.getLostReport().getLocation()) + ","
                + "\"foundId\":" + q(mr.getFoundReport().getReportId()) + ","
                + "\"foundItem\":" + q(mr.getFoundReport().getItemName()) + ","
                + "\"foundLocation\":" + q(mr.getFoundReport().getLocation()) + ","
                + "\"category\":" + q(mr.getLostReport().getCategory()) + ","
                + "\"breakdown\":" + q(mr.getScoreBreakdown())
                + "}";
    }

    private static String claimToJson(ClaimRequest c) {
        return "{"
                + "\"claimId\":" + q(c.getClaimId()) + ","
                + "\"reportId\":" + q(c.getReportId()) + ","
                + "\"itemName\":" + q(c.getItemName()) + ","
                + "\"reportType\":" + q(c.getReportType()) + ","
                + "\"claimantName\":" + q(c.getClaimantName()) + ","
                + "\"claimantStudentId\":" + q(c.getClaimantStudentId()) + ","
                + "\"proofDetails\":" + q(c.getProofDetails()) + ","
                + "\"submittedAt\":" + q(c.getSubmittedDateTime()) + ","
                + "\"status\":" + q(c.getStatus()) + ","
                + "\"reviewedBy\":" + q(c.getReviewedBy()) + ","
                + "\"reviewNotes\":" + q(c.getReviewNotes())
                + "}";
    }

     private static String q(String s) {
        if (s == null) {
            return "\"\"";
        }
        StringBuilder sb = new StringBuilder("\"");
        for (int i = 0; i < s.length(); i++) {
            char ch = s.charAt(i);
            switch (ch) {
                case '"': sb.append("\\\""); break;
                case '\\': sb.append("\\\\"); break;
                case '\b': sb.append("\\b"); break;
                case '\f': sb.append("\\f"); break;
                case '\n': sb.append("\\n"); break;
                case '\r': sb.append("\\r"); break;
                case '\t': sb.append("\\t"); break;
                default:
                    if (ch < 0x20) {
                        sb.append(String.format("\\u%04x", (int) ch));
                    } else {
                        sb.append(ch);
                    }
            }
        }
        sb.append('"');
        return sb.toString();
    }

    private static String safeStr(String val, String fallback) {
        return (val == null || val.trim().isEmpty()) ? fallback : val.trim();
    }

    // --- Lightweight Request Parsing & Error Mapping ---

    private interface RouteAction {
        void handle(HttpExchange ex, Map<String, String> query, Map<String, String> body) throws CampusSystemException;
    }

    private class JsonHandler implements HttpHandler {
        private final RouteAction action;

        JsonHandler(RouteAction action) {
            this.action = action;
        }

         @Override
        public void handle(HttpExchange ex) {
            try {
                if ("OPTIONS".equalsIgnoreCase(ex.getRequestMethod())) {
                    sendJson(ex, 200, "{\"ok\":true}");
                    return;
                }
                Map<String, String> query = parseQueryParams(ex.getRequestURI().getRawQuery());
                Map<String, String> body = parseFlatJsonObject(readBody(ex));
                action.handle(ex, query, body);
            } catch (InvalidInputException inv) {
                sendJsonSafe(ex, 400, "{\"error\":" + q(inv.getMessage()) + ",\"code\":" + q(inv.getErrorCode()) + "}");
            } catch (AuthenticationException auth) {
                sendJsonSafe(ex, 401, "{\"error\":" + q(auth.getMessage()) + ",\"code\":" + q(auth.getErrorCode()) + "}");
            } catch (DuplicateRecordException dup) {
                sendJsonSafe(ex, 409, "{\"error\":" + q(dup.getMessage()) + ",\"code\":" + q(dup.getErrorCode()) + "}");
            } catch (DataStorageException stor) {
                sendJsonSafe(ex, 500, "{\"error\":" + q(stor.getMessage()) + ",\"code\":" + q(stor.getErrorCode()) + "}");
            } catch (Exception unexpected) {
                sendJsonSafe(ex, 500, "{\"error\":" + q("Server error: " + unexpected.getMessage()) + "}");
            }
        }
    }

    private static class StaticHandler implements HttpHandler {
        private final String contentType;
        private final byte[] bytes;

        StaticHandler(String contentType, String content) {
            this.contentType = contentType;
            this.bytes = content.getBytes(StandardCharsets.UTF_8);
        }

        @Override
        public void handle(HttpExchange ex) throws IOException {
            ex.getResponseHeaders().set("Content-Type", contentType);
            ex.sendResponseHeaders(200, bytes.length);
            try (OutputStream os = ex.getResponseBody()) {
                os.write(bytes);
            }
        }
    }

    private static void sendJson(HttpExchange ex, int status, String json) throws DataStorageException {
        try {
            byte[] bytes = json.getBytes(StandardCharsets.UTF_8);
            Headers h = ex.getResponseHeaders();
            h.set("Content-Type", "application/json; charset=UTF-8");
            h.set("Cache-Control", "no-store");
            ex.sendResponseHeaders(status, bytes.length);
            try (OutputStream os = ex.getResponseBody()) {
                os.write(bytes);
            }
        } catch (IOException ioEx) {
            throw new DataStorageException("Failed to send HTTP response: " + ioEx.getMessage(), ioEx);
        }
    }

   private static void sendJsonSafe(HttpExchange ex, int status, String json) {
        try {
            sendJson(ex, status, json);
        } catch (DataStorageException ignored) {
            // Client already disconnected
        }
    }

    private static String readBody(HttpExchange ex) throws IOException {
        try (InputStream in = ex.getRequestBody();
             ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            byte[] buf = new byte[4096];
            int read;
            while ((read = in.read(buf)) != -1) {
                out.write(buf, 0, read);
                if (out.size() > 1024 * 512) {
                    break;
                }
            }
            return new String(out.toByteArray(), StandardCharsets.UTF_8);
        }
    }

    private static Map<String, String> parseQueryParams(String rawQuery) {
        Map<String, String> map = new HashMap<String, String>();
        if (rawQuery == null || rawQuery.trim().isEmpty()) {
            return map;
        }
        String[] pairs = rawQuery.split("&");
        for (int i = 0; i < pairs.length; i++) {
            String pair = pairs[i];
            int idx = pair.indexOf('=');
            try {
                if (idx > 0) {
                    String k = URLDecoder.decode(pair.substring(0, idx), "UTF-8");
                    String v = URLDecoder.decode(pair.substring(idx + 1), "UTF-8");
                    map.put(k, v);
                }
            } catch (Exception ignored) {
                // Skip malformed param
            }
        }
        return map;
    }
 String s = json.trim();
        if (s.length() < 2 || s.charAt(0) != '{') {
            return map;
        }
        int i = 1;
        int n = s.length();
        while (i < n) {
            while (i < n && (Character.isWhitespace(s.charAt(i)) || s.charAt(i) == ',')) {
                i++;
            }
            if (i >= n || s.charAt(i) == '}') {
                break;
            }
            if (s.charAt(i) != '"') {
                i++;
                continue;
            }
            int[] nextIdx = new int[1];
            String key = readJsonString(s, i, nextIdx);
            i = nextIdx[0];
            while (i < n && (Character.isWhitespace(s.charAt(i)) || s.charAt(i) == ':')) {
                i++;
            }
            if (i >= n) {
                break;
            }
            if (s.charAt(i) == '"') {
                String val = readJsonString(s, i, nextIdx);
                i = nextIdx[0];
                map.put(/**
     * Parses a flat JSON object {"key":"value", ...} safely without external JSON libraries.
     */
    static Map<String, String> parseFlatJsonObject(String json) {
        Map<String, String> map = new HashMap<String, String>();
        if (json == null) {
            return map;
        }key, val);
            } else {
                int start = i;
                while (i < n && s.charAt(i) != ',' && s.charAt(i) != '}') {
                    i++;
                }
                String rawVal = s.substring(start, i).trim();
                if (!"null".equals(rawVal)) {
                    map.put(key, rawVal);
                }
            }
        }
        return map;
    }
private static String readJsonString(String s, int quoteStart, int[] outNextIndex) {
        StringBuilder sb = new StringBuilder();
        int i = quoteStart + 1;
        int n = s.length();
        while (i < n) {
            char c = s.charAt(i);
            if (c == '"') {
                outNextIndex[0] = i + 1;
                return sb.toString();
            }
            if (c == '\\' && i + 1 < n) {
                char esc = s.charAt(i + 1);
                switch (esc) {
                    case '"': sb.append('"'); break;
                    case '\\': sb.append('\\'); break;
                    case '/': sb.append('/'); break;
                    case 'n': sb.append('\n'); break;
                    case 'r': sb.append('\r'); break;
                    case 't': sb.append('\t'); break;
                    default: sb.append(esc);
                }
                i += 2;
            } else {
                sb.append(c);
                i++;
            }
        }
        outNextIndex[0] = n;
        return sb.toString();
    }
 private static final String MANIFEST_JSON = "{\n"
            + "  \"name\": \"Campus Lost & Found Intelligent System\",\n"
            + "  \"short_name\": \"CampusL&F\",\n"
            + "  \"start_url\": \"/\",\n"
            + "  \"display\": \"standalone\",\n"
            + "  \"background_color\": \"#F3F6FB\",\n"
            + "  \"theme_color\": \"#0F172A\",\n"
            + "  \"icons\": [\n"
            + "    {\"src\": \"/icon.svg\", \"sizes\": \"any\", \"type\": \"image/svg+xml\"}\n"
            + "  ]\n"
            + "}";
  private static final String MANIFEST_JSON = "{\n"
            + "  \"name\": \"Campus Lost & Found Intelligent System\",\n"
            + "  \"short_name\": \"CampusL&F\",\n"
            + "  \"start_url\": \"/\",\n"
            + "  \"display\": \"standalone\",\n"
            + "  \"background_color\": \"#F3F6FB\",\n"
            + "  \"theme_color\": \"#0F172A\",\n"
            + "  \"icons\": [\n"
            + "    {\"src\": \"/icon.svg\", \"sizes\": \"any\", \"type\": \"image/svg+xml\"}\n"
            + "  ]\n"
            + "}";

   6.6 44.6Z' fill='#A855F7'/>"
            + "<circle cx='64' cy='52' r='4.5' fill='#A855F7'/>"
            + "</svg>"; private static final String ICON_SVG = "<svg xmlns='http://www.w3.org/2000/svg' viewBox='0 0 128 128'>"
            + "<defs><linearGradient id='g' x1='0' y1='0' x2='1' y2='1'>"
            + "<stop offset='0%' stop-color='#22143A'/><stop offset='100%' stop-color='#08050E'/>"
            + "</linearGradient></defs>"
            + "<rect width='128' height='128' rx='30' fill='url(#g)'/>"
            + "<rect x='1' y='1' width='126' height='126' rx='29' fill='none' stroke='#FFFFFF' stroke-opacity='.09' stroke-width='2'/>"
            + "<circle cx='64' cy='52' r='30' fill='#FFFFFF'/>"
            + "<path d='M64 110C56 98 40 78 36 62H92C88 78 72 98 64 110Z' fill='#FFFFFF'/>"
            + "<path d='M79 52A15 15 0 1 1 69.13 37.9' fill='none' stroke='#A855F7' stroke-width='6.5' stroke-linecap='round'/>"
            + "<path d='M78.5 41.5L71.3 31L6
}

