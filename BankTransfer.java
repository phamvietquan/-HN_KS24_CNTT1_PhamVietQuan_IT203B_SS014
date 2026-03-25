import java.sql.*;

public class BankTransfer {
    public static void main(String[] args) {
        String url = "jdbc:mysql://localhost:3306/secure_transfer";
        String user = "root";
        String pass = "quan2908";
        String from = "ACC01";
        String to = "ACC02";
        double amount = 1000;
        try (Connection conn = DriverManager.getConnection(url, user, pass)) {
            conn.setAutoCommit(false);
            PreparedStatement ps = conn.prepareStatement(
                    "SELECT Balance FROM Accounts WHERE AccountId = ?");
            ps.setString(1, from);
            ResultSet rs = ps.executeQuery();
            if (!rs.next() || rs.getDouble(1) < amount)
                throw new Exception("Invalid");
            CallableStatement c1 = conn.prepareCall("{call sp_UpdateBalance(?,?)}");
            c1.setString(1, from);
            c1.setDouble(2, -amount);
            c1.execute();
            CallableStatement c2 = conn.prepareCall("{call sp_UpdateBalance(?,?)}");
            c2.setString(1, to);
            c2.setDouble(2, amount);
            c2.execute();
            conn.commit();
            ResultSet out = conn.createStatement()
                    .executeQuery("SELECT * FROM Accounts");
            while (out.next())
                System.out.println(out.getString(1) + " | " +
                        out.getString(2) + " | " +
                        out.getDouble(3));
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}