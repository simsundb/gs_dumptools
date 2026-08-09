package com.example.core;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * 数据库连接管理（仅支持 GaussDB）
 */
public class ConnectionManager {

    /**
     * 测试数据库连接
     * @param ds 数据源对象
     * @return true 连接成功，false 连接失败
     */
    public static boolean testConnection(DataSource ds) {
        try {
            Class.forName("com.huawei.gaussdb.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            e.printStackTrace();
            return false;
        }

        String url = ds.buildUrl();
        if (url == null || url.isEmpty()) return false;
        try (Connection conn = DriverManager.getConnection(url, ds.getUser(), ds.getPassword())) {
            return conn != null && !conn.isClosed();
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
}
