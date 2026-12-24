package org.aqa.sandbox.utils;

import org.aqa.sandbox.config.ConfigProvider;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public final class DbClient {

    private static final ConfigProvider CONFIG = ConfigProvider.getInstance();

    private DbClient() {
    }

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(
                CONFIG.getDbUrl(),
                CONFIG.getDbUser(),
                CONFIG.getDbPassword()
        );
    }
}
