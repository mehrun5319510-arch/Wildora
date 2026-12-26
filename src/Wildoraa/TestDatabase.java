
package Wildoraa;

public class TestDatabase {

    public static void main(String[] args) {

        if (DatabaseConnection.getConnection() != null) {
            System.out.println("WILDORA DATABASE CONNECTED!");
        } else {
            System.out.println("CONNECTION FAILED!");
        }
    }
}
