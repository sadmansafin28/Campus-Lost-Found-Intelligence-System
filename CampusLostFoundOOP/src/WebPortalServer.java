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
