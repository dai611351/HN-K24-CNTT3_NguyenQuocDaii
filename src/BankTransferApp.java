import java.sql.*;

public class BankTransferApp {

    private static final String URL = "jdbc:mysql://localhost:3306";
    private static final String USER = "root";
    private static final String PASSWORD = "dai@01082006";

    public static void main(String[] args) {

        String fromAccount = "ACC01";
        String toAccount = "ACC02";
        double amount = 1000;

        Connection conn = null;

        try {
            conn = DriverManager.getConnection(URL, USER, PASSWORD);

            conn.setAutoCommit(false);

            String checkSql = "SELECT Balance FROM Accounts WHERE AccountId = ?";
            PreparedStatement checkStmt = conn.prepareStatement(checkSql);
            checkStmt.setString(1, fromAccount);

            ResultSet rs = checkStmt.executeQuery();

            if (!rs.next()) {
                throw new Exception("Tài khoản gửi không tồn tại!");
            }

            double balance = rs.getDouble("Balance");

            if (balance < amount) {
                throw new Exception("Không đủ số dư!");
            }


            String callSql = "{CALL sp_UpdateBalance(?, ?)}";
            CallableStatement callStmt = conn.prepareCall(callSql);

            callStmt.setString(1, fromAccount);
            callStmt.setDouble(2, -amount);
            callStmt.execute();

            callStmt.setString(1, toAccount);
            callStmt.setDouble(2, amount);
            callStmt.execute();


            conn.commit();
            System.out.println(" Chuyển khoản thành công!");


            String resultSql = "SELECT * FROM Accounts WHERE AccountId IN (?, ?)";
            PreparedStatement resultStmt = conn.prepareStatement(resultSql);
            resultStmt.setString(1, fromAccount);
            resultStmt.setString(2, toAccount);

            ResultSet resultRs = resultStmt.executeQuery();

            System.out.println("\n===== KẾT QUẢ SAU CHUYỂN =====");
            while (resultRs.next()) {
                System.out.println(
                        resultRs.getString("AccountId") + " | " +
                                resultRs.getString("FullName") + " | " +
                                resultRs.getDouble("Balance")
                );
            }

        } catch (Exception e) {
            try {
                if (conn != null) {
                    conn.rollback();
                    System.out.println(" Lỗi xảy ra, đã rollback!");
                }
            } catch (SQLException ex) {
                ex.printStackTrace();
            }
            System.out.println("Chi tiết lỗi: " + e.getMessage());

        } finally {
            try {
                if (conn != null) conn.close();
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
    }
}