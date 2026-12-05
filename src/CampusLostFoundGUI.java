
    private final ReportManager reportManager;
    private final MatchEngine matchEngine;

    
    private JTabbedPane tabbedPane;
    private JButton[] navButtons;

    private JLabel lblTotalReports;
    private JLabel lblLostItems;
    private JLabel lblFoundItems;
    private JLabel lblResolvedReports;


    private ReportFormPanel lostFormPanel;
    private ReportFormPanel foundFormPanel;

    private DefaultTableModel browseTableModel;
    private JTable browseTable;

  
    private JTextField txtSearchKeyword;
    private JComboBox<String> cmbSearchFilter;
    private JComboBox<String> cmbSearchCategory;
    private DefaultTableModel searchTableModel;
    private JTable searchTable;
    private JLabel lblSearchStatus;

    private JComboBox<String> cmbMatchTargetReport;
    private DefaultTableModel matchTableModel;
    private JTable matchTable;
    private JLabel lblMatchStatus;
    private ArrayList<MatchResult> currentMatchResults;