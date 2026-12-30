package database;

public class TestConnection {
    public static void main(String[] args) {
        if (DatabaseConnection.testConnection()) {
            System.out.println("KET NOI SQL SERVER THANH CONG!");
        } else {
            System.out.println("KET NOI SQL SERVER THAT BAI!");
        }
    }
}