
// =========================================================================
// TAB 1 & TAB 2: SUBMIT LOST ITEM & SUBMIT FOUND ITEM
// =========================================================================

private JPanel createLostItemPanel() {
    lostFormPanel = new ReportFormPanel(
            "Submit Lost Item Report",
            "Last Seen Location *",
            "Date Lost (YYYY-MM-DD) *",
            "Owner Note for Finder (Optional)",
            "Submit Lost Report",
            true
    );
    return lostFormPanel.containerPanel;
}

private JPanel createFoundItemPanel() {
    foundFormPanel = new ReportFormPanel(
            "Submit Found Item Report",
            "Found Location *",
            "Date Found (YYYY-MM-DD) *",
            "Current Custody Location (Optional)",
            "Submit Found Report",
            false
    );
    return foundFormPanel.containerPanel;
}

/**
 * Reusable form panel shared by Lost Item and Found Item tabs.
 * Pre-fills reporter details from the logged-in UserAccount while supporting
 * manual edits, quick "Today" date insertion, and "Clear Form".
 */
private class ReportFormPanel {
    private final JPanel containerPanel;
    private final JTextField txtStudentName;
    private final JTextField txtStudentId;
    private final JTextField txtContactInfo;
    private final JTextField txtItemName;
    private final JComboBox<String> cmbCategory;
    private final JTextField txtLocation;
    private final JTextField txtDate;
    private final JTextField txtExtraInfo;
    private final JTextArea txtDescription;
    private final JLabel lblPhotoStatus;
    private final boolean isLostForm;
    private File selectedPhotoFile;

