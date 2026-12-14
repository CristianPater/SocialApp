package org.example.controller;

import javafx.beans.property.SimpleLongProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.chart.BarChart;
import javafx.scene.chart.PieChart;
import javafx.scene.chart.XYChart;
import javafx.scene.control.Alert;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Spinner;
import javafx.scene.control.SpinnerValueFactory;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.stage.Stage;
import org.example.exceptions.SocialNetworkException;

import org.example.models.RequestStatus;
import org.example.models.User;
import org.example.service.ReportService;
import org.example.service.misc.FriendSuggestion;
import org.example.service.misc.HistoryEntry;
import org.example.service.misc.UserStat;

import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/** Controller of the reports window: one tab per report, computed on request. */
public class ReportsController {

    private static final DateTimeFormatter DATE_FORMAT =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    private ReportService reportService;
    private User currentUser;

    @FXML private DatePicker fromPicker;
    @FXML private DatePicker toPicker;
    @FXML private TableView<HistoryEntry> historyTable;
    @FXML private TableColumn<HistoryEntry, String> historyDateColumn;
    @FXML private TableColumn<HistoryEntry, String> historyTypeColumn;
    @FXML private TableColumn<HistoryEntry, String> historyUserColumn;
    @FXML private TableColumn<HistoryEntry, String> historyStatusColumn;

    @FXML private Spinner<Integer> topSpinner;
    @FXML private TableView<UserStat> topTable;
    @FXML private TableColumn<UserStat, String> topNameColumn;
    @FXML private TableColumn<UserStat, Number> topCountColumn;

    @FXML private TableView<FriendSuggestion> suggestionTable;
    @FXML private TableColumn<FriendSuggestion, String> suggestionNameColumn;
    @FXML private TableColumn<FriendSuggestion, Number> suggestionCountColumn;

    @FXML private PieChart statusChart;
    @FXML private BarChart<String, Number> monthChart;

    /** Called by the FXML loader after the fields are injected. */
    @FXML
    private void initialize() {
        // records have name() accessors, not getName(), so PropertyValueFactory cannot be used
        historyDateColumn.setCellValueFactory(c ->
                new SimpleStringProperty(c.getValue().date().format(DATE_FORMAT)));
        historyTypeColumn.setCellValueFactory(c ->
                new SimpleStringProperty(c.getValue().type().name()));
        historyUserColumn.setCellValueFactory(c ->
                new SimpleStringProperty(c.getValue().otherUser()));
        historyStatusColumn.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue().status() == null ? "" : c.getValue().status().name()));

        topSpinner.setValueFactory(new SpinnerValueFactory.IntegerSpinnerValueFactory(1, 100, 5));
        topNameColumn.setCellValueFactory(c ->
                new SimpleStringProperty(c.getValue().user().getName()));
        topCountColumn.setCellValueFactory(c ->
                new SimpleLongProperty(c.getValue().friendCount()));

        suggestionNameColumn.setCellValueFactory(c ->
                new SimpleStringProperty(c.getValue().user().getName()));
        suggestionCountColumn.setCellValueFactory(c ->
                new SimpleLongProperty(c.getValue().commonFriends()));
    }

    /** Gives the controller what it needs; called by whoever opens the window. */
    public void setData(ReportService reportService, User currentUser) {
        this.reportService = reportService;
        this.currentUser = currentUser;
    }

    @FXML
    private void onShowHistory() {
        run(() -> {
            LocalDate from = fromPicker.getValue();
            LocalDate to = toPicker.getValue();
            historyTable.setItems(FXCollections.observableArrayList());
            if (from == null || to == null) {
                MessageAlert.showErrorMessage(owner(), "Choose both dates.");
                return;
            }
            if (!ReportService.isValidPeriod(from, to)) {
                MessageAlert.showErrorMessage(owner(), "The start date must not be after the end date.");
                return;
            }
            List<HistoryEntry> history = reportService.getHistory(currentUser.getId(), from, to);
            historyTable.setItems(FXCollections.observableArrayList(history));
            if (history.isEmpty())
                MessageAlert.showMessage(owner(), Alert.AlertType.INFORMATION,
                        "History", "Nothing happened in this period.");
        });
    }

    @FXML
    private void onShowTop() {
        run(() -> topTable.setItems(FXCollections.observableArrayList(
                reportService.getTopUsers(topSpinner.getValue()))));
    }

    @FXML
    private void onShowSuggestions() {
        run(() -> suggestionTable.setItems(FXCollections.observableArrayList(
                reportService.getSuggestions(currentUser.getId()))));
    }

    @FXML
    private void onShowStatistics() {
        run(() -> {
            Map<RequestStatus, Long> byStatus =
                    reportService.getRequestCountsByStatus(currentUser.getId());
            statusChart.setData(FXCollections.observableArrayList(
                    byStatus.entrySet().stream()
                            .map(e -> new PieChart.Data(
                                    e.getKey().name() + " (" + e.getValue() + ")", e.getValue()))
                            .collect(Collectors.toList())));

            Map<YearMonth, Long> perMonth =
                    reportService.getNewFriendshipsPerMonth(currentUser.getId());
            XYChart.Series<String, Number> series = new XYChart.Series<>();
            series.setData(FXCollections.observableArrayList(
                    perMonth.entrySet().stream()
                            .map(e -> new XYChart.Data<String, Number>(
                                    e.getKey().toString(), e.getValue()))
                            .collect(Collectors.toList())));
            monthChart.getData().setAll(List.of(series));
        });
    }

    /** Runs a report and shows any service or repository error as an alert, never a stack trace. */
    private void run(Runnable report) {
        try {
            report.run();
        } catch (SocialNetworkException | IllegalArgumentException e) {
            MessageAlert.showErrorMessage(owner(), e.getMessage());
        }
    }

    private Stage owner() {
        return (Stage) historyTable.getScene().getWindow();
    }
}