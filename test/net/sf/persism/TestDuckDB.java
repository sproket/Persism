package net.sf.persism;

import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

import static net.sf.persism.UtilsForTests.isTableInDatabase;
import static net.sf.persism.UtilsForTests.isViewInDatabase;

public class TestDuckDB extends BaseTest {

    private static final Log log = Log.getLogger(TestDuckDB.class);


    @Override
    protected void setUp() throws Exception {

        connectionType = ConnectionType.DuckDB;
        super.setUp();
//
//        Properties props = new Properties();
//        props.load(getClass().getResourceAsStream("/sqlite.properties"));
//        Class.forName(props.getProperty("database.driver"));
//
        String url = "jdbc:duckdb:c:/temp/duck.db";
        log.info(url);


        con = DriverManager.getConnection(url);
        log.info("DRIVER: " + con.getMetaData().getDatabaseProductName() + " | " + con.getMetaData().getDatabaseProductVersion());
        createTables();

        session = new Session(con);
    }

    @Override
    protected void tearDown() throws Exception {
        super.tearDown();
    }

    public void testDuckDB() throws SQLException {
        try (Statement stmt = con.createStatement(); ResultSet rs = stmt.executeQuery("SELECT 42")) {
            rs.next();
            System.out.println(rs.getInt(1)); // prints 42
        }
    }

