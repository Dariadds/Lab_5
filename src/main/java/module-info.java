module com.example.lab5 {
    requires javafx.controls;
    requires javafx.fxml;
    requires okhttp3;
    requires telegrambots.meta;


    opens ru.university.textbot to javafx.fxml;
    exports ru.university.textbot;
}