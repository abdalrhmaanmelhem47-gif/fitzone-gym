package com.fitzone.ui;

import com.fitzone.AppContext;
import com.fitzone.model.Attendance;
import com.fitzone.model.Booking;
import com.fitzone.model.ClassSession;
import com.fitzone.model.Member;
import com.fitzone.model.PersonalSession;
import com.fitzone.model.Subscription;
import com.fitzone.model.Trainer;
import com.fitzone.model.User;

import javax.swing.BorderFactory;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.WindowConstants;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.GridLayout;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.stream.Collectors;

/** Main window: one tab per area of the gym. Every form calls exactly one requirement. */
public class MainFrame extends JFrame {

    private static final DateTimeFormatter TIME = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    private final AppContext app;
    private final User user;
    private DataTable membersTable;
    private DataTable subscriptionsTable;
    private DataTable trainersTable;
    private DataTable classesTable;

    public MainFrame(AppContext app, User user) {
        super("FitZone Gym Management System");
        this.app = app;
        this.user = user;
        setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());
        add(header(), BorderLayout.NORTH);

        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Members", membersTab());
        tabs.addTab("Subscriptions", subscriptionsTab());
        tabs.addTab("Payments & Reports", paymentsTab());
        tabs.addTab("Trainers & Classes", classesTab());
        tabs.addTab("Check-in", checkInTab());
        tabs.addTab("My Account", accountTab());
        add(tabs, BorderLayout.CENTER);

