package campuslostfound;

import java.awt.Component;
import java.awt.Container;
import java.awt.GraphicsEnvironment;
import java.awt.Window;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.image.BufferedImage;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.lang.reflect.Modifier;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import javax.imageio.ImageIO;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import javax.swing.Timer;

/**
 * Comprehensive verification suite covering OOP structure, authentication,
 * validation, searching, rule-based matching, claim workflows, audit logging,
 * CSV export, serialization persistence, error handling, and live Swing GUI flows.
 */
public class SystemTestRunner {

    private static int passed = 0;
    private static int failed = 0;

    public static void main(String[] args) throws Exception {
        String tempDir = System.getProperty("java.io.tmpdir");
        File testDat = new File(tempDir, "test_campus_lost_found.dat");
        File usersDat = new File(tempDir, "test_campus_users.dat");
        File claimsDat = new File(tempDir, "test_campus_claims.dat");
        File activityDat = new File(tempDir, "test_campus_activity.dat");
        File csvOut = new File(tempDir, "test_campus_export.csv");

        File guiDat = new File(tempDir, "test_gui_campus_lost_found.dat");
        File guiUsersDat = new File(tempDir, "test_gui_campus_users.dat");
        File guiClaimsDat = new File(tempDir, "test_gui_campus_claims.dat");
        File guiActivityDat = new File(tempDir, "test_gui_campus_activity.dat");

        File corruptDat = new File(tempDir, "test_corrupt_campus_lost_found.dat");
        File emptyDat = new File(tempDir, "test_empty_campus_lost_found.dat");
        File notifDat = new File(tempDir, "test_campus_notifications.dat");
        File receiptTxt = new File(tempDir, "test_handover_receipt.txt");
        File samplePng = new File(tempDir, "test_sample_photo.png");
        File photoDir = new File(tempDir, "test_campus_photos");
        File guiNotifDat = new File(tempDir, "test_gui_campus_notifications.dat");

        File webDat = new File(tempDir, "test_web_campus_lost_found.dat");
        File webUsersDat = new File(tempDir, "test_web_campus_users.dat");
        File webClaimsDat = new File(tempDir, "test_web_campus_claims.dat");
        File webActivityDat = new File(tempDir, "test_web_campus_activity.dat");
        File webNotifDat = new File(tempDir, "test_web_campus_notifications.dat");

        deleteAll(testDat, usersDat, claimsDat, activityDat, csvOut,
                guiDat, guiUsersDat, guiClaimsDat, guiActivityDat, guiNotifDat,
                corruptDat, emptyDat, notifDat, receiptTxt, samplePng,
                webDat, webUsersDat, webClaimsDat, webActivityDat, webNotifDat);
        deleteRecursive(photoDir);

        try {
            testOopStructure();
            testAuthManagerAndUsers(usersDat);
            testValidationAndDateChecks();
            testSubmissionAndDuplicatePrevention(testDat);
            testSearchAndOverloading(testDat);
            testIntelligentMatchingEngine();
            testClaimWorkflowAndRbac(claimsDat, testDat, usersDat);
            testActivityLoggerAndCsvExporter(activityDat, csvOut, testDat);
            testStatusResolutionAndPersistence(testDat);
            testMissingAndCorruptedFileHandling(tempDir, corruptDat, emptyDat);
            testCustomExceptionsAndInterfaces(tempDir);
            testImageNotificationsAndReceipt(notifDat, photoDir, samplePng, receiptTxt, usersDat, testDat, claimsDat);
            testWebPortalServerApi(webDat, webUsersDat, webClaimsDat, webActivityDat, webNotifDat);
            testLoginAndGuiEndToEndWorkflow(guiDat, guiUsersDat, guiClaimsDat, guiActivityDat, guiNotifDat);
        } finally {
            deleteAll(testDat, usersDat, claimsDat, activityDat, csvOut,
                    guiDat, guiUsersDat, guiClaimsDat, guiActivityDat, guiNotifDat,
                    corruptDat, emptyDat, notifDat, receiptTxt, samplePng,
                    webDat, webUsersDat, webClaimsDat, webActivityDat, webNotifDat);
            deleteRecursive(photoDir);
        }

        System.out.println("====================================================");
        System.out.println("TOTAL PASSED: " + passed + " | TOTAL FAILED: " + failed);
        System.out.println("====================================================");
        if (failed > 0) {
            System.exit(1);
        }
    }

    private static void testOopStructure() {
        assertTrue("ItemReport is abstract", Modifier.isAbstract(ItemReport.class.getModifiers()));
        assertTrue("UserAccount is abstract", Modifier.isAbstract(UserAccount.class.getModifiers()));

        ItemReport lostRef = new LostItem("LOST-9001", "Alice", "STU-1", "", "Watch", "Accessories", "Silver watch", "Library", "2026-12-01");
        ItemReport foundRef = new FoundItem("FOUND-9001", "Bob", "STU-2", "", "Watch", "Accessories", "Silver watch", "Library", "2026-12-02");

        assertEquals("Polymorphic Lost label", "LOST", lostRef.getTypeLabel());
        assertEquals("Polymorphic Found label", "FOUND", foundRef.getTypeLabel());
        assertTrue("LostItem extends ItemReport", lostRef instanceof ItemReport);
        assertTrue("FoundItem extends ItemReport", foundRef instanceof ItemReport);
        assertTrue("Default LostItem constructor works", new LostItem().getTypeLabel().equals("LOST"));
        assertTrue("Default FoundItem constructor works", new FoundItem().getTypeLabel().equals("FOUND"));

        UserAccount student = new StudentUser("alice", UserAccount.hashPassword("secret12"),
                "Alice", "STU-1", "alice@uni.edu", "CSE", "BSc CSE");
        UserAccount staff = new StaffUser("staff1", UserAccount.hashPassword("admin123"),
                "Coordinator", "STAFF-1", "desk@uni.edu", "Admin", "Coordinator");

        assertEquals("Student role label", "STUDENT", student.getRoleLabel());
        assertEquals("Staff role label", "ADMIN", staff.getRoleLabel());
        assertTrue("Student does not have admin privileges", !student.hasAdminPrivileges());
        assertTrue("Staff has admin privileges", staff.hasAdminPrivileges());
        assertTrue("Student can manage own report", student.canManageReport(lostRef));
        assertTrue("Student cannot manage another student's report", !student.canManageReport(foundRef));
        assertTrue("Staff can manage any report", staff.canManageReport(lostRef) && staff.canManageReport(foundRef));
        assertTrue("Password verification succeeds for matching password", student.verifyPassword("secret12"));
        assertTrue("Password verification rejects wrong password", !student.verifyPassword("wrong"));
    }

