module crm {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;
    requires org.postgresql.jdbc;

    opens crm to javafx.graphics;
    opens crm.core.model to javafx.base;
    opens crm.ui.dashboard to javafx.graphics, javafx.controls;
    opens crm.analytics to javafx.base;
    exports crm;
}