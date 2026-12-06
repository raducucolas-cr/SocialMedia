module org.example {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;

    opens org.example to javafx.fxml;
    opens UI to javafx.fxml;
    opens Domain to javafx.base;

    exports org.example;
    exports Domain;
    exports Repository;
    exports Service;
    exports UI;
    exports util.paging;
}