    ReportFormPanel(String heading, String locationLabel, String dateLabel,
                    String extraLabel, String submitBtnLabel, boolean isLostForm) {
        this.isLostForm = isLostForm;
        this.selectedPhotoFile = null;
        this.containerPanel = new JPanel(new BorderLayout(12, 12));
        this.containerPanel.setBackground(ThemePalette.BG_LIGHT);
        this.containerPanel.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));

        JPanel card = ThemePalette.createWhiteCardPanel(new BorderLayout(14, 14));

        JPanel headerPanel = new JPanel(new BorderLayout(2, 4));
        headerPanel.setBackground(ThemePalette.CARD_WHITE);
        JLabel lblHeading = new JLabel(heading);
        lblHeading.setFont(ThemePalette.FONT_SECTION);
        lblHeading.setForeground(ThemePalette.HEADER_NAVY);
        JLabel lblHint = new JLabel(
                "Fields marked with * are required. Your signed-in profile can be filled anytime using 'Use My Profile'.");
        lblHint.setFont(ThemePalette.FONT_BODY);
        lblHint.setForeground(ThemePalette.TEXT_MUTED);
        headerPanel.add(lblHeading, BorderLayout.NORTH);
        headerPanel.add(lblHint, BorderLayout.SOUTH);

        JPanel fieldsPanel = new JPanel(new GridLayout(9, 2, 12, 8));
        fieldsPanel.setBackground(ThemePalette.CARD_WHITE);

        txtStudentName = ThemePalette.createInputField();
        txtStudentId = ThemePalette.createInputField();
        txtContactInfo = ThemePalette.createInputField();
        txtItemName = ThemePalette.createInputField();
        cmbCategory = new JComboBox<String>(ReportManager.ITEM_CATEGORIES);
        ThemePalette.styleComboBox(cmbCategory);
        txtLocation = ThemePalette.createInputField();
        txtDate = ThemePalette.createInputField();
        txtDate.setToolTipText("Enter date in YYYY-MM-DD format, e.g. 2026-12-07");
        txtExtraInfo = ThemePalette.createInputField();

        JPanel locationRow = new JPanel(new BorderLayout(8, 0));
        locationRow.setBackground(ThemePalette.CARD_WHITE);
        locationRow.add(txtLocation, BorderLayout.CENTER);
        final JButton btnPresets = ThemePalette.createOutlineButton("Presets", ThemePalette.SECONDARY_SLATE);
        btnPresets.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                JPopupMenu menu = new JPopupMenu();
                for (int i = 0; i < ReportManager.COMMON_CAMPUS_LOCATIONS.length; i++) {
                    final String loc = ReportManager.COMMON_CAMPUS_LOCATIONS[i];
                    JMenuItem item = new JMenuItem(loc);
                    item.setFont(ThemePalette.FONT_BODY);
                    item.addActionListener(new ActionListener() {
                        @Override
                        public void actionPerformed(ActionEvent evt) {
                            txtLocation.setText(loc);
                        }
                    });
                    menu.add(item);
                }
                menu.show(btnPresets, 0, btnPresets.getHeight());
            }
        });
        locationRow.add(btnPresets, BorderLayout.EAST);

        JPanel dateRow = new JPanel(new BorderLayout(8, 0));
        dateRow.setBackground(ThemePalette.CARD_WHITE);
        dateRow.add(txtDate, BorderLayout.CENTER);
        JButton btnToday = ThemePalette.createOutlineButton("Today", ThemePalette.PRIMARY_BLUE);
        btnToday.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                txtDate.setText(LocalDate.now().toString());
            }
        });
        dateRow.add(btnToday, BorderLayout.EAST);

        JPanel photoRow = new JPanel(new BorderLayout(8, 0));
        photoRow.setBackground(ThemePalette.CARD_WHITE);
        lblPhotoStatus = new JLabel("No photo selected");
        lblPhotoStatus.setFont(ThemePalette.FONT_SMALL);
        lblPhotoStatus.setForeground(ThemePalette.TEXT_MUTED);
        JPanel photoButtons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
        photoButtons.setBackground(ThemePalette.CARD_WHITE);
        JButton btnAttachPhoto = ThemePalette.createOutlineButton("Attach Photo", ThemePalette.PRIMARY_BLUE);
        btnAttachPhoto.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                choosePhotoFile();
            }
        });
        JButton btnClearPhoto = ThemePalette.createOutlineButton("Clear Photo", ThemePalette.SECONDARY_SLATE);
        btnClearPhoto.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                selectedPhotoFile = null;
                lblPhotoStatus.setText("No photo selected");
            }
        });
        photoButtons.add(btnAttachPhoto);
        photoButtons.add(btnClearPhoto);
        photoRow.add(lblPhotoStatus, BorderLayout.CENTER);
        photoRow.add(photoButtons, BorderLayout.EAST);

        fieldsPanel.add(ThemePalette.createFormLabel("Student Name *"));
        fieldsPanel.add(txtStudentName);
        fieldsPanel.add(ThemePalette.createFormLabel("Student ID *"));
        fieldsPanel.add(txtStudentId);
        fieldsPanel.add(ThemePalette.createFormLabel("Contact Information (Optional)"));
        fieldsPanel.add(txtContactInfo);
        fieldsPanel.add(ThemePalette.createFormLabel("Item Name *"));
        fieldsPanel.add(txtItemName);
        fieldsPanel.add(ThemePalette.createFormLabel("Category *"));
        fieldsPanel.add(cmbCategory);
        fieldsPanel.add(ThemePalette.createFormLabel(locationLabel));
        fieldsPanel.add(locationRow);
        fieldsPanel.add(ThemePalette.createFormLabel(dateLabel));
        fieldsPanel.add(dateRow);
        fieldsPanel.add(ThemePalette.createFormLabel(extraLabel));
        fieldsPanel.add(txtExtraInfo);
        fieldsPanel.add(ThemePalette.createFormLabel("Item Photo (Optional)"));
        fieldsPanel.add(photoRow);

        JPanel descPanel = new JPanel(new BorderLayout(8, 6));
        descPanel.setBackground(ThemePalette.CARD_WHITE);
        descPanel.add(ThemePalette.createFormLabel("Description * (Color, brand, distinguishing marks)"), BorderLayout.NORTH);

        txtDescription = new JTextArea(4, 30);
        txtDescription.setFont(ThemePalette.FONT_BODY);
        txtDescription.setLineWrap(true);
        txtDescription.setWrapStyleWord(true);
        txtDescription.setBorder(BorderFactory.createEmptyBorder(6, 8, 6, 8));
        JScrollPane descScroll = ThemePalette.createModernScrollPane(txtDescription);
        descPanel.add(descScroll, BorderLayout.CENTER);

        JPanel formCenter = new JPanel(new BorderLayout(12, 12));
        formCenter.setBackground(ThemePalette.CARD_WHITE);
        formCenter.add(fieldsPanel, BorderLayout.NORTH);
        formCenter.add(descPanel, BorderLayout.CENTER);

        JPanel buttonsPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        buttonsPanel.setBackground(ThemePalette.CARD_WHITE);

        JButton btnUseProfile = ThemePalette.createOutlineButton("Use My Profile", ThemePalette.INDIGO_ACCENT);
        btnUseProfile.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                applyLoggedInProfile();
            }
        });

        JButton btnClear = ThemePalette.createActionButton("Clear Form", ThemePalette.SECONDARY_SLATE);
        btnClear.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                clearForm();
            }
        });

        JButton btnSubmit = ThemePalette.createActionButton(submitBtnLabel, ThemePalette.PRIMARY_BLUE);
        btnSubmit.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                handleSubmit();
            }
        });

        buttonsPanel.add(btnUseProfile);
        buttonsPanel.add(btnClear);
        buttonsPanel.add(btnSubmit);

        card.add(headerPanel, BorderLayout.NORTH);
        card.add(formCenter, BorderLayout.CENTER);
        card.add(buttonsPanel, BorderLayout.SOUTH);

        this.containerPanel.add(card, BorderLayout.CENTER);
        applyLoggedInProfile();
    }

    private void choosePhotoFile() {
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Select Item Photo");
        chooser.setFileFilter(new FileNameExtensionFilter(
                "Image Files (*.png, *.jpg, *.jpeg, *.gif)", "png", "jpg", "jpeg", "gif"));
        if (chooser.showOpenDialog(CampusLostFoundGUI.this) == JFileChooser.APPROVE_OPTION) {
            selectedPhotoFile = chooser.getSelectedFile();
            lblPhotoStatus.setText(selectedPhotoFile.getName());
        }
    }

    private void applyLoggedInProfile() {
        if (currentUser != null) {
            txtStudentName.setText(currentUser.getFullName());
            txtStudentId.setText(currentUser.getUniversityId());
            txtContactInfo.setText(currentUser.getEmail());
        }
    }

    private void handleSubmit() {
        String studentName = txtStudentName.getText();
        String studentId = txtStudentId.getText();
        String contactInfo = txtContactInfo.getText();
        String itemName = txtItemName.getText();
        String category = (String) cmbCategory.getSelectedItem();
        String location = txtLocation.getText();
        String dateText = txtDate.getText();
        String extraInfo = txtExtraInfo.getText();
        String description = txtDescription.getText();

        try {
            ReportManager.validateReportFieldsChecked(
                    studentName, studentId, itemName, category, description, location, dateText
            );

            String prefix = isLostForm ? "LOST" : "FOUND";
            String reportId = reportManager.generateUniqueReportId(prefix);

            // Runtime Polymorphism: parent reference ItemReport stores LostItem or FoundItem
            ItemReport newReport;
            if (isLostForm) {
                newReport = new LostItem(reportId, studentName, studentId, contactInfo,
                        itemName, category, description, location, dateText,
                        ItemReport.STATUS_ACTIVE, extraInfo);
            } else {
                newReport = new FoundItem(reportId, studentName, studentId, contactInfo,
                        itemName, category, description, location, dateText,
                        ItemReport.STATUS_ACTIVE, extraInfo);
            }

            if (selectedPhotoFile != null) {
                String savedPhoto = ItemImageHelper.copyPhotoForReportChecked(selectedPhotoFile, reportId, null);
                newReport.setImagePath(savedPhoto);
            }

            reportManager.addReportChecked(newReport);
            activityLogger.log(
                    currentUser,
                    isLostForm ? "SUBMIT_LOST" : "SUBMIT_FOUND",
                    "Submitted " + reportId + " (" + newReport.getItemName() + " at " + newReport.getLocation() + ")"
            );
            ArrayList<MatchResult> autoMatches = matchEngine.findMatches(newReport, reportManager.getAllReports());
            notificationManager.notifyMatchCandidates(newReport, autoMatches, authManager);

            clearForm();
            refreshAllViews();
            String matchNote = autoMatches.isEmpty()
                    ? ""
                    : "\nInstant Match Alert: " + autoMatches.size()
                    + " potential match(es) detected (>= 50%)!";
            JOptionPane.showMessageDialog(
                    CampusLostFoundGUI.this,
                    newReport.getTypeLabel() + " item report submitted successfully!\nReport ID: "
                            + reportId + matchNote,
                    "Report Submitted",
                    JOptionPane.INFORMATION_MESSAGE
            );
        } catch (InvalidInputException ex) {
            showDomainErrorDialog(ex);
        } catch (DuplicateRecordException ex) {
            showDomainErrorDialog(ex);
        } catch (DataStorageException ex) {
            showDomainErrorDialog(ex);
        }
    }

    private void clearForm() {
        txtStudentName.setText("");
        txtStudentId.setText("");
        txtContactInfo.setText("");
        txtItemName.setText("");
        cmbCategory.setSelectedIndex(0);
        txtLocation.setText("");
        txtDate.setText("");
        txtExtraInfo.setText("");
        txtDescription.setText("");
        selectedPhotoFile = null;
        lblPhotoStatus.setText("No photo selected");
    }
}