        setSize(1200, 800);
        setLocationRelativeTo(null);
    }

    private JComponent header() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(UiTheme.DARK);
        header.setBorder(BorderFactory.createEmptyBorder(10, 16, 10, 16));
        JLabel title = new JLabel("FitZone Gym");
        title.setFont(UiTheme.TITLE_FONT);
        title.setForeground(UiTheme.PRIMARY);
        JLabel who = new JLabel("Signed in as " + user.username() + " (" + user.role() + ")");
        who.setForeground(Color.WHITE);
        header.add(title, BorderLayout.WEST);
        header.add(who, BorderLayout.EAST);
        return header;
    }

    // ------------------------------------------------------------------ Members
    private JComponent membersTab() {
        membersTable = new DataTable("All members", new String[]{"ID", "Name", "Age", "Phone", "Email"},
                () -> rows(app.members().listMembers(),
                        m -> new Object[]{m.id(), m.name(), m.age(), m.phone(), m.email()}));

        ActionForm register = new ActionForm("R1 · Register member", "Register",
                new String[]{"Name", "Age", "Phone", "Email"},
                v -> {
                    Member m = app.members().registerMember(v.text("Name"), v.integer("Age"),
                            v.text("Phone"), v.text("Email"));
                    return "Member #" + m.id() + " registered successfully";
                }, membersTable::refresh);

        ActionForm phone = new ActionForm("R4 · Update phone", "Update",
                new String[]{"Member ID", "New phone"},
                v -> {
                    app.members().updatePhone(v.integer("Member ID"), v.text("New phone"));
                    return "Phone updated";
                }, membersTable::refresh);

        ActionForm search = new ActionForm("R19 · Search members", "Search",
                new String[]{"Keyword"},
                v -> {
                    List<Member> found = app.members().searchMembers(v.text("Keyword"));
                    return found.size() + " found: " + found.stream().map(Member::name)
                            .collect(Collectors.joining(", "));
                }, null);

        return tab(membersTable, register, phone, search);
    }

    // ------------------------------------------------------------ Subscriptions
    private JComponent subscriptionsTab() {
        subscriptionsTable = new DataTable("All subscriptions",
                new String[]{"ID", "Member", "Start", "End", "Fee", "Paid", "Status", "Frozen until"},
                () -> rows(app.subscriptions().listSubscriptions(), s -> new Object[]{
                        s.id(), s.memberId(), s.startDate(), s.endDate(), s.fee(), s.amountPaid(),
                        s.status(), s.freezeEnd() == null ? "-" : s.freezeEnd()}));

        ActionForm fee = new ActionForm("R5 · Fee calculator", "Calculate",
                new String[]{"Months", "Student?"},
                v -> "Fee = " + app.pricing().calculateFee(v.integer("Months"), v.flag("Student")) + " JD",
                null);

        ActionForm create = new ActionForm("R6 · New subscription", "Create",
                new String[]{"Member ID", "Months", "Start date=" + LocalDate.now(), "Student?"},
                v -> {
                    Subscription s = app.subscriptions().createSubscription(v.integer("Member ID"),
                            v.integer("Months"), v.flag("Student"), v.date("Start date"));
                    return "Subscription #" + s.id() + " until " + s.endDate() + ", fee " + s.fee() + " JD";
                }, subscriptionsTable::refresh);

        ActionForm renew = new ActionForm("R7 · Renew", "Renew",
                new String[]{"Subscription ID", "Months"},
                v -> "Renewed until " + app.subscriptions()
                        .renewSubscription(v.integer("Subscription ID"), v.integer("Months")).endDate(),
                subscriptionsTable::refresh);

        ActionForm freeze = new ActionForm("R8 · Freeze", "Freeze",
                new String[]{"Subscription ID", "Days"},
                v -> "Frozen; new end date " + app.subscriptions()
                        .freezeSubscription(v.integer("Subscription ID"), v.integer("Days")).endDate(),
                subscriptionsTable::refresh);

        ActionForm cancel = new ActionForm("R9 · Cancel & refund", "Cancel",
                new String[]{"Subscription ID"},
                v -> "Cancelled. Refund: " + app.subscriptions()
                        .cancelSubscription(v.integer("Subscription ID")) + " JD",
                subscriptionsTable::refresh);

        return tab(subscriptionsTable, fee, create, renew, freeze, cancel);
    }

    // ------------------------------------------------------- Payments & reports
    private JComponent paymentsTab() {
        ActionForm pay = new ActionForm("R17 · Record payment", "Pay",
                new String[]{"Subscription ID", "Amount (JD)"},
                v -> "Paid. Remaining balance: " + app.payments()
                        .recordPayment(v.integer("Subscription ID"), v.decimal("Amount (JD)")) + " JD",
                () -> subscriptionsTable.refresh());

        ActionForm late = new ActionForm("R18 · Late fee", "Calculate",
                new String[]{"Days late"},
                v -> "Late fee = " + app.payments().calculateLateFee(v.integer("Days late")) + " JD", null);

        ActionForm promo = new ActionForm("R16 · Apply promo code", "Apply",
                new String[]{"Code=FIT10", "Amount (JD)"},
                v -> "Amount after discount: " + app.pricing()
                        .applyPromoCode(v.text("Code"), v.decimal("Amount (JD)")) + " JD", null);

        ActionForm revenue = new ActionForm("R20 · Monthly revenue", "Generate",
                new String[]{"Year=" + LocalDate.now().getYear(), "Month=" + LocalDate.now().getMonthValue()},
                v -> "Revenue = " + app.reports().monthlyRevenue(v.integer("Year"), v.integer("Month")) + " JD",
                null);

        return tab(null, pay, late, promo, revenue);
    }

    // ------------------------------------------------------ Trainers & classes
    private JComponent classesTab() {
        trainersTable = new DataTable("Trainers", new String[]{"ID", "Name", "Experience", "Rate/h", "Specialty"},
                () -> rows(app.trainers().listTrainers(), t -> new Object[]{
                        t.id(), t.name(), t.experienceYears(), t.hourlyRate(), t.specialty()}));
        classesTable = new DataTable("Classes", new String[]{"ID", "Name", "Trainer", "Capacity", "Minutes", "Start"},
                () -> rows(app.classes().listClasses(), c -> new Object[]{
                        c.id(), c.name(), c.trainerId(), c.capacity(), c.durationMinutes(), c.startTime().format(TIME)}));

        ActionForm addTrainer = new ActionForm("R14 · Add trainer", "Add",
                new String[]{"Name", "Experience (years)", "Hourly rate (JD)", "Specialty"},
                v -> {
                    Trainer t = app.trainers().addTrainer(v.text("Name"), v.integer("Experience (years)"),
                            v.decimal("Hourly rate (JD)"), v.text("Specialty"));
                    return "Trainer #" + t.id() + " added";
                }, () -> trainersTable.refresh());

        ActionForm addClass = new ActionForm("R10 · Schedule class", "Schedule",
                new String[]{"Class name", "Trainer ID", "Capacity", "Duration (min)",
                        "Start=" + LocalDateTime.now().plusDays(1).withHour(18).withMinute(0).format(TIME)},
                v -> {
                    ClassSession c = app.classes().addClass(v.text("Class name"), v.integer("Trainer ID"),
                            v.integer("Capacity"), v.integer("Duration (min)"), v.dateTime("Start"));
                    return "Class #" + c.id() + " scheduled";
                }, () -> classesTable.refresh());

        ActionForm book = new ActionForm("R11 · Book class", "Book",
                new String[]{"Member ID", "Class ID"},
                v -> {
                    Booking b = app.classes().bookClass(v.integer("Member ID"), v.integer("Class ID"));
                    return "Booking #" + b.id() + " confirmed";
                }, null);

        ActionForm cancelBooking = new ActionForm("R12 · Cancel booking", "Cancel",
                new String[]{"Booking ID"},
                v -> {
                    app.classes().cancelBooking(v.integer("Booking ID"));
                    return "Booking cancelled";
                }, null);

        ActionForm personal = new ActionForm("R15 · Personal training", "Book",
                new String[]{"Member ID", "Trainer ID", "Hours"},
                v -> {
                    PersonalSession p = app.trainers().bookPersonalSession(v.integer("Member ID"),
                            v.integer("Trainer ID"), v.integer("Hours"));
                    return "Session booked, cost " + p.cost() + " JD";
                }, null);

        JPanel tables = new JPanel(new GridLayout(1, 2, 8, 8));
        tables.add(trainersTable);
        tables.add(classesTable);
        return tab(tables, addTrainer, addClass, book, cancelBooking, personal);
    }

    // ---------------------------------------------------------------- Check-in
    private JComponent checkInTab() {
        ActionForm checkIn = new ActionForm("R13 · Member check-in", "Check in",
                new String[]{"Member ID"},
                v -> {
                    Attendance a = app.attendance().checkIn(v.integer("Member ID"));
                    return "Welcome! Checked in at " + a.checkInTime().format(TIME);
                }, null);
        return tab(null, checkIn);
    }

    // ---------------------------------------------------------------- Account
    private JComponent accountTab() {
        ActionForm change = new ActionForm("R3 · Change password", "Change",
                new String[]{"Current password", "New password"},
                v -> {
                    app.auth().changePassword(user.username(), v.text("Current password"), v.text("New password"));
                    return "Password changed";
                }, null);
        return tab(null, change);
    }

    // ---------------------------------------------------------------- helpers
    private static JComponent tab(JComponent table, ActionForm... forms) {
        JPanel grid = new JPanel(new GridLayout(0, 3, 10, 10));
        for (ActionForm form : forms) {
            grid.add(form);
        }
        JPanel wrapper = new JPanel(new BorderLayout(10, 10));
        wrapper.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        JPanel top = new JPanel(new BorderLayout());
        top.add(grid, BorderLayout.NORTH);
        wrapper.add(top, BorderLayout.NORTH);
        if (table != null) {
            wrapper.add(table, BorderLayout.CENTER);
        }
        return new JScrollPane(wrapper);
    }

    private static <T> List<Object[]> rows(List<T> items, java.util.function.Function<T, Object[]> mapper) {
        return items.stream().map(mapper).collect(Collectors.toList());
    }
}