    private static void testAuthManagerAndUsers(File usersDat) {
        AuthManager auth = new AuthManager(usersDat.getAbsolutePath());
        assertTrue("Seeded demo accounts exist", auth.getUserCount() >= 3);

        UserAccount admin = auth.login("admin", "admin123");
        assertTrue("Default admin login succeeds", admin != null && admin.hasAdminPrivileges());

        UserAccount ayesha = auth.login("AYESHA", "student123");
        assertTrue("Case-insensitive student login succeeds", ayesha != null && !ayesha.hasAdminPrivileges());

        assertTrue("Wrong password fails login", auth.login("admin", "badpass") == null);
        assertTrue("Empty username fails login", auth.login("", "admin123") == null);

        StudentUser shortPwd = auth.registerStudent("New Student", "STU-900", "CSE", "BSc", "n@uni.edu", "newuser", "123", "123");
        assertTrue("Short password rejected", shortPwd == null && auth.getLastErrorMessage().contains("6"));

        StudentUser mismatch = auth.registerStudent("New Student", "STU-900", "CSE", "BSc", "n@uni.edu", "newuser", "pass123", "pass999");
        assertTrue("Mismatched confirm password rejected", mismatch == null);

        StudentUser dupUser = auth.registerStudent("Dup", "STU-900", "CSE", "BSc", "n@uni.edu", "ayesha", "pass123", "pass123");
        assertTrue("Duplicate username rejected", dupUser == null);

        StudentUser registered = auth.registerStudent("Zoya Karim", "STU-2026-777", "CSE", "BSc CSE",
                "zoya@university.edu", "zoya", "zoya1234", "zoya1234");
        assertTrue("Valid student registration succeeds", registered != null);

        assertTrue("Password change succeeds", auth.changePassword(registered, "zoya1234", "newpass12", "newpass12"));

        AuthManager reloadedAuth = new AuthManager(usersDat.getAbsolutePath());
        assertTrue("Reloaded user logs in with new password", reloadedAuth.login("zoya", "newpass12") != null);
        assertTrue("Old password no longer works", reloadedAuth.login("zoya", "zoya1234") == null);
    }

    private static void testValidationAndDateChecks() {
        assertTrue("Valid date accepted", ReportManager.isValidDate("2026-12-04"));
        assertTrue("Leap day 2024 accepted", ReportManager.isValidDate("2024-02-29"));
        assertTrue("Invalid non-leap day rejected", !ReportManager.isValidDate("2025-02-29"));
        assertTrue("Invalid Feb 30 rejected", !ReportManager.isValidDate("2026-02-30"));
        assertTrue("Invalid format DD-MM-YYYY rejected", !ReportManager.isValidDate("04-12-2026"));
        assertTrue("Empty date rejected", !ReportManager.isValidDate("   "));

        String emptyNameErr = ReportManager.validateReportFields("", "S1", "Phone", "Electronics", "Black", "Library", "2026-12-01");
        assertTrue("Empty student name caught", emptyNameErr != null && emptyNameErr.contains("Student Name"));

        String emptyDescErr = ReportManager.validateReportFields("Ali", "S1", "Phone", "Electronics", "  ", "Library", "2026-12-01");
        assertTrue("Empty description caught", emptyDescErr != null && emptyDescErr.contains("Description"));

        String validErr = ReportManager.validateReportFields("Ali", "S1", "Phone", "Electronics", "Black phone", "Library", "2026-12-01");
        assertTrue("Valid fields pass validation", validErr == null);
    }

    private static void testSubmissionAndDuplicatePrevention(File testDat) {
        ReportManager rm = new ReportManager(testDat.getAbsolutePath());
        assertEquals("Missing file starts empty", 0, rm.getTotalReportsCount());

        String id1 = rm.generateUniqueReportId("LOST");
        assertEquals("First lost ID is LOST-1001", "LOST-1001", id1);

        ItemReport lost1 = new LostItem(id1, "Ayesha Rahman", "STU-2024-014", "",
                "Samsung Phone", "Electronics",
                "Black Samsung smartphone with a blue cover.",
                "University Library", "2026-12-01");
        assertTrue("Add LostItem succeeds", rm.addReport(lost1));

        ItemReport duplicate = new LostItem("LOST-1001", "Other Student", "STU-999", "",
                "Laptop", "Electronics", "Grey laptop", "Lab", "2026-12-02");
        assertTrue("Duplicate ID rejected", !rm.addReport(duplicate));
        assertEquals("Count remains 1 after duplicate rejection", 1, rm.getTotalReportsCount());

        String foundId = rm.generateUniqueReportId("FOUND");
        assertEquals("First found ID is FOUND-1001", "FOUND-1001", foundId);
        ItemReport found1 = new FoundItem(foundId, "Rafiq Hasan", "STU-2023-088", "01812-222333",
                "Samsung Mobile Phone", "Electronics",
                "Black phone with a blue back cover.",
                "University Library", "2026-12-02");
        assertTrue("Add FoundItem succeeds", rm.addReport(found1));

        // Test temporary report add + delete
        ItemReport tempReport = new LostItem("LOST-9998", "Temp", "STU-000", "",
                "Umbrella", "Other", "Black umbrella", "Gate", "2026-12-03");
        assertTrue("Add temp report succeeds", rm.addReport(tempReport));
        assertTrue("Delete temp report succeeds", rm.deleteReport("LOST-9998"));
        assertTrue("Deleted report no longer found", rm.findReportById("LOST-9998") == null);

        assertEquals("Total count is 2", 2, rm.getTotalReportsCount());
        assertEquals("Lost count is 1", 1, rm.getLostReportsCount());
        assertEquals("Found count is 1", 1, rm.getFoundReportsCount());
        assertEquals("Resolved count is 0", 0, rm.getResolvedReportsCount());
    }

    private static void testSearchAndOverloading(File testDat) {
        ReportManager rm = new ReportManager(testDat.getAbsolutePath());
        rm.addReport(new LostItem("LOST-1002", "Nadia", "STU-042", "nadia@uni.edu",
                "Leather Wallet", "Wallets", "Brown leather wallet", "Main Cafeteria", "2026-12-02"));

        ArrayList<ItemReport> byName = rm.searchReports("samsung");
        assertEquals("Case-insensitive name search finds 2 items", 2, byName.size());

        ArrayList<ItemReport> byId = rm.searchReports("lost-1002");
        assertEquals("Report ID search finds 1 item", 1, byId.size());

        ArrayList<ItemReport> byLocation = rm.searchReports("cafeteria");
        assertEquals("Location search finds 1 item", 1, byLocation.size());

        ArrayList<ItemReport> byKeywordAndCat = rm.searchReports("black", "Electronics");
        assertEquals("Keyword + Electronics finds 2 items", 2, byKeywordAndCat.size());

        ArrayList<ItemReport> mismatchCat = rm.searchReports("samsung", "Wallets");
        assertEquals("Samsung in Wallets finds 0 items", 0, mismatchCat.size());

        ArrayList<ItemReport> lostOnly = rm.searchReports("", "All", "Lost");
        assertEquals("Filter Lost returns 2 items", 2, lostOnly.size());

        ArrayList<ItemReport> foundOnly = rm.searchReports("", "All", "Found");
        assertEquals("Filter Found returns 1 item", 1, foundOnly.size());

        ArrayList<ItemReport> myReports = rm.searchReports("", "All", "My Reports", "STU-2024-014");
        assertEquals("My Reports filter finds Ayesha's 1 report", 1, myReports.size());

        LinkedHashMap<String, int[]> counts = rm.getCategoryLostFoundCounts();
        assertEquals("Electronics lost count is 1", 1, counts.get("Electronics")[0]);
        assertEquals("Electronics found count is 1", 1, counts.get("Electronics")[1]);
    }