    @Override
    protected void createTables() throws SQLException {
        super.createTables();

        // Date = DEFAULT today()
        // DateTime = TIMESTAMP DEFAULT now()

        List<String> commands = new ArrayList<String>(3);
        if (isTableInDatabase("Orders", con)) {
            commands.add("DROP TABLE Orders");
        }

        commands.add("DROP SEQUENCE IF EXISTS Orders_seq;");
        commands.add("CREATE SEQUENCE Orders_seq;");
        commands.add("CREATE TABLE Orders ( " +
                " ID INTEGER PRIMARY KEY DEFAULT nextval('Orders_seq'), " +
                " NAME VARCHAR(30) NULL, " +
                " ROW_ID VARCHAR(30) NULL, " +
                " Customer_ID VARCHAR(10) NULL, " +
                " PAID BOOLEAN NULL, " +
                " Prepaid BOOLEAN NULL," +
                " IsCollect BOOLEAN NULL," +
                " IsCancelled BOOLEAN NULL," +
                " CREATED TIMESTAMP DEFAULT now(), " +
                " DATE_PAID TIMESTAMP NULL, " +
                " DATE_SOMETHING TIMESTAMP NULL" +
                ") ");

        // view first
        if (isViewInDatabase("CustomerInvoice", con)) {
            commands.add("DROP VIEW CustomerInvoice");
        }


        if (isTableInDatabase("Customers", con)) {
            commands.add("DROP TABLE Customers");
        }

        commands.add("CREATE TABLE Customers ( " +
                " Customer_ID varchar(10) PRIMARY KEY UNIQUE NOT NULL, " +
                " GROUP_ID INT NULL, " +
                " Company_Name VARCHAR(30) NULL, " +
                " Contact_Name VARCHAR(30) NULL, " +
                " Contact_Title VARCHAR(10) NULL, " +
                " Address VARCHAR(40) NULL, " +
                " City VARCHAR(30) NULL, " +
                " Region VARCHAR(10) NULL, " +
                " Postal_Code VARCHAR(10) NULL, " +
                " Country VARCHAR(2) DEFAULT 'US', " +
                " Phone VARCHAR(30) NULL, " +
                " STATUS CHAR(1) NULL, " +
                " Fax VARCHAR(30) NULL, " +
                " Date_Registered TIMESTAMP default now(), " +
                " Date_Of_Last_Order DATE, " +
                " TestLocalDate TIMESTAMP, " +
                " TestLocalDateTIme TIMESTAMP " +
                ") ");


        if (isTableInDatabase("Invoices", con)) {
            commands.add("DROP TABLE Invoices");
        }

        commands.add("DROP SEQUENCE IF EXISTS Invoices_seq;");
        commands.add("CREATE SEQUENCE Invoices_seq;");
        commands.add("CREATE TABLE Invoices ( " +
                " Invoice_ID INTEGER PRIMARY KEY DEFAULT nextval('Invoices_seq'), " +
                " Customer_ID varchar(10) NOT NULL, " +
                " Paid BOOLEAN NOT NULL, " +
                " Price REAL NOT NULL, " +
                " ActualPrice REAL NOT NULL, " +
                " Status CHAR(1) DEFAULT '1', " +
                " Created TIMESTAMP default now(), " + // make read-only in Invoice Object
                " Quantity INTEGER NOT NULL, " +
                " Discount REAL NOT NULL " +
                ") ");

        if (isTableInDatabase("TABLENOPRIMARY", con)) {
            commands.add("DROP TABLE TABLENOPRIMARY");
        }

        commands.add("CREATE TABLE TABLENOPRIMARY ( " +
                " ID INT, " +
                " Name VARCHAR(30), " +
                " Field4 VARCHAR(30), " +
                " Field5 DATETIME, " +
                " Field6 INT, " +
                " Field7 INT, " +
                " Field8 INT " +
                ") ");

        executeCommands(commands, con);

        if (isTableInDatabase("CONTACTS", con)) {
            executeCommand("DROP TABLE CONTACTS", con);
        }

        String sql = "CREATE TABLE CONTACTS ( " +
                " identity VARCHAR(36) PRIMARY KEY UNIQUE NOT NULL, " +
                " PartnerID UUID NOT NULL, " +
                " Type char(2) NOT NULL, " +
                " Firstname varchar(50) NULL, " +
                " Lastname varchar(50) NULL, " +
                " ContactName varchar(50) NULL, " +
                " Company varchar(50) NULL, " +
                " Division varchar(50) NULL, " +
                " Email varchar(50) NULL, " +
                " Address1 varchar(50) NULL, " +
                " Address2 varchar(50) NULL, " +
                " City varchar(50) NULL, " +
                " StateProvince varchar(50) NULL, " +
                " ZipPostalCode varchar(10) NULL, " +
                " Status SMALLINT NOT NULL, " +
                " Country varchar(50) NULL, " +
                " DateAdded TIMESTAMP NULL, " + // was DATETIME. What is TIMESTAMP in SQLite? RANDOM I guess.
                " LastModified DATETIME NULL, " +
                " Notes text NULL, " +
                " AmountOwed float NULL, " +
                " BigInt DECIMAL(20) NULL, " +
                " Some_DATE DATETIME NULL, " +
                " Some_TIME time NULL, " +
                " TestInstant TIMESTAMP NULL, " +
                " TestInstant2 DATETIME NULL, " +
                " WhatMiteIsIt time NULL, " +
                " WhatTimeIsIt time NULL " +
                ") ";
        executeCommand(sql, con);

        if (isTableInDatabase("DateTestLocalTypes", con)) {
            executeCommand("DROP TABLE DateTestLocalTypes", con);
        }

        sql = "CREATE TABLE DateTestLocalTypes ( " +
                " ID INT, " +
                " Description VARCHAR(100), " +
                " DateOnly DATE, " +
                " TimeOnly TIME," +
                " DateAndTime DATETIME) ";

        executeCommand(sql, con);

        if (isTableInDatabase("DateTestSQLTypes", con)) {
            executeCommand("DROP TABLE DateTestSQLTypes", con);
        }

        sql = "CREATE TABLE DateTestSQLTypes ( " +
                " ID INT, " +
                " Description VARCHAR(100), " +
                " DateOnly DATE, " +
                " TimeOnly TIME," +
                " UtilDateAndTime DATETIME, " +
                " DateAndTime DATETIME) ";

        executeCommand(sql, con);


        if (isTableInDatabase("RecordTest1", con)) {
            executeCommand("DROP TABLE RecordTest1", con);
        }
        sql = "CREATE TABLE RecordTest1 ( " +
                "ID VARCHAR(36), " +
                "NAME VARCHAR(20), " +
                "QTY INT, " +
                "PRICE REAL " +
                ") ";
        executeCommand(sql, con);

        /*
            commands.add("DROP SEQUENCE IF EXISTS Orders_seq;");
            commands.add("CREATE SEQUENCE Orders_seq;");
        }

        commands.add("CREATE TABLE Orders ( " +
                " ID INTEGER PRIMARY KEY DEFAULT nextval('Orders_seq'), " +

         */

        if (isTableInDatabase("RecordTest2", con)) {
            executeCommand("DROP TABLE RecordTest2", con);
        }

        executeCommand("DROP SEQUENCE IF EXISTS RecordTest2_seq;", con);
        executeCommand("CREATE SEQUENCE RecordTest2_seq;", con);
        sql = "CREATE TABLE RecordTest2 ( " +
                "ID INTEGER PRIMARY KEY DEFAULT nextval('RecordTest2_seq'), " +
                "DESCRIPTION VARCHAR(20), " +
                "QTY INT, " +
                "PRICE REAL, " +
                "CREATED_ON DATETIME default current_timestamp" +
                ") ";
        executeCommand(sql, con);

        sql = """
                CREATE VIEW CustomerInvoice AS
                    SELECT c.Customer_ID, c.Company_Name, i.Invoice_ID, i.Status, i.Created AS DateCreated, i.PAID, i.Quantity
                    FROM Invoices i
                    JOIN Customers c ON i.Customer_ID = c.Customer_ID
                """;
//         WHERE i.Status = 1
        executeCommand(sql, con);

        if (isTableInDatabase("InvoiceLineItems", con)) {
            executeCommand("DROP TABLE InvoiceLineItems", con);
        }
        executeCommand("DROP SEQUENCE IF EXISTS InvoiceLineItems_seq;", con);
        executeCommand("CREATE SEQUENCE InvoiceLineItems_seq;", con);
        sql = """
                CREATE TABLE InvoiceLineItems (
                    ID INTEGER PRIMARY KEY DEFAULT nextval('InvoiceLineItems_seq'),
                    INVOICE_ID int,
                    Product_ID int,
                    Quantity int
                    )
                """;
        executeCommand(sql, con);

        if (isTableInDatabase("Products", con)) {
            executeCommand("DROP TABLE Products", con);
        }
        sql = """
                CREATE TABLE Products (
                    ID int,
                    Description VARCHAR(50),
                    BADNUMBER VARCHAR(30),
                    BADDATE VARCHAR(30),
                    BADTIMESTAMP VARCHAR(30),
                    COST NUMERIC(10,3)
                    )
                """;
        executeCommand(sql, con);

        if (isTableInDatabase("SavedGames", con)) {
            executeCommand("DROP TABLE SavedGames", con);
        }


        executeCommand("CREATE TABLE SavedGames ( " +
                " ID VARCHAR(20) NOT NULL PRIMARY KEY, " +
                " Name VARCHAR(100), " +
                " Some_Date_And_Time DATETIME NULL, " +
                " Platinum REAL NULL, " +
                " Gold REAL NULL, " +
                " Silver REAL NULL, " +
                " Copper REAL NULL, " +
                " Data VARCHAR NULL, " +
                " WhatTimeIsIt DATETIME NULL, " +
                " SomethingBig BLOB NULL) ", con);

        if (isTableInDatabase("Postman", con)) {
            executeCommand("DROP TABLE Postman", con);
        }
        sql = """
                CREATE TABLE Postman (
                    AUTO VARCHAR(50),
                    Host VARCHAR(50),
                    Port NUMERIC(8),
                    User VARCHAR(50),
                    Password VARCHAR(50),
                    missingGetter NUMERIC(10,3)
                    )
                """;
        executeCommand(sql, con);

        // Test for Y ending table who's plural isn't ies....
        if (isTableInDatabase("CorporateHolidays", con)) {
            executeCommand("DROP TABLE CorporateHolidays", con);
        }
        sql = """
                CREATE TABLE CorporateHolidays (
                    ID varchar(10),
                    NAME varchar(40),
                    DATE date
                    )
                """;
        executeCommand(sql, con);

        if (isTableInDatabase("SavedMaps", con)) {
            executeCommand("DROP TABLE SavedMaps", con);
        }

        executeCommand("DROP SEQUENCE IF EXISTS SavedMaps_seq;", con);
        executeCommand("CREATE SEQUENCE SavedMaps_seq;", con);

        sql = """
                CREATE TABLE SavedMaps (
                 ID INTEGER PRIMARY KEY DEFAULT nextval('SavedMaps_seq'),
                 GAME_ID INT NOT NULL,
                 MapName VARCHAR(100),
                 BackgroundResource VARCHAR(100),
                 ImageData BLOB,
                 LongText VARCHAR
                 )
                """;
        executeCommand(sql, con);
    }


}
