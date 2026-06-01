package com.iandjstore.main;

import com.iandjstore.db.Database;
import com.iandjstore.ui.LoginWindow;
import javafx.application.Application;

public class Main {

    public static void main(String[] args) {
        Database.initialize();
        Application.launch(LoginWindow.class, args);
    }
}