    private static void testIntelligentMatchingEngine() {
        MatchEngine engine = new MatchEngine();
        ArrayList<ItemReport> list = new ArrayList<ItemReport>();

        LostItem lostPhone = new LostItem("LOST-1", "A", "S1", "", "Samsung Phone",
                "Electronics", "Black Samsung smartphone with a blue cover.",
                "University Library", "2026-12-01");
        FoundItem foundPhone = new FoundItem("FOUND-1", "B", "S2", "", "Samsung Mobile Phone",
                "Electronics", "Black phone with a blue back cover.",
                "University Library", "2026-12-02");
        FoundItem foundPhoneCase = new FoundItem("FOUND-2", "C", "S3", "", "Samsung Phone",
                "Electronics", "Black Samsung smartphone with a blue cover.",
                "University Library", "2026-12-02");
        LostItem anotherLostPhone = new LostItem("LOST-2", "D", "S4", "", "Samsung Phone",
                "Electronics", "Black Samsung smartphone with a blue cover.",
                "University Library", "2026-12-01");
        FoundItem unrelatedBottle = new FoundItem("FOUND-3", "E", "S5", "", "Blue Water Bottle",
                "Accessories", "Metal bottle", "Sports Field", "2026-12-02");
        FoundItem resolvedPhone = new FoundItem("FOUND-4", "F", "S6", "", "Samsung Phone",
                "Electronics", "Black Samsung smartphone with a blue cover.",
                "University Library", "2026-12-02", ItemReport.STATUS_RESOLVED, "Returned");

        list.add(lostPhone);
        list.add(foundPhone);
        list.add(foundPhoneCase);
        list.add(anotherLostPhone);
        list.add(unrelatedBottle);
        list.add(resolvedPhone);

        ArrayList<MatchResult> matches = engine.findMatches(lostPhone, list);

        assertEquals("Exactly 2 active Found matches returned", 2, matches.size());
        assertEquals("Highest match sorted first (100%)", "FOUND-2", matches.get(0).getFoundReport().getReportId());
        assertEquals("Exact match scores 100.0%", 100.0, matches.get(0).getMatchPercentage(), 0.1);
        assertEquals("Second match is FOUND-1 (Samsung Mobile Phone)", "FOUND-1", matches.get(1).getFoundReport().getReportId());
        assertTrue("Prompt Samsung example scores >= 70%", matches.get(1).getMatchPercentage() >= 70.0);
        assertTrue("Sorted descending", matches.get(0).getMatchPercentage() >= matches.get(1).getMatchPercentage());

        assertEquals("Resolved target yields 0 matches", 0, engine.findMatches(resolvedPhone, list).size());
        assertEquals("Unrelated item yields 0 matches", 0, engine.findMatches(unrelatedBottle, list).size());
    }

    private static void testClaimWorkflowAndRbac(File claimsDat, File testDat, File usersDat) {
        ReportManager rm = new ReportManager(testDat.getAbsolutePath());
        AuthManager auth = new AuthManager(usersDat.getAbsolutePath());
        ClaimManager cm = new ClaimManager(claimsDat.getAbsolutePath());

        UserAccount ayesha = auth.login("ayesha", "student123");
        UserAccount rafiq = auth.login("rafiq", "student123");
        UserAccount zoya = auth.login("zoya", "newpass12");
        UserAccount admin = auth.login("admin", "admin123");

        ItemReport foundPhone = rm.findReportById("FOUND-1001"); // submitted by STU-2023-088 (Rafiq)
        assertTrue("Rafiq cannot claim his own found report",
                cm.submitClaim(foundPhone, rafiq, "", "This is my own item report.") == null);

        assertTrue("Short proof rejected",
                cm.submitClaim(foundPhone, ayesha, "", "mine") == null);

        ClaimRequest c1 = cm.submitClaim(foundPhone, ayesha, "01711-000111",
                "Has a blue rugged case and mountain lockscreen wallpaper.");
        assertTrue("Ayesha submits valid claim CLM-1001", c1 != null && "CLM-1001".equals(c1.getClaimId()));

        assertTrue("Duplicate pending claim rejected",
                cm.submitClaim(foundPhone, ayesha, "", "Same item again with more text") == null);

        ClaimRequest c2 = cm.submitClaim(foundPhone, zoya, "",
                "Black Samsung A54 with tiny scratch near camera.");
        assertTrue("Second student submits competing claim CLM-1002", c2 != null);
        assertEquals("Pending claims count is 2", 2, cm.getPendingClaimsCount());

        assertTrue("Student cannot approve claims",
                !cm.approveClaim(c1.getClaimId(), ayesha, "Self approve", rm));

        assertTrue("Admin approves Ayesha's claim",
                cm.approveClaim(c1.getClaimId(), admin, "Verified IMEI at desk", rm));

        ClaimManager reloaded = new ClaimManager(claimsDat.getAbsolutePath());
        assertEquals("Pending claims after approval is 0", 0, reloaded.getPendingClaimsCount());
        assertTrue("CLM-1001 is Approved", reloaded.findClaimById("CLM-1001").isApproved());
        assertTrue("Competing CLM-1002 auto-Rejected", reloaded.findClaimById("CLM-1002").isRejected());
        assertTrue("Approved claim auto-resolves FOUND-1001", rm.findReportById("FOUND-1001").isResolved());

        // Re-open FOUND-1001 for subsequent persistence test expectations
        rm.updateStatus("FOUND-1001", ItemReport.STATUS_ACTIVE);
    }

    private static void testActivityLoggerAndCsvExporter(File activityDat, File csvOut, File testDat) throws Exception {
        ActivityLogger logger = new ActivityLogger(activityDat.getAbsolutePath());
        UserAccount student = new StudentUser("ayesha", "hash", "Ayesha", "STU-1", "a@uni.edu", "CSE", "BSc");
        UserAccount admin = new StaffUser("admin", "hash", "Admin", "STAFF-1", "admin@uni.edu", "Admin", "Coord");

        logger.log(student, "LOGIN", "Ayesha signed in");
        logger.log(admin, "EXPORT_CSV", "Exported reports");
        assertEquals("Activity logger stores 2 entries", 2, logger.getEntryCount());
        assertEquals("Filter LOGIN returns 1 entry", 1, logger.filterEntries("LOGIN").size());
        assertTrue("Student cannot clear logs", !logger.clearLogs(student));

        ReportManager rm = new ReportManager(testDat.getAbsolutePath());
        assertTrue("CSV export succeeds", CsvExporter.exportReportsToCsv(rm.getAllReports(), csvOut));
        assertTrue("CSV file exists and is non-empty", csvOut.exists() && csvOut.length() > 50);

        String csvContent = new String(Files.readAllBytes(csvOut.toPath()), StandardCharsets.UTF_8);
        assertTrue("CSV contains header row", csvContent.contains("Report ID,Type,Item Name,Category"));
        assertTrue("CSV contains LOST-1001", csvContent.contains("LOST-1001"));
        assertEquals("CSV escape handles quotes and commas", "\"Hello, \"\"World\"\"\"", CsvExporter.escapeCsv("Hello, \"World\""));
    }

    private static void testStatusResolutionAndPersistence(File testDat) {
        ReportManager rm1 = new ReportManager(testDat.getAbsolutePath());
        assertTrue("Nonexistent ID status update rejected", !rm1.updateStatus("LOST-9999", ItemReport.STATUS_RESOLVED));
        assertTrue("Invalid status string rejected", !rm1.updateStatus("LOST-1001", "Pending"));
        assertTrue("Valid status update succeeds", rm1.updateStatus("LOST-1001", ItemReport.STATUS_RESOLVED));

        ReportManager rm2 = new ReportManager(testDat.getAbsolutePath());
        assertEquals("Reloaded count matches saved count (3)", 3, rm2.getTotalReportsCount());
        assertEquals("Reloaded resolved count is 1", 1, rm2.getResolvedReportsCount());
        ItemReport reloaded = rm2.findReportById("LOST-1001");
        assertTrue("Reloaded LOST-1001 exists", reloaded != null);
        assertTrue("Reloaded LOST-1001 preserves Resolved status", reloaded.isResolved());

        String nextLostId = rm2.generateUniqueReportId("LOST");
        assertEquals("Next LOST ID after restart is LOST-1003", "LOST-1003", nextLostId);
    }

