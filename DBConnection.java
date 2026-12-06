/******************************************************************************
*	Program Author: Dr. Yongming Tang for CSCI 6810 Java and the Internet	  *
*	Date: September, 2012													  *
*******************************************************************************/

package com.mishra;

import java.io.InputStream;
import java.util.*;
import java.sql.*;

/*
 * Connection settings are read, in order of precedence, from:
 *   1. environment variables BANK_DB_URL, BANK_DB_USER, BANK_DB_PASSWORD, BANK_DB_DRIVER
 *   2. db.properties on the classpath (keys db.url, db.user, db.password, db.driver);
 *      see db.properties.example. db.properties must never be committed.
 * If no URL is configured, DEFAULT_URL is used. If no username is configured,
 * the URL is used on its own (e.g. SQL Server integratedSecurity=true).
 */

public class DBConnection {

    private static final String DEFAULT_URL =
        "jdbc:sqlserver://127.0.0.1:1433;databaseName=JavaClass;integratedSecurity=true;";
    private static final String CONFIG_RESOURCE = "/db.properties";

    private Connection connection;
    private String URL, User, Password, Driver;

    public DBConnection() {
        Properties props = loadProperties();
        URL = setting("BANK_DB_URL", props, "db.url");
        User = setting("BANK_DB_USER", props, "db.user");
        Password = setting("BANK_DB_PASSWORD", props, "db.password");
        Driver = setting("BANK_DB_DRIVER", props, "db.driver");
        if (URL == null)
            URL = DEFAULT_URL;
        connection = null;
    }

    private static Properties loadProperties() {
        Properties props = new Properties();
        try (InputStream in = DBConnection.class.getResourceAsStream(CONFIG_RESOURCE)) {
            if (in != null)
                props.load(in);
        }
        catch (Exception e) {
            System.err.println("Can't read " + CONFIG_RESOURCE + ": " + e.getMessage());
        }
        return props;
    }

    private static String setting(String envName, Properties props, String propName) {
        String value = System.getenv(envName);
        if (value == null || value.isEmpty())
            value = props.getProperty(propName);
        return (value == null || value.isEmpty()) ? null : value;
    }

    public Connection openConn() {
        try {
            if (Driver == null && URL.startsWith("jdbc:sqlserver:"))
                Driver = "com.microsoft.sqlserver.jdbc.SQLServerDriver";
            if (Driver != null)
                Class.forName(Driver);
            if (User != null)
                connection = DriverManager.getConnection(URL, User, Password == null ? "" : Password);
            else
                connection = DriverManager.getConnection(URL);
        }
        catch ( Exception e ) {
            e.printStackTrace();
            connection = null;
        }
        return connection;
    }

    public void closeConn() {
        try {
            connection.close();
        }
        catch( Exception e ) {
           System.err.println ("Can't close the database connection.");
        }
    }

     public Vector getNextRow(ResultSet rs,ResultSetMetaData rsmd) throws SQLException
	 {
	     Vector currentRow = new Vector();

	     for(int i=1;i<=rsmd.getColumnCount();i++)
	         switch(rsmd.getColumnType(i))
	         {
	              case Types.VARCHAR:
	              case Types.LONGVARCHAR:
	                   currentRow.addElement(rs.getString(i));
	                   break;
	              case Types.INTEGER:
	                   currentRow.addElement(new Long(rs.getLong(i)));
	                   break;
	              case Types.DOUBLE:
	              	   currentRow.addElement(new Double(rs.getDouble(i)));
	                   break;
	              case Types.FLOAT:
	              	   currentRow.addElement(new Float(rs.getFloat(i)));
	                   break;
	              default:
	                   System.out.println("Type was: "+ rsmd.getColumnTypeName(i));
	          }

	          return currentRow;
    }
}