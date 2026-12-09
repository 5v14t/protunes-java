package com._5v14t.protunes.dal;

import com.microsoft.sqlserver.jdbc.SQLServerDataSource;
import com.microsoft.sqlserver.jdbc.SQLServerException;

import java.sql.Connection;

public class ConnectionManager {
    private final SQLServerDataSource dataSource = new SQLServerDataSource();

    public ConnectionManager() {
        dataSource.setServerName("10.176.111.34");
        dataSource.setPortNumber(1433);
        dataSource.setDatabaseName("HenAnd03_MyTunes");
        dataSource.setUser("CS2026b_e_10");
        dataSource.setPassword("CS2026bE10#26");
        dataSource.setTrustServerCertificate(true);
    }

    public Connection getConnection() {
        try {
            return dataSource.getConnection();
        } catch (SQLServerException e) {
            throw new RuntimeException(e);
        }
    }

}