    private static void testMissingAndCorruptedFileHandling(String tempDir, File corruptDat, File emptyDat) throws Exception {
        File missing = new File(tempDir, "definitely_missing_12345.dat");
        deleteIfExists(missing);
        ReportManager missingMgr = new ReportManager(missing.getAbsolutePath());
        assertEquals("Missing file yields empty list without error", 0, missingMgr.getTotalReportsCount());
        assertTrue("Missing file has no load error", missingMgr.getLastErrorMessage() == null);

        try (FileOutputStream fos = new FileOutputStream(corruptDat)) {
            fos.write("NOT_A_VALID_JAVA_SERIALIZED_STREAM".getBytes("UTF-8"));
        }
        ReportManager corruptMgr = new ReportManager(corruptDat.getAbsolutePath());
        assertEquals("Corrupt file starts safely with empty list", 0, corruptMgr.getTotalReportsCount());
        assertTrue("Corrupt file sets clear error message", corruptMgr.getLastErrorMessage() != null && corruptMgr.getLastErrorMessage().contains("corrupted"));

        emptyDat.createNewFile();
        ReportManager emptyMgr = new ReportManager(emptyDat.getAbsolutePath());
        assertEquals("Empty file starts safely with empty list", 0, emptyMgr.getTotalReportsCount());
        assertTrue("Empty file sets clear error message", emptyMgr.getLastErrorMessage() != null);
    }

