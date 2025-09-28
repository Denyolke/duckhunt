module sk.ukf.duckhunt {
    requires javafx.controls;
    requires javafx.fxml;
    requires javafx.media;
    requires java.sql;


    opens sk.ukf.duckhunt to javafx.fxml;
    exports sk.ukf.duckhunt;
}