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