    private static void testLoginAndGuiEndToEndWorkflow(File guiDat, File guiUsersDat,
                                                        File guiClaimsDat, File guiActivityDat,
                                                        File guiNotifDat) throws Exception {
        if (GraphicsEnvironment.isHeadless()) {
            System.out.println("[INFO] Headless environment detected; skipping live GUI interaction test.");
            return;
        }

        final ReportManager guiMgr = new ReportManager(guiDat.getAbsolutePath());
        final AuthManager guiAuth = new AuthManager(guiUsersDat.getAbsolutePath());
        final ClaimManager guiClaims = new ClaimManager(guiClaimsDat.getAbsolutePath());
        final ActivityLogger guiLog = new ActivityLogger(guiActivityDat.getAbsolutePath());
        final NotificationManager guiNotif = new NotificationManager(guiNotifDat.getAbsolutePath());

        // A. Test LoginFrame invalid login & valid Admin login launching main GUI
        final LoginFrame[] loginHolder = new LoginFrame[1];
        SwingUtilities.invokeAndWait(new Runnable() {
            @Override
            public void run() {
                loginHolder[0] = new LoginFrame(guiMgr, guiAuth, guiClaims, guiLog, guiNotif);
            }
        });

        final LoginFrame loginFrame = loginHolder[0];
        final JTextField loginUserField = findComponents(loginFrame.getContentPane(), JTextField.class).get(0);
        final JPasswordField loginPassField = findComponents(loginFrame.getContentPane(), JPasswordField.class).get(0);
        final JButton btnSignIn = findButtonByText(loginFrame.getContentPane(), "Sign In");

        SwingUtilities.invokeAndWait(new Runnable() {
            @Override
            public void run() {
                loginUserField.setText("admin");
                loginPassField.setText("wrongpass");
                btnSignIn.doClick();
            }
        });
        assertTrue("Invalid login stays on LoginFrame", loginFrame.getLaunchedGui() == null);

        SwingUtilities.invokeAndWait(new Runnable() {
            @Override
            public void run() {
                loginUserField.setText("admin");
                loginPassField.setText("admin123");
                btnSignIn.doClick();
            }
        });

        final CampusLostFoundGUI gui = loginFrame.getLaunchedGui();
        assertTrue("Valid login launches CampusLostFoundGUI", gui != null);
        assertEquals("Logged-in user is admin", "ADMIN", gui.getCurrentUser().getRoleLabel());

        final JTabbedPane tabs = findComponents(gui.getContentPane(), JTabbedPane.class).get(0);
        assertEquals("GUI has 8 tabs", 8, tabs.getTabCount());
        final JButton btnMobileWeb = findButtonByText(gui.getContentPane(), "Mobile / Web");
        final JButton btnAlerts = findButtonByText(gui.getContentPane(), "Alerts (0)");
        assertTrue("Header exposes Mobile / Web launch button", btnMobileWeb != null);
        assertTrue("Header exposes Alerts badge button", btnAlerts != null);

        // 1. Test sidebar navigation button switches tab
        final JButton navLostBtn = findButtonByText(gui.getContentPane(), "Submit Lost Item");
        SwingUtilities.invokeAndWait(new Runnable() {
            @Override
            public void run() {
                navLostBtn.doClick();
            }
        });
        assertEquals("Sidebar button navigates to Submit Lost tab", 1, tabs.getSelectedIndex());

        // 2. Test Clear Form empties pre-filled profile fields, and empty form submission rejects
        final JPanel lostTab = (JPanel) tabs.getComponentAt(1);
        final ArrayList<JTextField> lostFields = findComponents(lostTab, JTextField.class);
        final JTextArea lostDesc = findComponents(lostTab, JTextArea.class).get(0);
        final JButton btnClearLost = findButtonByText(lostTab, "Clear Form");
        final JButton btnSubmitLost = findButtonByText(lostTab, "Submit Lost Report");

        assertTrue("Lost form pre-fills signed-in user's name", !lostFields.get(0).getText().isEmpty());

        SwingUtilities.invokeAndWait(new Runnable() {
            @Override
            public void run() {
                btnClearLost.doClick();
            }
        });
        assertEquals("Clear Form empties Student Name", "", lostFields.get(0).getText());
        assertEquals("Clear Form empties Description", "", lostDesc.getText());

        clickAndAutoDismissDialogs(btnSubmitLost, "OK");
        assertEquals("Empty Lost form rejected", 0, guiMgr.getTotalReportsCount());

        // 3. Test Today button and invalid date rejection
        final JButton btnTodayLost = findButtonByText(lostTab, "Today");
        SwingUtilities.invokeAndWait(new Runnable() {
            @Override
            public void run() {
                btnTodayLost.doClick();
            }
        });
        assertEquals("Today button inserts current YYYY-MM-DD date", LocalDate.now().toString(), lostFields.get(5).getText());

        SwingUtilities.invokeAndWait(new Runnable() {
            @Override
            public void run() {
                lostFields.get(0).setText("Zara Khan");
                lostFields.get(1).setText("STU-101");
                lostFields.get(2).setText("zara@uni.edu");
                lostFields.get(3).setText("Samsung Phone");
                lostFields.get(4).setText("University Library");
                lostFields.get(5).setText("2026-02-30"); // Invalid calendar date
                lostFields.get(6).setText("Call after 2 PM");
                lostDesc.setText("Black Samsung smartphone with a blue cover.");
            }
        });
        clickAndAutoDismissDialogs(btnSubmitLost, "OK");
        assertEquals("Invalid date prevents submission", 0, guiMgr.getTotalReportsCount());

        // 4. Fix date and submit Lost Item via GUI
        SwingUtilities.invokeAndWait(new Runnable() {
            @Override
            public void run() {
                lostFields.get(5).setText("2026-12-01");
            }
        });
        clickAndAutoDismissDialogs(btnSubmitLost, "OK");
        assertEquals("Valid Lost form submits 1 report", 1, guiMgr.getTotalReportsCount());
        assertEquals("Lost form clears after submission", "", lostFields.get(0).getText());

        // 5. Submit matching Found Item via GUI
        final JPanel foundTab = (JPanel) tabs.getComponentAt(2);
        final ArrayList<JTextField> foundFields = findComponents(foundTab, JTextField.class);
        final JTextArea foundDesc = findComponents(foundTab, JTextArea.class).get(0);
        final JButton btnSubmitFound = findButtonByText(foundTab, "Submit Found Report");
        SwingUtilities.invokeAndWait(new Runnable() {
            @Override
            public void run() {
                tabs.setSelectedIndex(2);
                foundFields.get(0).setText("Bilal Ahmed");
                foundFields.get(1).setText("STU-202");
                foundFields.get(2).setText("01812-222333");
                foundFields.get(3).setText("Samsung Mobile Phone");
                foundFields.get(4).setText("University Library");
                foundFields.get(5).setText("2026-12-02");
                foundFields.get(6).setText("Library Front Desk");
                foundDesc.setText("Black phone with a blue back cover.");
            }
        });
        clickAndAutoDismissDialogs(btnSubmitFound, "OK");
        assertEquals("Valid Found form submits 2nd report", 2, guiMgr.getTotalReportsCount());

        // 6. Verify Browse Table excludes Contact Info and contains 2 rows
        final JPanel browseTab = (JPanel) tabs.getComponentAt(3);
        final JTable browseTable = findComponents(browseTab, JTable.class).get(0);
        assertEquals("Browse table displays 2 rows", 2, browseTable.getRowCount());
        for (int c = 0; c < browseTable.getColumnCount(); c++) {
            assertTrue("Browse table hides contact column", !browseTable.getColumnName(c).toLowerCase().contains("contact"));
        }

        // 7. Verify Search Tab filtering & empty-result notification
        final JPanel searchTab = (JPanel) tabs.getComponentAt(4);
        final JTextField searchBox = findComponents(searchTab, JTextField.class).get(0);
        final JTable searchTable = findComponents(searchTab, JTable.class).get(0);
        final JButton btnSearch = findButtonByText(searchTab, "Search");
        final JButton btnShowAll = findButtonByText(searchTab, "Show All");

        SwingUtilities.invokeAndWait(new Runnable() {
            @Override
            public void run() {
                tabs.setSelectedIndex(4);
                searchBox.setText("samsung");
                btnSearch.doClick();
            }
        });
        assertEquals("Search 'samsung' shows 2 rows", 2, searchTable.getRowCount());

        SwingUtilities.invokeAndWait(new Runnable() {
            @Override
            public void run() {
                searchBox.setText("no_such_item_xyz");
            }
        });
        clickAndAutoDismissDialogs(btnSearch, "OK");
        assertEquals("Search non-matching keyword shows 0 rows", 0, searchTable.getRowCount());

        SwingUtilities.invokeAndWait(new Runnable() {
            @Override
            public void run() {
                btnShowAll.doClick();
            }
        });
        assertEquals("Show All restores 2 rows", 2, searchTable.getRowCount());

        // 8. Verify Intelligent Matcher scan button
        final JPanel matchTab = (JPanel) tabs.getComponentAt(5);
        final JTable matchTable = findComponents(matchTab, JTable.class).get(0);
        final JButton btnScanAll = findButtonByText(matchTab, "Scan All Active Lost vs Found");
        SwingUtilities.invokeAndWait(new Runnable() {
            @Override
            public void run() {
                tabs.setSelectedIndex(5);
                btnScanAll.doClick();
            }
        });
        assertEquals("Intelligent Matcher detects 1 Samsung pair", 1, matchTable.getRowCount());

        // 9. Verify Browse -> View Details, Find Matching Items, Refresh, and Mark Pair as Resolved
        final JButton btnViewDetails = findButtonByText(browseTab, "View Details");
        final JButton btnFindMatches = findButtonByText(browseTab, "Find Matching Items");
        final JButton btnRefresh = findButtonByText(browseTab, "Refresh");
        final JButton btnResolve = findButtonByText(browseTab, "Mark as Resolved");

        SwingUtilities.invokeAndWait(new Runnable() {
            @Override
            public void run() {
                tabs.setSelectedIndex(3);
                browseTable.setRowSelectionInterval(0, 0);
                btnRefresh.doClick();
            }
        });
        clickAndAutoDismissDialogs(btnViewDetails, "OK");

        SwingUtilities.invokeAndWait(new Runnable() {
            @Override
            public void run() {
                browseTable.setRowSelectionInterval(0, 0);
                btnFindMatches.doClick();
            }
        });
        assertEquals("Find Matching Items switches to Matches tab", 5, tabs.getSelectedIndex());
        assertEquals("Matches tab shows 1 match for LOST-1001", 1, matchTable.getRowCount());

        final JButton btnCompare = findButtonByText(matchTab, "View Match Comparison");
        final JButton btnResolvePair = findButtonByText(matchTab, "Mark Pair as Resolved");
        SwingUtilities.invokeAndWait(new Runnable() {
            @Override
            public void run() {
                matchTable.setRowSelectionInterval(0, 0);
            }
        });
        clickAndAutoDismissDialogs(btnCompare, "OK");
        clickAndAutoDismissDialogs(btnResolvePair, "Yes");
        assertEquals("Mark Pair as Resolved updates both reports to Resolved", 2, guiMgr.getResolvedReportsCount());

        // 10. Verify Dashboard Load Sample Demo Data button
        final JPanel dashTab = (JPanel) tabs.getComponentAt(0);
        final JButton btnLoadDemo = findButtonByText(dashTab, "Load Sample Demo Data");
        SwingUtilities.invokeAndWait(new Runnable() {
            @Override
            public void run() {
                tabs.setSelectedIndex(0);
            }
        });
        clickAndAutoDismissDialogs(btnLoadDemo, "OK");
        assertEquals("Load Sample Demo Data adds 6 demo reports (total 8)", 8, guiMgr.getTotalReportsCount());

        // 11. Verify Claims Desk: submit claim programmatically for Ayesha, then approve via GUI as Admin
        UserAccount ayesha = guiAuth.login("ayesha", "student123");
        ItemReport activeFound = guiMgr.findReportById("FOUND-1002");
        ClaimRequest pendingClaim = guiClaims.submitClaim(activeFound, ayesha, "01711-000111",
                "Black leather wallet with library barcode inside.");
        assertTrue("Pending claim created for Claims Desk test", pendingClaim != null);
        guiNotif.notifyClaimSubmitted(pendingClaim);

        final JPanel claimsTab = (JPanel) tabs.getComponentAt(6);
        final JTable claimsTable = findComponents(claimsTab, JTable.class).get(0);
        final JButton btnRefreshClaims = findButtonByText(claimsTab, "Refresh Claims");
        final JButton btnApproveClaim = findButtonByText(claimsTab, "Approve Claim");

        SwingUtilities.invokeAndWait(new Runnable() {
            @Override
            public void run() {
                tabs.setSelectedIndex(6);
                btnRefreshClaims.doClick();
            }
        });
        assertEquals("Claims Desk displays 1 claim row", 1, claimsTable.getRowCount());

        SwingUtilities.invokeAndWait(new Runnable() {
            @Override
            public void run() {
                claimsTable.setRowSelectionInterval(0, 0);
            }
        });
        clickAndAutoDismissDialogs(btnApproveClaim, "OK");
        assertEquals("Approved claim resolves FOUND-1002 (total resolved 3)", 3, guiMgr.getResolvedReportsCount());
        assertTrue("Notification badge updates to show unread alert",
                btnAlerts != null && "Alerts (1)".equals(btnAlerts.getText()));

        // 12. Verify Browse -> Mark as Resolved on remaining active row
        SwingUtilities.invokeAndWait(new Runnable() {
            @Override
            public void run() {
                tabs.setSelectedIndex(3);
                browseTable.setRowSelectionInterval(2, 2);
            }
        });
        clickAndAutoDismissDialogs(btnResolve, "Yes");
        assertEquals("GUI Resolve updates resolved count to 4", 4, guiMgr.getResolvedReportsCount());

        // 13. Verify Activity Log tab populated
        final JPanel logTab = (JPanel) tabs.getComponentAt(7);
        final JTable logTable = findComponents(logTab, JTable.class).get(0);
        assertTrue("Activity Log table displays recorded events", logTable.getRowCount() >= 4);

        // 14. Verify Logout returns to LoginFrame and Registration creates Student session
        final JButton btnLogout = findButtonByText(gui.getContentPane(), "Logout");
        clickAndAutoDismissDialogs(btnLogout, "Yes");

        LoginFrame reopenedLogin = null;
        for (Window w : Window.getWindows()) {
            if (w instanceof LoginFrame && w.isShowing()) {
                reopenedLogin = (LoginFrame) w;
                break;
            }
        }
        assertTrue("Logout reopens LoginFrame", reopenedLogin != null);

        if (reopenedLogin != null) {
            final LoginFrame activeLogin = reopenedLogin;
            final JButton btnCreateAccount = findButtonByText(activeLogin.getContentPane(), "Create Student Account");
            final JButton btnRegisterSubmit = findButtonByText(activeLogin.getContentPane(), "Register & Sign In");
            final ArrayList<JTextField> allTextFields = findComponents(activeLogin.getContentPane(), JTextField.class);
            final ArrayList<JTextField> regFields = new ArrayList<JTextField>();
            for (JTextField f : allTextFields) {
                if (!(f instanceof JPasswordField)) {
                    regFields.add(f);
                }
            }
            final ArrayList<JPasswordField> regPasswords = findComponents(activeLogin.getContentPane(), JPasswordField.class);

            SwingUtilities.invokeAndWait(new Runnable() {
                @Override
                public void run() {
                    btnCreateAccount.doClick();
                    // Index 0 is login username; 1..6 are Full Name, Student ID, Department, Program, Email, Username
                    regFields.get(1).setText("Nusrat Jahan");
                    regFields.get(2).setText("STU-2026-999");
                    regFields.get(3).setText("BBA");
                    regFields.get(4).setText("BBA Finance");
                    regFields.get(5).setText("nusrat@university.edu");
                    regFields.get(6).setText("nusrat");
                    // Index 0 is login password; 1..2 are Register Password & Confirm Password
                    regPasswords.get(1).setText("nusrat123");
                    regPasswords.get(2).setText("nusrat123");
                    btnRegisterSubmit.doClick();
                }
            });

            final CampusLostFoundGUI studentGui = activeLogin.getLaunchedGui();
            assertTrue("Student registration launches CampusLostFoundGUI", studentGui != null);
            if (studentGui != null) {
                assertEquals("Registered session has STUDENT role", "STUDENT", studentGui.getCurrentUser().getRoleLabel());
                final JButton studentApproveBtn = findButtonByText(studentGui.getContentPane(), "Approve Claim");
                assertTrue("Approve Claim button is disabled for Student accounts", studentApproveBtn != null && !studentApproveBtn.isEnabled());
                SwingUtilities.invokeAndWait(new Runnable() {
                    @Override
                    public void run() {
                        studentGui.dispose();
                    }
                });
            }
        }

        SwingUtilities.invokeAndWait(new Runnable() {
            @Override
            public void run() {
                gui.dispose();
                loginFrame.dispose();
            }
        });
    }

