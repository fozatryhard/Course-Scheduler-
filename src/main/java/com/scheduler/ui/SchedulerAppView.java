package com.scheduler.ui;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import com.scheduler.model.Course;
import com.scheduler.model.TimeSlot;
import com.scheduler.service.SchedulerFacade;

import javafx.animation.FadeTransition;
import javafx.animation.PauseTransition;
import javafx.animation.SequentialTransition;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ListChangeListener;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.SelectionMode;
import javafx.scene.control.Separator;
import javafx.scene.control.Spinner;
import javafx.scene.control.SpinnerValueFactory;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.control.Tooltip;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.RowConstraints;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.util.Duration;

public class SchedulerAppView {
    private static final List<String> WEEK_DAYS = List.of("MON", "TUE", "WED", "THU", "FRI", "SAT", "SUN");
    private static final int DEFAULT_TIMETABLE_START = 7;
    private static final int DEFAULT_TIMETABLE_END = 20;
    private static final int TIMETABLE_CONTEXT_PADDING = 1;
    private static final double TIMETABLE_ROW_HEIGHT = 36;
    private static final double TIMETABLE_HEADER_HEIGHT = 24;
    private static final String[][] SEMESTER_BLOCK_PALETTE = {
            {"rgba(79,70,229,0.42)", "rgba(14,165,233,0.24)", "rgba(129,140,248,0.34)"},
            {"rgba(16,185,129,0.42)", "rgba(45,212,191,0.24)", "rgba(94,234,212,0.34)"},
            {"rgba(245,158,11,0.42)", "rgba(251,191,36,0.24)", "rgba(253,224,71,0.34)"},
            {"rgba(236,72,153,0.42)", "rgba(244,114,182,0.24)", "rgba(249,168,212,0.34)"},
            {"rgba(99,102,241,0.42)", "rgba(168,85,247,0.24)", "rgba(196,181,253,0.34)"},
            {"rgba(239,68,68,0.42)", "rgba(251,113,133,0.24)", "rgba(252,165,165,0.34)"},
            {"rgba(6,182,212,0.42)", "rgba(34,197,94,0.24)", "rgba(103,232,249,0.34)"},
            {"rgba(132,204,22,0.42)", "rgba(16,185,129,0.24)", "rgba(190,242,100,0.34)"}
    };

    private final SchedulerFacade facade;
    private final BorderPane root = new BorderPane();
    private final StackPane pageHolder = new StackPane();
    private final VBox notificationBox = new VBox(10);
    private final Map<String, Node> pages = new LinkedHashMap<>();
    private final Map<String, Button> navButtons = new LinkedHashMap<>();
    private final ObservableList<Course> courseItems = FXCollections.observableArrayList();
    private final ObservableList<String> scheduleSlotItems = FXCollections.observableArrayList();
    private final Map<String, CheckBox> completedCheckBoxes = new LinkedHashMap<>();

    private Label totalCoursesValue;
    private Label totalCreditsValue;
    private Label prerequisiteCountValue;
    private Label conflictPairsValue;
    private Label completedCoursesValue;
    private TextArea dashboardInsightArea;

    private TextField searchField;
    private TableView<Course> courseTable;
    private TextField courseIdField;
    private TextField courseNameField;
    private Spinner<Integer> creditsSpinner;
    private TextField scheduleField;
    private ComboBox<String> scheduleDayCombo;
    private Spinner<Integer> scheduleStartSpinner;
    private Spinner<Integer> scheduleEndSpinner;
    private ListView<String> scheduleSlotsListView;
    private VBox courseTimetableContainer;

    private ComboBox<String> prerequisiteCourseCombo;
    private ComboBox<String> prerequisiteTargetCombo;
    private ListView<String> prerequisiteListView;
    private TextArea prerequisiteOutputArea;

    private ComboBox<String> conflictCourseACombo;
    private ComboBox<String> conflictCourseBCombo;
    private TextArea conflictOutputArea;

    private Spinner<Integer> plannerCreditsSpinner;
    private VBox completedCoursesBox;
    private VBox planResultBox;

    private boolean scheduleSyncLocked;

    public SchedulerAppView(SchedulerFacade facade) {
        this.facade = facade;
        buildLayout();
        refreshAll();
        switchPage("dashboard");
    }

    public Parent getRoot() {
        return root;
    }

    private void buildLayout() {
        root.getStyleClass().add("app-root");
        root.setLeft(buildSidebar());
        root.setCenter(buildContent());
    }

    private Node buildSidebar() {
        VBox sidebar = new VBox(14);
        sidebar.getStyleClass().add("sidebar");
        sidebar.setPadding(new Insets(28, 18, 28, 18));
        sidebar.setPrefWidth(250);

        Label brandTitle = new Label("Smart Course\nScheduler");
        brandTitle.getStyleClass().add("brand-title");

        Label brandSubtitle = new Label("Prerequisite analysis\nand conflict-aware semester planning");
        brandSubtitle.getStyleClass().add("brand-subtitle");

        VBox brandBlock = new VBox(8, brandTitle, brandSubtitle);

        VBox nav = new VBox(10,
                createNavButton("dashboard", "Dashboard", "Overview, stats, quick actions"),
                createNavButton("courses", "Courses", "Manage modules and schedules"),
                createNavButton("prerequisites", "Prerequisites", "Graph edges, cycle, topo order"),
                createNavButton("conflicts", "Conflict Check", "Compare two course schedules"),
                createNavButton("planner", "Semester Plan", "Generate a semester-by-semester plan")
        );

        Region spacer = new Region();
        VBox.setVgrow(spacer, Priority.ALWAYS);

        sidebar.getChildren().addAll(brandBlock, nav, spacer);
        return sidebar;
    }

    private Button createNavButton(String key, String title, String subtitle) {
        Label titleLabel = new Label(title);
        titleLabel.getStyleClass().add("nav-title");
        Label subtitleLabel = new Label(subtitle);
        subtitleLabel.getStyleClass().add("nav-subtitle");
        VBox content = new VBox(2, titleLabel, subtitleLabel);

        Button button = new Button();
        button.setGraphic(content);
        button.setMaxWidth(Double.MAX_VALUE);
        button.setAlignment(Pos.CENTER_LEFT);
        button.getStyleClass().add("nav-button");
        button.setOnAction(event -> switchPage(key));
        navButtons.put(key, button);
        return button;
    }

