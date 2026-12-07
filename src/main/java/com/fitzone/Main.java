package com.fitzone;

import com.fitzone.db.Database;
import com.fitzone.ui.LoginFrame;
import com.fitzone.ui.UiTheme;

import javax.swing.SwingUtilities;
import java.time.Clock;

/** Entry point of the FitZone desktop application. */
public final class Main {

    private Main() {
    }

    public static void main(String[] args) {
        AppContext app = new AppContext(Database.file("fitzone.db"), Clock.systemDefaultZone());
        DemoDataSeeder.seedIfEmpty(app);
        Runtime.getRuntime().addShutdownHook(new Thread(app::close));
        SwingUtilities.invokeLater(() -> {
            UiTheme.install();
            new LoginFrame(app).setVisible(true);
        });
    }
}