    private static void testCustomExceptionsAndInterfaces(String tempDir) throws Exception {
        File exDat = new File(tempDir, "test_exceptions_reports.dat");
        File exUsersDat = new File(tempDir, "test_exceptions_users.dat");
        File exClaimsDat = new File(tempDir, "test_exceptions_claims.dat");
        File exActDat = new File(tempDir, "test_exceptions_activity.dat");
        File exNotifDat = new File(tempDir, "test_exceptions_notif.dat");
        deleteAll(exDat, exUsersDat, exClaimsDat, exActDat, exNotifDat);

        try {
            ReportManager rm = new ReportManager(exDat.getAbsolutePath());
            AuthManager am = new AuthManager(exUsersDat.getAbsolutePath());
            ClaimManager cm = new ClaimManager(exClaimsDat.getAbsolutePath());
            ActivityLogger al = new ActivityLogger(exActDat.getAbsolutePath());
            NotificationManager nm = new NotificationManager(exNotifDat.getAbsolutePath());

            // 1. Interface Polymorphism: DataRepository & MatchStrategy
            DataRepository[] repos = new DataRepository[] {rm, am, cm, al, nm};
            for (DataRepository repo : repos) {
                assertTrue("Repository implements DataRepository with valid path",
                        repo.getDataFilePath() != null && !repo.getDataFilePath().isEmpty());
            }
            MatchStrategy strategy = new MatchEngine(rm);
            assertTrue("MatchEngine implements MatchStrategy", strategy instanceof MatchEngine);

            // 2. Custom Checked Exception Hierarchy
            InvalidInputException invalidEx = new InvalidInputException("Bad field");
            assertTrue("InvalidInputException extends CampusSystemException",
                    invalidEx instanceof CampusSystemException);
            assertEquals("InvalidInputException code", "INVALID_INPUT", invalidEx.getErrorCode());

            boolean caughtAuth = false;
            try {
                am.loginChecked("admin", "wrong_pass_999");
            } catch (AuthenticationException ex) {
                caughtAuth = true;
                assertEquals("AuthenticationException error code", "AUTH_ERROR", ex.getErrorCode());
            }
            assertTrue("loginChecked throws AuthenticationException on bad credentials", caughtAuth);

            boolean caughtInvalidInput = false;
            try {
                ReportManager.validateReportFieldsChecked("", "STU-1", "Phone", "Electronics",
                        "Black phone case", "Library", "2026-12-01");
            } catch (InvalidInputException ex) {
                caughtInvalidInput = true;
                assertTrue("Formatted exception message includes code",
                        ex.getFormattedMessage().contains("[INVALID_INPUT]"));
            }
            assertTrue("validateReportFieldsChecked throws InvalidInputException", caughtInvalidInput);

            ItemReport sample = new LostItem("LOST-7001", "Test Student", "STU-7001", "t@uni.edu",
                    "Scientific Calculator", "Other", "Casio fx-991EX calculator",
                    "Main Academic Building", "2026-12-05", ItemReport.STATUS_ACTIVE, "Blue cover");
            rm.addReportChecked(sample);

            boolean caughtDuplicate = false;
            try {
                rm.addReportChecked(sample);
            } catch (DuplicateRecordException ex) {
                caughtDuplicate = true;
                assertEquals("DuplicateRecordException code", "DUPLICATE_RECORD", ex.getErrorCode());
            }
            assertTrue("addReportChecked throws DuplicateRecordException on duplicate ID", caughtDuplicate);

            rm.updateReportChecked("LOST-7001", "Casio Calculator Updated", "Electronics",
                    "Casio fx-991EX silver calculator", "Room 304", "2026-12-06",
                    "updated@uni.edu", "Urgent", "");
            assertEquals("updateReportChecked modifies item name", "Casio Calculator Updated",
                    rm.findReportById("LOST-7001").getItemName());

            boolean caughtNotFound = false;
            try {
                rm.deleteReportChecked("LOST-UNKNOWN");
            } catch (InvalidInputException ex) {
                caughtNotFound = true;
            }
            assertTrue("deleteReportChecked throws InvalidInputException for missing ID", caughtNotFound);

            boolean caughtStorage = false;
            try {
                ReportManager badStorage = new ReportManager(tempDir); // Directory path cannot be overwritten as .dat file
                badStorage.saveReportsChecked();
            } catch (DataStorageException ex) {
                caughtStorage = true;
                assertEquals("DataStorageException code", "STORAGE_ERROR", ex.getErrorCode());
            }
            assertTrue("saveReportsChecked throws DataStorageException when path is a directory", caughtStorage);
        } finally {
            deleteAll(exDat, exUsersDat, exClaimsDat, exActDat, exNotifDat);
        }
    }