    private Node buildContent() {
        pageHolder.getStyleClass().add("page-holder");
        pageHolder.getChildren().addAll(
                registerPage("dashboard", buildDashboardPage()),
                registerPage("courses", buildCoursesPage()),
                registerPage("prerequisites", buildPrerequisitePage()),
                registerPage("conflicts", buildConflictPage()),
                registerPage("planner", buildPlannerPage())
        );

        notificationBox.getStyleClass().add("notification-stack");
        notificationBox.setMouseTransparent(true);
        notificationBox.setMaxWidth(380);

        StackPane contentLayer = new StackPane(pageHolder, notificationBox);
        StackPane.setAlignment(notificationBox, Pos.TOP_RIGHT);
        StackPane.setMargin(notificationBox, new Insets(22));
        return contentLayer;
    }

    private Node registerPage(String key, Node node) {
        node.setVisible(false);
        node.setManaged(false);
        pages.put(key, node);
        return node;
    }

    private Node buildDashboardPage() {
        VBox page = createPageContainer("Project Overview", "A cleaner view for your course data, prerequisites, and semester planning.");

        FlowPane statsPane = new FlowPane();
        statsPane.setHgap(16);
        statsPane.setVgap(16);
        statsPane.getChildren().addAll(
                createStatCard("Total Courses", totalCoursesValue = new Label("0"), "Courses in catalog"),
                createStatCard("Total Credits", totalCreditsValue = new Label("0"), "Credits across all courses"),
                createStatCard("Prerequisite Edges", prerequisiteCountValue = new Label("0"), "Graph relationships"),
                createStatCard("Conflict Pairs", conflictPairsValue = new Label("0"), "Detected overlapping pairs"),
                createStatCard("Completed Courses", completedCoursesValue = new Label("0"), "Currently marked complete")
        );

        dashboardInsightArea = createOutputArea();
        dashboardInsightArea.setPrefRowCount(12);

        VBox insightCard = createCard("Live Insights", dashboardInsightArea);

        VBox quickActions = createCard("Quick Actions",
                new VBox(12,
                        createActionButton("Go to Courses", "primary-button", () -> switchPage("courses")),
                        createActionButton("Open Prerequisites", "secondary-button", () -> switchPage("prerequisites")),
                        createActionButton("Generate Semester Plan", "secondary-button", () -> switchPage("planner")),
                        createHintLabel("Tip: select a course row on the Courses page to auto-fill the form for easier editing or removal.")
                )
        );
        quickActions.setPrefWidth(320);

        HBox bottom = new HBox(16, insightCard, quickActions);
        HBox.setHgrow(insightCard, Priority.ALWAYS);

        page.getChildren().addAll(statsPane, bottom);
        return wrapPageInScroll(page);
    }

