module cl.duoc.eft_cleanlab {
    requires javafx.controls;
    requires javafx.fxml;

    requires org.controlsfx.controls;
    requires com.dlsc.formsfx;

    opens cl.duoc.eft_cleanlab to javafx.fxml;
    exports cl.duoc.eft_cleanlab;
}