    private static void testImageNotificationsAndReceipt(File notifDat, File photoDir, File samplePng,
                                                         File receiptTxt, File usersDat,
                                                         File testDat, File claimsDat) throws Exception {
        // 1. Create a real sample PNG via ImageIO and test ItemImageHelper
        BufferedImage img = new BufferedImage(80, 60, BufferedImage.TYPE_INT_RGB);
        assertTrue("Sample PNG written via ImageIO", ImageIO.write(img, "png", samplePng));

        String copiedPath = ItemImageHelper.copyPhotoForReportChecked(samplePng, "LOST-8001", photoDir);
        assertTrue("Copied photo file exists", copiedPath != null && new File(copiedPath).exists());
        assertTrue("Scaled icon loads from copied photo",
                ItemImageHelper.loadScaledIcon(copiedPath, 64, 48) != null);
        assertTrue("Placeholder icon renders cleanly",
                ItemImageHelper.createPlaceholderIcon("Title", "Subtitle", 120, 90) != null);

        boolean badPhotoExt = false;
        try {
            ItemImageHelper.copyPhotoForReportChecked(receiptTxt.exists() ? receiptTxt : testDat, "LOST-8002", photoDir);
        } catch (InvalidInputException ex) {
            badPhotoExt = true;
        }
        assertTrue("copyPhotoForReportChecked rejects non-image extensions", badPhotoExt);

        // 2. Test NotificationManager match + claim alerts
        ReportManager rm = new ReportManager(testDat.getAbsolutePath());
        AuthManager am = new AuthManager(usersDat.getAbsolutePath());
        ClaimManager cm = new ClaimManager(claimsDat.getAbsolutePath());
        NotificationManager nm = new NotificationManager(notifDat.getAbsolutePath());

        UserAccount ayesha = am.loginChecked("ayesha", "student123");
        UserAccount admin = am.loginChecked("admin", "admin123");

        ItemReport newLost = new LostItem("LOST-8100", ayesha.getFullName(), ayesha.getUniversityId(),
                ayesha.getEmail(), "Samsung Phone", "Electronics",
                "Black Samsung phone with blue cover.", "University Library", "2026-12-03");
        MatchEngine engine = new MatchEngine(rm);
        ArrayList<MatchResult> matches = engine.findMatches(newLost, rm.getAllReports());
        int alertsCreated = nm.notifyMatchCandidates(newLost, matches, am);
        assertTrue("Match alert notifications generated for matching candidates", alertsCreated >= 1);

        ArrayList<ClaimRequest> existingClaims = cm.getAllClaims();
        if (!existingClaims.isEmpty()) {
            nm.notifyClaimSubmitted(existingClaims.get(0));
            assertTrue("Admin receives claim submitted notification",
                    nm.getUnreadCountForUser(admin) >= 1);
            nm.markAllAsRead(admin);
            assertEquals("markAllAsRead clears unread count for admin", 0, nm.getUnreadCountForUser(admin));
        }

        // 3. Test HandoverReceiptGenerator
        ItemReport sampleFound = rm.findReportById("FOUND-1001");
        String slip = HandoverReceiptGenerator.buildReportResolutionReceipt(sampleFound, admin);
        assertTrue("Resolution receipt contains report ID", slip.contains("FOUND-1001"));
        HandoverReceiptGenerator.saveReceiptToFileChecked(slip, receiptTxt);
        assertTrue("Receipt file saved and non-empty", receiptTxt.exists() && receiptTxt.length() > 100);
    }

    private static void testWebPortalServerApi(File webDat, File webUsersDat, File webClaimsDat,
                                               File webActivityDat, File webNotifDat) throws Exception {
        ReportManager rm = new ReportManager(webDat.getAbsolutePath());
        AuthManager am = new AuthManager(webUsersDat.getAbsolutePath());
        ClaimManager cm = new ClaimManager(webClaimsDat.getAbsolutePath());
        ActivityLogger al = new ActivityLogger(webActivityDat.getAbsolutePath());
        NotificationManager nm = new NotificationManager(webNotifDat.getAbsolutePath());

        WebPortalServer portal = new WebPortalServer(rm, am, cm, al, nm, 0);
        portal.start();
        try {
            assertTrue("WebPortalServer starts and reports running", portal.isRunning());
            int port = portal.getPort();
            assertTrue("WebPortalServer binds valid port", port > 0);
            assertTrue("WebPortalServer provides localhost access URL",
                    portal.getAccessUrls().get(0).equals("http://localhost:" + port));

            String base = "http://localhost:" + port;

            // 1. Static PWA endpoints
            String html = httpRequest("GET", base + "/", null, null);
            assertTrue("Web root serves Mobile & PC HTML interface", html.contains("Campus Lost &amp; Found") || html.contains("Campus Lost"));
            String manifest = httpRequest("GET", base + "/manifest.webmanifest", null, null);
            assertTrue("PWA manifest served cleanly", manifest.contains("\"name\""));

            // 2. Auth failure returns 401
            int badLoginStatus = httpStatus("POST", base + "/api/login",
                    "{\"username\":\"admin\",\"password\":\"wrong\"}", null);
            assertEquals("Web API invalid login returns HTTP 401", 401, badLoginStatus);

            // 3. Valid login returns 200 and token
            String loginJson = httpRequest("POST", base + "/api/login",
                    "{\"username\":\"ayesha\",\"password\":\"student123\"}", null);
            assertTrue("Web API valid login returns token", loginJson.contains("\"token\""));
            String token = extractJsonString(loginJson, "token");
            assertTrue("Extracted auth token is non-empty", token != null && !token.isEmpty());

            // 4. Invalid report submission returns 400
            int invalidReportStatus = httpStatus("POST", base + "/api/reports",
                    "{\"type\":\"LOST\",\"itemName\":\"\",\"location\":\"Library\",\"description\":\"short\"}", token);
            assertEquals("Web API invalid report returns HTTP 400", 400, invalidReportStatus);

            // 5. Valid report submission creates Lost report and returns 200
            String createdReport = httpRequest("POST", base + "/api/reports",
                    "{\"type\":\"LOST\",\"itemName\":\"Web Portal Umbrella\",\"category\":\"Accessories\","
                    + "\"location\":\"Library Entrance\",\"reportDate\":\"2026-12-08\","
                    + "\"description\":\"Navy blue compact umbrella with wooden handle\"}", token);
            assertTrue("Web API creates Lost report", createdReport.contains("Web Portal Umbrella"));
            assertEquals("ReportManager reflects report submitted from Web/Mobile API", 1, rm.getTotalReportsCount());

            // 6. Query reports, matches, and claims endpoints
            String reportsList = httpRequest("GET", base + "/api/reports?q=Umbrella", null, token);
            assertTrue("GET /api/reports finds newly submitted report", reportsList.contains("Web Portal Umbrella"));
            String matchesList = httpRequest("GET", base + "/api/matches", null, token);
            assertTrue("GET /api/matches returns JSON array", matchesList.contains("\"matches\""));
            String claimsList = httpRequest("GET", base + "/api/claims", null, token);
            assertTrue("GET /api/claims returns JSON array", claimsList.contains("\"claims\""));
        } finally {
            portal.stop();
        }
        assertTrue("WebPortalServer stops cleanly", !portal.isRunning());
    }