    private Node buildCoursesPage() {
        VBox page = createPageContainer("Course Manager", "Create or edit a course at the top, review the full catalog in the middle, and verify the timetable preview below.");
        page.getStyleClass().add("course-manager-page");

        courseIdField = new TextField();
        courseIdField.setPromptText("Example: CS301");

        courseNameField = new TextField();
        courseNameField.setPromptText("Example: Operating Systems");

        creditsSpinner = new Spinner<>();
        creditsSpinner.setValueFactory(new SpinnerValueFactory.IntegerSpinnerValueFactory(1, 10, 3));
        creditsSpinner.setEditable(true);

        scheduleField = new TextField();
        scheduleField.setPromptText("Example: MON 9-11, WED 9-10");
        scheduleField.setTooltip(new Tooltip("You can type manually or use the timetable builder below."));
        scheduleField.textProperty().addListener((obs, oldValue, newValue) -> syncScheduleBuilderFromText(newValue));

        scheduleDayCombo = new ComboBox<>(FXCollections.observableArrayList(WEEK_DAYS));
        scheduleDayCombo.setPromptText("Day");
        scheduleDayCombo.setValue("MON");

        scheduleStartSpinner = new Spinner<>();
        scheduleStartSpinner.setValueFactory(new SpinnerValueFactory.IntegerSpinnerValueFactory(0, 23, 9));
        scheduleStartSpinner.setEditable(true);

        scheduleEndSpinner = new Spinner<>();
        scheduleEndSpinner.setValueFactory(new SpinnerValueFactory.IntegerSpinnerValueFactory(1, 24, 11));
        scheduleEndSpinner.setEditable(true);

        Button addSlotButton = createActionButton("Add Slot", "primary-button", this::addScheduleSlotFromBuilder);
        Button removeSlotButton = createActionButton("Remove Slot", "secondary-button", this::removeSelectedScheduleSlot);
        Button clearTimetableButton = createActionButton("Clear Timetable", "secondary-button", this::clearScheduleBuilder);

        scheduleSlotsListView = new ListView<>(scheduleSlotItems);
        scheduleSlotsListView.getStyleClass().addAll("modern-list", "compact-list");
        scheduleSlotsListView.setPrefHeight(92);
        scheduleSlotsListView.setFixedCellSize(32);

        courseTimetableContainer = new VBox();
        courseTimetableContainer.getStyleClass().addAll("timetable-container", "manager-preview-container");

        scheduleSlotItems.addListener((ListChangeListener<String>) change -> {
            if (!scheduleSyncLocked) {
                updateScheduleFieldFromBuilder();
                renderCourseSchedulePreviewFromStrings(scheduleSlotItems);
            }
        });
        renderCourseSchedulePreviewFromStrings(scheduleSlotItems);

        VBox idFieldBox = new VBox(6, createFieldLabel("Course ID"), courseIdField);
        VBox nameFieldBox = new VBox(6, createFieldLabel("Course Name"), courseNameField);
        VBox creditsFieldBox = new VBox(6, createFieldLabel("Credits"), creditsSpinner);
        idFieldBox.getStyleClass().add("inline-field-group");
        nameFieldBox.getStyleClass().add("inline-field-group");
        creditsFieldBox.getStyleClass().add("inline-field-group");
        HBox.setHgrow(idFieldBox, Priority.SOMETIMES);
        HBox.setHgrow(nameFieldBox, Priority.ALWAYS);
        creditsFieldBox.setPrefWidth(120);
        creditsFieldBox.setMinWidth(110);

        HBox topFieldsRow = new HBox(14, idFieldBox, nameFieldBox, creditsFieldBox);
        topFieldsRow.getStyleClass().add("course-form-top-row");

        VBox scheduleFieldBox = new VBox(6, createFieldLabel("Schedule"), scheduleField);
        scheduleFieldBox.getStyleClass().add("course-form-block");

        VBox dayBox = new VBox(6, createFieldLabel("Day"), scheduleDayCombo);
        VBox startBox = new VBox(6, createFieldLabel("Start"), scheduleStartSpinner);
        VBox endBox = new VBox(6, createFieldLabel("End"), scheduleEndSpinner);
        dayBox.getStyleClass().add("builder-field-group");
        startBox.getStyleClass().add("builder-field-group");
        endBox.getStyleClass().add("builder-field-group");
        dayBox.setPrefWidth(140);
        startBox.setPrefWidth(120);
        endBox.setPrefWidth(120);

        FlowPane builderInputRow = new FlowPane(12, 12, dayBox, startBox, endBox);
        builderInputRow.getStyleClass().add("builder-input-row");

        FlowPane builderActionRow = new FlowPane(10, 10, addSlotButton, removeSlotButton, clearTimetableButton);
        builderActionRow.getStyleClass().add("builder-action-row");

        VBox selectedSlotsBox = new VBox(8,
                createFieldLabel("Selected slots"),
                scheduleSlotsListView,
                createHintLabel("This list and the preview below always reflect the course currently selected in the form.")
        );
        selectedSlotsBox.getStyleClass().add("course-form-block");

        Button addButton = createActionButton("Add Course", "primary-button", this::addCourse);
        Button resetButton = createActionButton("Reset Form", "secondary-button", this::clearCourseForm);
        HBox formButtons = new HBox(10, addButton, resetButton);
        formButtons.getStyleClass().add("form-button-row");

        VBox formContent = new VBox(14,
                topFieldsRow,
                scheduleFieldBox,
                new VBox(8, createFieldLabel("Timetable Builder"), builderInputRow, builderActionRow),
                selectedSlotsBox,
                formButtons
        );
        formContent.getStyleClass().add("course-form-content");
        VBox formCard = createCard("Create / Edit Course", formContent);
        formCard.getStyleClass().addAll("course-manager-card", "course-form-card-wide");

        HBox toolbar = new HBox(12);
        searchField = new TextField();
        searchField.setPromptText("Search by course ID or name...");
        searchField.getStyleClass().add("glass-field");
        searchField.textProperty().addListener((obs, oldVal, newVal) -> refreshCourseTable());
        HBox.setHgrow(searchField, Priority.ALWAYS);

        Button clearSearchButton = createActionButton("Clear Search", "secondary-button", () -> {
            searchField.clear();
            refreshCourseTable();
        });

        Button removeSelectedButton = createActionButton("Remove Selected", "danger-button", this::removeSelectedCourse);
        toolbar.getChildren().addAll(searchField, clearSearchButton, removeSelectedButton);
        toolbar.getStyleClass().add("course-toolbar");

        courseTable = new TableView<>(courseItems);
        courseTable.getStyleClass().add("modern-table");
        courseTable.getSelectionModel().setSelectionMode(SelectionMode.SINGLE);
        courseTable.setColumnResizePolicy(TableView.UNCONSTRAINED_RESIZE_POLICY);
        courseTable.setTableMenuButtonVisible(true);

        TableColumn<Course, String> idColumn = new TableColumn<>("Course ID");
        idColumn.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getId()));
        idColumn.setPrefWidth(110);
        idColumn.setMinWidth(98);

        TableColumn<Course, String> nameColumn = new TableColumn<>("Course Name");
        nameColumn.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getName()));
        nameColumn.setPrefWidth(290);
        nameColumn.setMinWidth(240);
        nameColumn.setCellFactory(column -> createTooltipTableCell());

        TableColumn<Course, Number> creditsColumn = new TableColumn<>("Credits");
        creditsColumn.setCellValueFactory(data -> new SimpleIntegerProperty(data.getValue().getCredits()));
        creditsColumn.setPrefWidth(88);
        creditsColumn.setMinWidth(78);

        TableColumn<Course, String> timeColumn = new TableColumn<>("Schedule");
        timeColumn.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getTimeSlotsText()));
        timeColumn.setPrefWidth(320);
        timeColumn.setMinWidth(260);
        timeColumn.setCellFactory(column -> createTooltipTableCell());

        TableColumn<Course, String> prerequisiteColumn = new TableColumn<>("Prerequisites");
        prerequisiteColumn.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getPrerequisitesText()));
        prerequisiteColumn.setPrefWidth(250);
        prerequisiteColumn.setMinWidth(220);
        prerequisiteColumn.setCellFactory(column -> createTooltipTableCell());

        courseTable.getColumns().setAll(List.of(idColumn, nameColumn, creditsColumn, timeColumn, prerequisiteColumn));
        courseTable.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, selected) -> populateCourseForm(selected));
        courseTable.setPlaceholder(createHintLabel("No courses match the current search."));
        courseTable.setMinHeight(360);
        courseTable.setPrefHeight(420);
        courseTable.setFixedCellSize(40);

        VBox tableContent = new VBox(14, toolbar, courseTable, createHintLabel("Tip: drag column borders if you want to widen a column, or use the table's own horizontal scrollbar when data is longer than the viewport."));
        tableContent.getStyleClass().add("course-table-content");
        VBox.setVgrow(courseTable, Priority.ALWAYS);
        VBox tableCard = createCard("Course Catalog", tableContent);
        tableCard.getStyleClass().addAll("course-manager-card", "stretch-card");

        VBox previewContent = new VBox(10,
                createHintLabel("Weekly preview for the course currently shown in the form."),
                courseTimetableContainer
        );
        previewContent.getStyleClass().add("course-preview-content");
        VBox previewCard = createCard("Course Timetable Preview", previewContent);
        previewCard.getStyleClass().addAll("course-manager-card", "course-preview-card");

        page.getChildren().addAll(formCard, tableCard, previewCard);
        VBox.setVgrow(tableCard, Priority.ALWAYS);
        return wrapPageInScroll(page);
    }

    private Node buildPrerequisitePage() {
        VBox page = createPageContainer("Prerequisite Graph", "Manage graph edges, detect cycles, and review topological ordering.");

        prerequisiteCourseCombo = new ComboBox<>();
        prerequisiteCourseCombo.setPromptText("Target course");
        prerequisiteTargetCombo = new ComboBox<>();
        prerequisiteTargetCombo.setPromptText("Prerequisite course");

        Button addEdgeButton = createActionButton("Add Prerequisite", "primary-button", this::addPrerequisite);
        Button detectCycleButton = createActionButton("Detect Cycle", "secondary-button", this::detectCycle);
        Button topoButton = createActionButton("Show Topological Order", "secondary-button", this::showTopologicalOrder);

        VBox actions = createCard("Graph Actions",
                new VBox(12,
                        createFieldLabel("Target course"), prerequisiteCourseCombo,
                        createFieldLabel("Prerequisite course"), prerequisiteTargetCombo,
                        addEdgeButton,
                        new Separator(),
                        detectCycleButton,
                        topoButton,
                        createHintLabel("Direction shown below is prerequisite -> target course.")
                ));
        actions.setPrefWidth(320);

        prerequisiteListView = new ListView<>();
        prerequisiteListView.getStyleClass().add("modern-list");
        VBox relationCard = createCard("Current Relationships", prerequisiteListView);
        VBox.setVgrow(prerequisiteListView, Priority.ALWAYS);

        prerequisiteOutputArea = createOutputArea();
        prerequisiteOutputArea.setPrefRowCount(12);
        VBox outputCard = createCard("Analysis Output", prerequisiteOutputArea);

        HBox lower = new HBox(16, relationCard, outputCard);
        HBox.setHgrow(relationCard, Priority.ALWAYS);
        HBox.setHgrow(outputCard, Priority.ALWAYS);

        page.getChildren().addAll(new HBox(16, actions, lower));
        HBox.setHgrow(lower, Priority.ALWAYS);
        return wrapPageInScroll(page);
    }

    private Node buildConflictPage() {
        VBox page = createPageContainer("Conflict Check", "Compare two courses and inspect every overlapping time slot.");

        conflictCourseACombo = new ComboBox<>();
        conflictCourseACombo.setPromptText("First course");
        conflictCourseBCombo = new ComboBox<>();
        conflictCourseBCombo.setPromptText("Second course");

        Button checkButton = createActionButton("Check Conflict", "primary-button", this::checkConflict);

        VBox controls = createCard("Compare Courses",
                new VBox(12,
                        createFieldLabel("Course A"), conflictCourseACombo,
                        createFieldLabel("Course B"), conflictCourseBCombo,
                        checkButton,
                        createHintLabel("Choose any two courses in the current catalog.")
                ));
        controls.setPrefWidth(320);

        conflictOutputArea = createOutputArea();
        conflictOutputArea.setPrefRowCount(16);
        VBox outputCard = createCard("Conflict Result", conflictOutputArea);
        HBox.setHgrow(outputCard, Priority.ALWAYS);

        page.getChildren().addAll(new HBox(16, controls, outputCard));
        return wrapPageInScroll(page);
    }

    private Node buildPlannerPage() {
        VBox page = createPageContainer("Semester Planner", "Generate a conflict-aware semester plan based on completed courses and credit limits.");

        plannerCreditsSpinner = new Spinner<>();
        plannerCreditsSpinner.setValueFactory(new SpinnerValueFactory.IntegerSpinnerValueFactory(8, 24, 18));
        plannerCreditsSpinner.setEditable(true);

        completedCoursesBox = new VBox(8);
        ScrollPane completedScroll = new ScrollPane(completedCoursesBox);
        completedScroll.setFitToWidth(true);
        completedScroll.getStyleClass().add("list-scroll");
        completedScroll.setPrefViewportHeight(360);

        Button generateButton = createActionButton("Generate Plan", "primary-button", this::generatePlan);
        Button restoreButton = createActionButton("Restore Saved Completed Courses", "secondary-button", this::restoreCompletedSelection);

        VBox controls = createCard("Planner Inputs",
                new VBox(12,
                        createFieldLabel("Max credits per semester"), plannerCreditsSpinner,
                        createFieldLabel("Completed courses"), completedScroll,
                        generateButton,
                        restoreButton,
                        createHintLabel("Each semester is treated like a 6-month study block. The planner keeps prerequisite order and avoids schedule conflicts inside one shared timetable.")
                ));
        controls.setPrefWidth(360);

        planResultBox = new VBox(16);
        ScrollPane planScroll = new ScrollPane(planResultBox);
        planScroll.setFitToWidth(true);
        planScroll.getStyleClass().add("list-scroll");
        VBox resultCard = createCard("Generated Plan", planScroll);
        HBox.setHgrow(resultCard, Priority.ALWAYS);

        page.getChildren().addAll(new HBox(16, controls, resultCard));
        return wrapPageInScroll(page);
    }

    private VBox createPageContainer(String title, String subtitle) {
        VBox page = new VBox(18);
        page.getStyleClass().add("page");
        page.setPadding(new Insets(28));

        Label titleLabel = new Label(title);
        titleLabel.getStyleClass().add("page-title");
        Label subtitleLabel = new Label(subtitle);
        subtitleLabel.getStyleClass().add("page-subtitle");

        page.getChildren().addAll(titleLabel, subtitleLabel);
        return page;
    }

    private ScrollPane wrapPageInScroll(Node content) {
        ScrollPane scrollPane = new ScrollPane(content);
        scrollPane.setFitToWidth(true);
        scrollPane.setPannable(true);
        scrollPane.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        scrollPane.setVbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);
        scrollPane.getStyleClass().add("page-scroll");
        return scrollPane;
    }

    private VBox createCard(String title, Node content) {
        VBox card = new VBox(14);
        card.getStyleClass().add("card");
        card.setPadding(new Insets(18));

        Label titleLabel = new Label(title);
        titleLabel.getStyleClass().add("card-title");

        VBox.setVgrow(content, Priority.ALWAYS);
        card.getChildren().addAll(titleLabel, content);
        return card;
    }

    private VBox createStatCard(String title, Label valueLabel, String subtitle) {
        valueLabel.getStyleClass().add("stat-value");
        Label titleLabel = new Label(title);
        titleLabel.getStyleClass().add("stat-title");
        Label subtitleLabel = new Label(subtitle);
        subtitleLabel.getStyleClass().add("stat-subtitle");

        VBox card = new VBox(10, titleLabel, valueLabel, subtitleLabel);
        card.getStyleClass().addAll("card", "stat-card");
        card.setPrefWidth(220);
        card.setPadding(new Insets(18));
        return card;
    }

    private TextArea createOutputArea() {
        TextArea area = new TextArea();
        area.setEditable(false);
        area.setWrapText(true);
        area.getStyleClass().add("output-area");
        return area;
    }

    private Label createFieldLabel(String text) {
        Label label = new Label(text);
        label.getStyleClass().add("field-label");
        return label;
    }

    private Label createHintLabel(String text) {
        Label label = new Label(text);
        label.getStyleClass().add("hint-label");
        label.setWrapText(true);
        return label;
    }

    private Button createActionButton(String text, String styleClass, Runnable action) {
        Button button = new Button(text);
        button.getStyleClass().addAll("action-button", styleClass);
        button.setOnAction(event -> action.run());
        return button;
    }

    private TableCell<Course, String> createTooltipTableCell() {
        return new TableCell<>() {
            private final Tooltip tooltip = new Tooltip();

            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null || item.isBlank()) {
                    setText(null);
                    setTooltip(null);
                } else {
                    setText(item);
                    tooltip.setText(item);
                    setTooltip(tooltip);
                }
            }
        };
    }

    private void switchPage(String key) {
        pages.forEach((pageKey, node) -> {
            boolean active = pageKey.equals(key);
            node.setVisible(active);
            node.setManaged(active);
        });

        navButtons.forEach((pageKey, button) -> {
            if (pageKey.equals(key)) {
                if (!button.getStyleClass().contains("nav-button-active")) {
                    button.getStyleClass().add("nav-button-active");
                }
            } else {
                button.getStyleClass().remove("nav-button-active");
            }
        });
    }

    private void refreshAll() {
        refreshCourseTable();
        refreshCombos();
        refreshPrerequisiteList();
        refreshCompletedCourseChecks();
        refreshStats();
        refreshDashboardInsights();
    }

    private void refreshCourseTable() {
        String query = searchField == null ? "" : searchField.getText();
        courseItems.setAll(facade.searchCourses(query));
    }

    private void refreshCombos() {
        ObservableList<String> ids = FXCollections.observableArrayList(facade.getCourseIds());
        if (prerequisiteCourseCombo != null) prerequisiteCourseCombo.setItems(ids);
        if (prerequisiteTargetCombo != null) prerequisiteTargetCombo.setItems(ids);
        if (conflictCourseACombo != null) conflictCourseACombo.setItems(ids);
        if (conflictCourseBCombo != null) conflictCourseBCombo.setItems(ids);
    }

    private void refreshPrerequisiteList() {
        if (prerequisiteListView != null) {
            prerequisiteListView.setItems(FXCollections.observableArrayList(facade.getAllPrerequisiteLines()));
        }
    }

    private void refreshCompletedCourseChecks() {
        if (completedCoursesBox == null) {
            return;
        }

        Set<String> selected = new LinkedHashSet<>();
        completedCheckBoxes.forEach((id, checkbox) -> {
            if (checkbox.isSelected()) {
                selected.add(id);
            }
        });
        if (selected.isEmpty()) {
            selected.addAll(facade.getCompletedCourses());
        }

        completedCheckBoxes.clear();
        completedCoursesBox.getChildren().clear();

        for (Course course : facade.getAllCourses()) {
            CheckBox box = new CheckBox(course.getId() + " - " + course.getName());
            box.getStyleClass().add("modern-check");
            box.setSelected(selected.contains(course.getId()));
            box.selectedProperty().addListener((obs, oldVal, newVal) -> {
                refreshStats();
                refreshDashboardInsights();
            });
            completedCheckBoxes.put(course.getId(), box);
            completedCoursesBox.getChildren().add(box);
        }
    }

    private void refreshStats() {
        totalCoursesValue.setText(String.valueOf(facade.getTotalCourseCount()));
        totalCreditsValue.setText(String.valueOf(facade.getTotalCredits()));
        prerequisiteCountValue.setText(String.valueOf(facade.getPrerequisiteCount()));
        conflictPairsValue.setText(String.valueOf(facade.countConflictingPairs()));
        completedCoursesValue.setText(String.valueOf(getSelectedCompletedCourses().size()));
    }

    private void refreshDashboardInsights() {
        if (dashboardInsightArea == null) {
            return;
        }

        List<String> cycle = facade.getCyclePath();
        StringBuilder builder = new StringBuilder();
        if (cycle.isEmpty()) {
            builder.append("✔ No prerequisite cycle detected.\n\n");
        } else {
            builder.append("⚠ Cycle detected: ").append(String.join(" -> ", cycle)).append("\n\n");
        }

        try {
            List<String> order = facade.getTopologicalOrder();
            builder.append("Topological order preview:\n");
            for (int i = 0; i < Math.min(order.size(), 7); i++) {
                Course course = facade.getCourseById(order.get(i));
                builder.append(i + 1)
                        .append(". ")
                        .append(course.getId())
                        .append(" - ")
                        .append(course.getName())
                        .append("\n");
            }
            if (order.size() > 7) {
                builder.append("... and ").append(order.size() - 7).append(" more course(s).\n");
            }
        } catch (IllegalStateException ex) {
            builder.append("Cannot show topological order: ").append(ex.getMessage()).append("\n");
        }

        builder.append("\nSelected completed courses: ")
                .append(getSelectedCompletedCourses().stream().sorted().collect(Collectors.joining(", ")));

        dashboardInsightArea.setText(builder.toString());
    }

    private void populateCourseForm(Course course) {
        if (course == null) {
            return;
        }
        courseIdField.setText(course.getId());
        courseNameField.setText(course.getName());
        creditsSpinner.getValueFactory().setValue(course.getCredits());
        setScheduleSlotsFromModel(course.getTimeSlots());
    }

    private void addCourse() {
        try {
            boolean added = facade.addCourse(
                    courseIdField.getText(),
                    courseNameField.getText(),
                    creditsSpinner.getValue(),
                    scheduleField.getText()
            );
            if (!added) {
                showAlert(Alert.AlertType.WARNING, "Course Exists", "A course with that ID already exists.");
                return;
            }
            clearCourseForm();
            refreshAll();
            showAlert(Alert.AlertType.INFORMATION, "Success", "Course added successfully.");
        } catch (Exception ex) {
            showAlert(Alert.AlertType.ERROR, "Add Course Failed", ex.getMessage());
        }
    }

    private void removeSelectedCourse() {
        Course selected = courseTable.getSelectionModel().getSelectedItem();
        String courseId = selected != null ? selected.getId() : courseIdField.getText();
        if (courseId == null || courseId.trim().isEmpty()) {
            showAlert(Alert.AlertType.WARNING, "No Course Selected", "Select a course row or enter a course ID.");
            return;
        }

        boolean removed = facade.removeCourse(courseId);
        if (removed) {
            clearCourseForm();
            refreshAll();
            showAlert(Alert.AlertType.INFORMATION, "Removed", "Course removed successfully.");
        } else {
            showAlert(Alert.AlertType.WARNING, "Not Found", "Could not find that course ID.");
        }
    }

    private void clearCourseForm() {
        courseIdField.clear();
        courseNameField.clear();
        creditsSpinner.getValueFactory().setValue(3);
        clearScheduleBuilder();
        if (courseTable != null) {
            courseTable.getSelectionModel().clearSelection();
        }
    }

    private void addPrerequisite() {
        String target = prerequisiteCourseCombo.getValue();
        String prerequisite = prerequisiteTargetCombo.getValue();

        if (target == null || prerequisite == null) {
            showAlert(Alert.AlertType.WARNING, "Missing Input", "Choose both target and prerequisite course.");
            return;
        }

        try {
            facade.addPrerequisite(target, prerequisite);
            refreshAll();
            prerequisiteOutputArea.setText("Added prerequisite: " + prerequisite + " -> " + target);
        } catch (Exception ex) {
            showAlert(Alert.AlertType.ERROR, "Add Prerequisite Failed", ex.getMessage());
        }
    }

    private void detectCycle() {
        List<String> cycle = facade.getCyclePath();
        if (cycle.isEmpty()) {
            prerequisiteOutputArea.setText("No cycle detected in the prerequisite graph.");
        } else {
            prerequisiteOutputArea.setText("Cycle detected:\n" + String.join(" -> ", cycle));
        }
        refreshDashboardInsights();
    }

    private void showTopologicalOrder() {
        try {
            List<String> order = facade.getTopologicalOrder();
            StringBuilder builder = new StringBuilder("Topological order:\n\n");
            for (int i = 0; i < order.size(); i++) {
                Course course = facade.getCourseById(order.get(i));
                builder.append(i + 1)
                        .append(". ")
                        .append(course.getId())
                        .append(" - ")
                        .append(course.getName())
                        .append("\n");
            }
            prerequisiteOutputArea.setText(builder.toString());
            refreshDashboardInsights();
        } catch (Exception ex) {
            showAlert(Alert.AlertType.ERROR, "Topological Sort Failed", ex.getMessage());
        }
    }

    private void checkConflict() {
        String courseA = conflictCourseACombo.getValue();
        String courseB = conflictCourseBCombo.getValue();
        if (courseA == null || courseB == null) {
            showAlert(Alert.AlertType.WARNING, "Missing Input", "Choose both courses before checking.");
            return;
        }
        try {
            boolean conflict = facade.hasConflict(courseA, courseB);
            if (!conflict) {
                conflictOutputArea.setText("No conflict detected between " + courseA + " and " + courseB + ".");
                return;
            }
            List<String> details = facade.getConflictDetails(courseA, courseB);
            conflictOutputArea.setText("Conflict detected:\n\n" + String.join("\n", details));
        } catch (Exception ex) {
            showAlert(Alert.AlertType.ERROR, "Conflict Check Failed", ex.getMessage());
        }
    }

    private void generatePlan() {
        try {
            Set<String> completed = getSelectedCompletedCourses();
            List<List<Course>> plan = facade.generatePlan(plannerCreditsSpinner.getValue(), completed);
            refreshStats();
            refreshDashboardInsights();
            renderPlan(plan);
        } catch (Exception ex) {
            showAlert(Alert.AlertType.ERROR, "Planner Failed", ex.getMessage());
        }
    }

    private void restoreCompletedSelection() {
        Set<String> completed = facade.getCompletedCourses();
        completedCheckBoxes.forEach((id, checkbox) -> checkbox.setSelected(completed.contains(id)));
        refreshStats();
        refreshDashboardInsights();
    }

    private Set<String> getSelectedCompletedCourses() {
        Set<String> selected = new LinkedHashSet<>();
        completedCheckBoxes.forEach((id, checkbox) -> {
            if (checkbox.isSelected()) {
                selected.add(id);
            }
        });
        return facade.normalizeCompletedSelections(selected);
    }

    private void renderPlan(List<List<Course>> plan) {
        planResultBox.getChildren().clear();
        if (plan.isEmpty()) {
            planResultBox.getChildren().add(createHintLabel("No remaining course needs planning."));
            return;
        }

        for (int i = 0; i < plan.size(); i++) {
            List<Course> semester = plan.get(i);
            int totalCredits = semester.stream().mapToInt(Course::getCredits).sum();
            int monthStart = i * 6 + 1;
            int monthEnd = monthStart + 5;

            VBox combinedTimetable = new VBox(8,
                    createFieldLabel("Combined weekly timetable"),
                    createHintLabel("All courses in this semester are merged into one timetable so you can review the arrangement faster."),
                    createSemesterTimetable(semester)
            );
            combinedTimetable.getStyleClass().add("semester-timetable-section");

            VBox courseSummary = new VBox(10);
            courseSummary.getStyleClass().add("semester-summary");
            Label summaryTitle = new Label("Course list for this semester");
            summaryTitle.getStyleClass().add("summary-title");
            courseSummary.getChildren().add(summaryTitle);

            for (Course course : semester) {
                Label line = new Label(course.getId() + " • " + course.getName() + " • " + course.getCredits() + " credits");
                line.getStyleClass().add("plan-line");
                Label detail = new Label(course.getTimeSlotsText());
                detail.getStyleClass().add("plan-detail");
                VBox block = new VBox(2, line, detail);
                block.getStyleClass().add("plan-course-chip");
                courseSummary.getChildren().add(block);
            }

            VBox semesterContent = new VBox(14, combinedTimetable, courseSummary);
            VBox semesterCard = createCard("Semester " + (i + 1) + " · Months " + monthStart + "-" + monthEnd + " · " + totalCredits + " credits", semesterContent);
            semesterCard.getStyleClass().add("planner-semester-card");
            planResultBox.getChildren().add(semesterCard);
        }
    }

    private void addScheduleSlotFromBuilder() {
        String day = scheduleDayCombo.getValue();
        Integer start = scheduleStartSpinner.getValue();
        Integer end = scheduleEndSpinner.getValue();

        if (day == null || start == null || end == null) {
            showAlert(Alert.AlertType.WARNING, "Missing Slot Data", "Choose the day, start hour, and end hour first.");
            return;
        }
        if (start >= end) {
            showAlert(Alert.AlertType.WARNING, "Invalid Time Range", "End hour must be greater than start hour.");
            return;
        }

        try {
            TimeSlot slot = new TimeSlot(day, start, end);
            String normalized = formatCompactSlot(slot);
            if (scheduleSlotItems.contains(normalized)) {
                showAlert(Alert.AlertType.WARNING, "Duplicate Slot", "This time slot is already in the timetable.");
                return;
            }
            scheduleSlotItems.add(normalized);
            sortScheduleSlotItems();
            renderCourseSchedulePreviewFromStrings(scheduleSlotItems);
        } catch (Exception ex) {
            showAlert(Alert.AlertType.ERROR, "Slot Failed", ex.getMessage());
        }
    }

    private void removeSelectedScheduleSlot() {
        String selected = scheduleSlotsListView.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert(Alert.AlertType.WARNING, "No Slot Selected", "Select a time slot in the timetable list to remove it.");
            return;
        }
        scheduleSlotItems.remove(selected);
        renderCourseSchedulePreviewFromStrings(scheduleSlotItems);
    }

    private void clearScheduleBuilder() {
        setScheduleSlotsFromText("");
    }

    private void syncScheduleBuilderFromText(String text) {
        if (scheduleSyncLocked) {
            return;
        }
        setScheduleSlotsFromText(text);
    }

    private void setScheduleSlotsFromText(String rawText) {
        scheduleSyncLocked = true;
        try {
            if (rawText == null || rawText.trim().isEmpty()) {
                scheduleSlotItems.clear();
                scheduleField.clear();
                renderCourseSchedulePreviewFromStrings(scheduleSlotItems);
                return;
            }
            List<TimeSlot> slots = TimeSlot.parseList(rawText);
            scheduleSlotItems.setAll(slots.stream()
                    .sorted(Comparator.comparingInt((TimeSlot slot) -> WEEK_DAYS.indexOf(slot.getDayOfWeek()))
                            .thenComparingInt(TimeSlot::getStartHour))
                    .map(this::formatCompactSlot)
                    .collect(Collectors.toList()));
            scheduleField.setText(scheduleSlotItems.stream().collect(Collectors.joining(", ")));
            renderCourseSchedulePreviewFromStrings(scheduleSlotItems);
        } catch (Exception ex) {
            renderCourseSchedulePreviewFromStrings(scheduleSlotItems);
        } finally {
            scheduleSyncLocked = false;
        }
    }

    private void setScheduleSlotsFromModel(List<TimeSlot> slots) {
        scheduleSyncLocked = true;
        try {
            if (slots == null || slots.isEmpty()) {
                scheduleSlotItems.clear();
                scheduleField.clear();
            } else {
                scheduleSlotItems.setAll(slots.stream()
                        .sorted(Comparator.comparingInt((TimeSlot slot) -> WEEK_DAYS.indexOf(slot.getDayOfWeek()))
                                .thenComparingInt(TimeSlot::getStartHour))
                        .map(this::formatCompactSlot)
                        .collect(Collectors.toList()));
                scheduleField.setText(scheduleSlotItems.stream().collect(Collectors.joining(", ")));
            }
            renderCourseSchedulePreviewFromStrings(scheduleSlotItems);
        } finally {
            scheduleSyncLocked = false;
        }
    }

    private void updateScheduleFieldFromBuilder() {
        scheduleSyncLocked = true;
        try {
            scheduleField.setText(scheduleSlotItems.stream().collect(Collectors.joining(", ")));
        } finally {
            scheduleSyncLocked = false;
        }
    }

    private void sortScheduleSlotItems() {
        List<String> sorted = new ArrayList<>(scheduleSlotItems);
        sorted.sort(Comparator
                .comparingInt((String value) -> parseTimeSlotQuietly(value).map(slot -> WEEK_DAYS.indexOf(slot.getDayOfWeek())).orElse(99))
                .thenComparingInt(value -> parseTimeSlotQuietly(value).map(TimeSlot::getStartHour).orElse(99))
                .thenComparing(value -> value));
        scheduleSlotItems.setAll(sorted);
    }

    private java.util.Optional<TimeSlot> parseTimeSlotQuietly(String raw) {
        try {
            return java.util.Optional.of(TimeSlot.parseList(raw).get(0));
        } catch (Exception ex) {
            return java.util.Optional.empty();
        }
    }

    private String formatCompactSlot(TimeSlot slot) {
        return slot.getDayOfWeek() + " " + slot.getStartHour() + "-" + slot.getEndHour();
    }

    private void renderCourseSchedulePreviewFromStrings(List<String> rawSlots) {
        List<TimetableBlock> blocks = new ArrayList<>();
        for (String raw : rawSlots) {
            parseTimeSlotQuietly(raw).ifPresent(slot -> blocks.add(new TimetableBlock(
                    slot.getDayOfWeek(),
                    slot.getStartHour(),
                    slot.getEndHour(),
                    slot.getDayOfWeek(),
                    slot.getStartHour() + ":00 - " + slot.getEndHour() + ":00",
                    "preview-timetable-block",
                    null
            )));
        }

        courseTimetableContainer.getChildren().setAll(
                createHintLabel(blocks.isEmpty() ? "No schedule selected yet." : "Live timetable preview"),
                buildTimetableGrid(blocks)
        );
    }

    private String buildSemesterBlockStyle(Course course) {
        String key = (course.getId() + "|" + course.getName()).toUpperCase();
        int paletteIndex = Math.floorMod(key.hashCode(), SEMESTER_BLOCK_PALETTE.length);
        String[] palette = SEMESTER_BLOCK_PALETTE[paletteIndex];
        return String.format(
                "-fx-background-color: linear-gradient(to bottom right, %s, %s); -fx-border-color: %s;",
                palette[0], palette[1], palette[2]
        );
    }

    private Node createSemesterTimetable(List<Course> courses) {
        List<TimetableBlock> blocks = new ArrayList<>();
        for (Course course : courses) {
            for (TimeSlot slot : course.getTimeSlots()) {
                blocks.add(new TimetableBlock(
                        slot.getDayOfWeek(),
                        slot.getStartHour(),
                        slot.getEndHour(),
                        course.getId(),
                        course.getName(),
                        "semester-timetable-block",
                        buildSemesterBlockStyle(course)
                ));
            }
        }
        return buildTimetableGrid(blocks);
    }

    private GridPane buildTimetableGrid(List<TimetableBlock> blocks) {
        GridPane grid = new GridPane();
        grid.getStyleClass().add("timetable-grid");
        grid.setHgap(4);
        grid.setVgap(4);
        grid.setPadding(new Insets(8));

        int minHour = blocks.stream().mapToInt(TimetableBlock::startHour).min().orElse(DEFAULT_TIMETABLE_START);
        int maxHour = blocks.stream().mapToInt(TimetableBlock::endHour).max().orElse(DEFAULT_TIMETABLE_END);
        minHour = Math.max(DEFAULT_TIMETABLE_START, minHour - TIMETABLE_CONTEXT_PADDING);
        maxHour = Math.min(DEFAULT_TIMETABLE_END, maxHour + TIMETABLE_CONTEXT_PADDING);
        if (maxHour <= minHour) {
            minHour = DEFAULT_TIMETABLE_START;
            maxHour = DEFAULT_TIMETABLE_END;
        }

        ColumnConstraints timeColumn = new ColumnConstraints();
        timeColumn.setMinWidth(54);
        timeColumn.setPrefWidth(54);
        grid.getColumnConstraints().add(timeColumn);

        for (String ignored : WEEK_DAYS) {
            ColumnConstraints dayColumn = new ColumnConstraints();
            dayColumn.setMinWidth(72);
            dayColumn.setPrefWidth(76);
            dayColumn.setHgrow(Priority.ALWAYS);
            grid.getColumnConstraints().add(dayColumn);
        }

        RowConstraints headerRow = new RowConstraints();
        headerRow.setMinHeight(TIMETABLE_HEADER_HEIGHT);
        headerRow.setPrefHeight(TIMETABLE_HEADER_HEIGHT);
        grid.getRowConstraints().add(headerRow);

        Label corner = new Label("Time");
        corner.getStyleClass().add("timetable-header");
        grid.add(corner, 0, 0);

        for (int col = 0; col < WEEK_DAYS.size(); col++) {
            Label dayLabel = new Label(WEEK_DAYS.get(col));
            dayLabel.getStyleClass().add("timetable-header");
            dayLabel.setMaxWidth(Double.MAX_VALUE);
            dayLabel.setAlignment(Pos.CENTER);
            grid.add(dayLabel, col + 1, 0);
        }

        for (int hour = minHour; hour < maxHour; hour++) {
            RowConstraints row = new RowConstraints();
            row.setMinHeight(TIMETABLE_ROW_HEIGHT);
            row.setPrefHeight(TIMETABLE_ROW_HEIGHT);
            grid.getRowConstraints().add(row);

            Label hourLabel = new Label(String.format("%02d:00", hour));
            hourLabel.getStyleClass().add("timetable-time-label");
            grid.add(hourLabel, 0, hour - minHour + 1);

            for (int dayIndex = 0; dayIndex < WEEK_DAYS.size(); dayIndex++) {
                StackPane cell = new StackPane();
                cell.getStyleClass().add("timetable-cell");
                cell.setMinHeight(TIMETABLE_ROW_HEIGHT);
                grid.add(cell, dayIndex + 1, hour - minHour + 1);
            }
        }

        for (TimetableBlock block : blocks) {
            int dayIndex = WEEK_DAYS.indexOf(block.day());
            if (dayIndex < 0) {
                continue;
            }
            int rowIndex = block.startHour() - minHour + 1;
            int rowSpan = Math.max(1, block.endHour() - block.startHour());

            VBox blockCard = new VBox(3);
            blockCard.getStyleClass().addAll("timetable-block", block.styleClass());
            if (block.inlineStyle() != null && !block.inlineStyle().isBlank()) {
                blockCard.setStyle(block.inlineStyle());
            }
            blockCard.setMaxWidth(Double.MAX_VALUE);
            blockCard.setAlignment(Pos.TOP_LEFT);
            blockCard.setPadding(new Insets(5));

            Label title = new Label(block.title());
            title.getStyleClass().add("timetable-block-title");
            title.setWrapText(true);
            title.setMaxWidth(Double.MAX_VALUE);

            Label subtitle = new Label(block.subtitle());
            subtitle.getStyleClass().add("timetable-block-subtitle");
            subtitle.setWrapText(true);
            subtitle.setMaxWidth(Double.MAX_VALUE);

            blockCard.getChildren().addAll(title, subtitle);
            Tooltip.install(blockCard, new Tooltip(block.title() + "\n" + block.subtitle() + "\n" + block.day() + " " + block.startHour() + ":00-" + block.endHour() + ":00"));

            grid.add(blockCard, dayIndex + 1, rowIndex, 1, rowSpan);
        }

        return grid;
    }

    private void showAlert(Alert.AlertType type, String title, String message) {
        String icon;
        String styleClass;
        Duration visibleDuration;

        switch (type) {
            case ERROR -> {
                icon = "✕";
                styleClass = "notification-error";
                visibleDuration = Duration.seconds(5);
            }
            case WARNING -> {
                icon = "⚠";
                styleClass = "notification-warning";
                visibleDuration = Duration.seconds(4.2);
            }
            case INFORMATION -> {
                icon = "✓";
                styleClass = "notification-success";
                visibleDuration = Duration.seconds(3.3);
            }
            default -> {
                icon = "ℹ";
                styleClass = "notification-info";
                visibleDuration = Duration.seconds(3.3);
            }
        }

        HBox titleRow = new HBox(10);
        titleRow.setAlignment(Pos.CENTER_LEFT);

        Label iconLabel = new Label(icon);
        iconLabel.getStyleClass().add("notification-icon");

        Label titleLabel = new Label(title);
        titleLabel.getStyleClass().add("notification-title");
        titleLabel.setWrapText(true);

        titleRow.getChildren().addAll(iconLabel, titleLabel);

        Label messageLabel = new Label(message);
        messageLabel.getStyleClass().add("notification-message");
        messageLabel.setWrapText(true);

        VBox card = new VBox(8, titleRow, messageLabel);
        card.getStyleClass().addAll("notification-card", styleClass);
        card.setOpacity(0);
        card.setMouseTransparent(true);

        notificationBox.getChildren().add(0, card);

        FadeTransition fadeIn = new FadeTransition(Duration.millis(180), card);
        fadeIn.setFromValue(0);
        fadeIn.setToValue(1);

        PauseTransition hold = new PauseTransition(visibleDuration);

        FadeTransition fadeOut = new FadeTransition(Duration.millis(220), card);
        fadeOut.setFromValue(1);
        fadeOut.setToValue(0);
        fadeOut.setOnFinished(event -> notificationBox.getChildren().remove(card));

        new SequentialTransition(fadeIn, hold, fadeOut).play();
    }

    private static final class TimetableBlock {
        private final String day;
        private final int startHour;
        private final int endHour;
        private final String title;
        private final String subtitle;
        private final String styleClass;
        private final String inlineStyle;

        private TimetableBlock(String day, int startHour, int endHour, String title, String subtitle, String styleClass, String inlineStyle) {
            this.day = day;
            this.startHour = startHour;
            this.endHour = endHour;
            this.title = title;
            this.subtitle = subtitle;
            this.styleClass = styleClass;
            this.inlineStyle = inlineStyle;
        }

        public String day() {
            return day;
        }

        public int startHour() {
            return startHour;
        }

        public int endHour() {
            return endHour;
        }

        public String title() {
            return title;
        }

        public String subtitle() {
            return subtitle;
        }

        public String styleClass() {
            return styleClass;
        }

        public String inlineStyle() {
            return inlineStyle;
        }
    }
}
