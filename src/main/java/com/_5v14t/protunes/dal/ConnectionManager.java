package com._5v14t.protunes.dal;

import com.microsoft.sqlserver.jdbc.SQLServerDataSource;
import com.microsoft.sqlserver.jdbc.SQLServerException;

import java.sql.Connection;

/**
 * Provides ready-to-use connections to the ProTunes data store.
 *
 * <p>The connection settings are prepared once when this helper is created so
 * the data-access classes can ask for a connection without repeating those
 * settings.</p>
 */
public class ConnectionManager {
    private final SQLServerDataSource dataSource = new SQLServerDataSource();

    /**
     * Creates a connection helper with the settings required by ProTunes.
     */
    public ConnectionManager() {
        dataSource.setServerName("10.176.111.34");
        dataSource.setPortNumber(1433);
        dataSource.setDatabaseName("HenAnd03_MyTunes");
        dataSource.setUser("CS2026b_e_10");
        dataSource.setPassword("CS2026bE10#26");
        dataSource.setTrustServerCertificate(true);
    }

    /**
     * Opens a connection that can be used to read or change ProTunes data.
     *
     * @return an open connection to the configured ProTunes data store
     */
    public Connection getConnection() {
        try {
            return dataSource.getConnection();
        } catch (SQLServerException e) {
            throw new RuntimeException(e);
        }
    }

}