    private static String httpRequest(String method, String urlStr, String jsonBody, String token) throws Exception {
        HttpURLConnection conn = (HttpURLConnection) new URL(urlStr).openConnection();
        conn.setRequestMethod(method);
        conn.setConnectTimeout(4000);
        conn.setReadTimeout(4000);
        if (token != null) {
            conn.setRequestProperty("X-Auth-Token", token);
        }
        if (jsonBody != null) {
            conn.setDoOutput(true);
            conn.setRequestProperty("Content-Type", "application/json; charset=UTF-8");
            try (OutputStream os = conn.getOutputStream()) {
                os.write(jsonBody.getBytes(StandardCharsets.UTF_8));
            }
        }
        int status = conn.getResponseCode();
        InputStream stream = status >= 400 ? conn.getErrorStream() : conn.getInputStream();
        String response = readStream(stream);
        conn.disconnect();
        if (status >= 400) {
            throw new IllegalStateException("HTTP " + status + ": " + response);
        }
        return response;
    }

    private static int httpStatus(String method, String urlStr, String jsonBody, String token) throws Exception {
        HttpURLConnection conn = (HttpURLConnection) new URL(urlStr).openConnection();
        conn.setRequestMethod(method);
        conn.setConnectTimeout(4000);
        conn.setReadTimeout(4000);
        if (token != null) {
            conn.setRequestProperty("X-Auth-Token", token);
        }
        if (jsonBody != null) {
            conn.setDoOutput(true);
            conn.setRequestProperty("Content-Type", "application/json; charset=UTF-8");
            try (OutputStream os = conn.getOutputStream()) {
                os.write(jsonBody.getBytes(StandardCharsets.UTF_8));
            }
        }
        int status = conn.getResponseCode();
        readStream(status >= 400 ? conn.getErrorStream() : conn.getInputStream());
        conn.disconnect();
        return status;
    }

    private static String readStream(InputStream stream) throws Exception {
        if (stream == null) {
            return "";
        }
        StringBuilder sb = new StringBuilder();
        try (BufferedReader br = new BufferedReader(new InputStreamReader(stream, StandardCharsets.UTF_8))) {
            String line;
            while ((line = br.readLine()) != null) {
                sb.append(line);
            }
        }
        return sb.toString();
    }

    private static String extractJsonString(String json, String key) {
        String marker = "\"" + key + "\":\"";
        int idx = json.indexOf(marker);
        if (idx < 0) {
            return null;
        }
        int start = idx + marker.length();
        int end = json.indexOf('"', start);
        return end > start ? json.substring(start, end) : null;
    }

    /**
     * Clicks a Swing button while a temporary Swing Timer dismisses any modal JOptionPane
     * dialogs so full interactive GUI flows can be tested without manual intervention.
     */
    private static void clickAndAutoDismissDialogs(final JButton button, final String preferredButtonText) throws Exception {
        final Timer dismisser = new Timer(60, new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                for (Window w : Window.getWindows()) {
                    if (w instanceof JDialog && w.isShowing()) {
                        JDialog dialog = (JDialog) w;
                        JButton target = findButtonByText(dialog, preferredButtonText);
                        if (target == null) {
                            target = findButtonByText(dialog, "OK");
                        }
                        if (target != null) {
                            target.doClick();
                        } else {
                            dialog.dispose();
                        }
                    }
                }
            }
        });
        dismisser.setRepeats(true);
        dismisser.start();
        try {
            SwingUtilities.invokeAndWait(new Runnable() {
                @Override
                public void run() {
                    button.doClick();
                }
            });
        } finally {
            dismisser.stop();
        }
    }

    private static JButton findButtonByText(Container root, String text) {
        ArrayList<JButton> buttons = findComponents(root, JButton.class);
        for (JButton btn : buttons) {
            if (text.equals(btn.getText())) {
                return btn;
            }
        }
        return null;
    }

    private static <T extends Component> ArrayList<T> findComponents(Container root, Class<T> type) {
        ArrayList<T> found = new ArrayList<T>();
        for (Component comp : root.getComponents()) {
            if (type.isInstance(comp)) {
                found.add(type.cast(comp));
            }
            if (comp instanceof Container) {
                found.addAll(findComponents((Container) comp, type));
            }
        }
        return found;
    }

    private static void assertTrue(String name, boolean condition) {
        if (condition) {
            passed++;
            System.out.println("[PASS] " + name);
        } else {
            failed++;
            System.out.println("[FAIL] " + name);
        }
    }

    private static void assertEquals(String name, Object expected, Object actual) {
        boolean eq = (expected == null) ? actual == null : expected.equals(actual);
        if (eq) {
            passed++;
            System.out.println("[PASS] " + name);
        } else {
            failed++;
            System.out.println("[FAIL] " + name + " -> expected: " + expected + ", actual: " + actual);
        }
    }

    private static void assertEquals(String name, double expected, double actual, double delta) {
        if (Math.abs(expected - actual) <= delta) {
            passed++;
            System.out.println("[PASS] " + name + " (" + actual + ")");
        } else {
            failed++;
            System.out.println("[FAIL] " + name + " -> expected: " + expected + ", actual: " + actual);
        }
    }

    private static void deleteAll(File... files) {
        for (File f : files) {
            deleteIfExists(f);
        }
    }

    private static void deleteIfExists(File f) {
        if (f != null && f.exists()) {
            f.delete();
        }
    }

    private static void deleteRecursive(File f) {
        if (f == null || !f.exists()) {
            return;
        }
        if (f.isDirectory()) {
            File[] children = f.listFiles();
            if (children != null) {
                for (File child : children) {
                    deleteRecursive(child);
                }
            }
        }
        f.delete();
    }
}
