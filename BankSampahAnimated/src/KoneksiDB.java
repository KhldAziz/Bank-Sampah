import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class KoneksiDB {

    private static Connection koneksi;

    public static Connection getKoneksi() {

        if (koneksi == null) {

            try {

                String url =
                        "jdbc:mysql://localhost:3306/db_waste_management";

                String user = "root";

                String password = "";

                DriverManager.registerDriver(
                        new com.mysql.cj.jdbc.Driver());

                koneksi =
                        DriverManager.getConnection(
                                url,
                                user,
                                password);

            } catch (SQLException e) {

                System.out.println(e.getMessage());
            }
        }

        return koneksi;
    }
}