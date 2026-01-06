/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package model;

/**
 *
 * @author U ksaad
 */
import java.sql.DriverManager;
import java.sql.*;

public class SQL_Model {

    Connection con;
    Statement st;
    ResultSet rs;

    //connection
    public SQL_Model() {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            con = DriverManager.getConnection("jdbc:mysql://localhost:3306/lost_found_db", "root", "");
            st = con.createStatement();
            System.out.println("DB is Connected");
        } catch (Exception e) {
            System.out.println(e);
        }

    }

    public int RegisterUser(String username, String fullname, String phoneNo, String email, String password) {
        int status = 0;
        String sql = "INSERT INTO user(username, fullname,phoneNo,email, password) VALUES ('" + username + "','" + fullname + "','" + phoneNo + "','" + email + "','" + password + "')";
        try {
            status = st.executeUpdate(sql);
        } catch (Exception e) {
            System.out.println(e);
        }
        return status;
    }

    public ResultSet loginUser(String email, String password) {

        String sql = "select * from user where email = '" + email + "' and password = '" + password + "'";
        try {
            rs = st.executeQuery(sql);
        } catch (Exception e) {
            System.out.println(e);
        }
        return rs;
    }

    public void autoMatchFoundItem(int foundId, String name, String color, String location) {

        String sql = "SELECT lostItemId FROM lostItems "
                + "WHERE ( "
                + "   LOWER(itemName) LIKE LOWER('%" + name + "%') "
                + "   OR LOWER('" + name + "') LIKE LOWER(CONCAT('%', itemName, '%')) "
                + ") "
                + "AND ( "
                + "   LOWER(color) LIKE LOWER('%" + color + "%') "
                + "   OR LOWER('" + color + "') LIKE LOWER(CONCAT('%', color, '%')) "
                + ") "
                + "AND ( "
                + "   LOWER(location) LIKE LOWER('%" + location + "%') "
                + "   OR LOWER('" + location + "') LIKE LOWER(CONCAT('%', location, '%')) "
                + ")";

        try {
            ResultSet rsMatch = st.executeQuery(sql);
            while (rsMatch.next()) {
                int lostId = rsMatch.getInt("lostItemId");
                createMatchItem(lostId, foundId);
            }
        } catch (Exception e) {
            System.out.println(e);
        }
    }

    public void autoMatchLostItem(int lostId, String name, String color, String location) {

        String matchSql = "SELECT foundItemId FROM foundItems "
                + "WHERE ( "
                + "   LOWER(itemName) LIKE LOWER('%" + name + "%') "
                + "   OR LOWER('" + name + "') LIKE LOWER(CONCAT('%', itemName, '%')) "
                + ") "
                + "AND ( "
                + "   LOWER(color) LIKE LOWER('%" + color + "%') "
                + "   OR LOWER('" + color + "') LIKE LOWER(CONCAT('%', color, '%')) "
                + ") "
                + "AND ( "
                + "   LOWER(location) LIKE LOWER('%" + location + "%') "
                + "   OR LOWER('" + location + "') LIKE LOWER(CONCAT('%', location, '%')) "
                + ")";

        try {
            ResultSet rsMatch = st.executeQuery(matchSql);

            while (rsMatch.next()) {
                int foundId = rsMatch.getInt("foundItemId");
                createMatchItem(lostId, foundId);
            }
        } catch (Exception e) {
            System.out.println(e);
        }
    }

    public int createFoundItemReport(String name, int userId, String desc, String color,
            String location, Timestamp date) {

        int status = 0;
        String sql = "INSERT INTO foundItems(itemName,userId, description, color, location, date) "
                + "VALUES ('" + name + "','" + userId + "','" + desc + "','" + color + "','" + location + "','" + date + "')";

        try {
            status = st.executeUpdate(sql);

            ResultSet rsId = st.executeQuery("SELECT LAST_INSERT_ID()");
            if (rsId.next()) {
                int foundId = rsId.getInt(1);

                autoMatchFoundItem(foundId, name, color, location);
            }
        } catch (Exception e) {
            System.out.println(e);
        }
        return status;
    }

    public int createLostItemReport(String name, int userId, String desc, String color, String location, java.sql.Timestamp date) {
        int status = 0;
        String sql = "INSERT INTO lostItems(itemName,userId, description, color,location,date) VALUES ('" + name + "','" + userId + "','" + desc + "','" + color + "','" + location + "','" + date + "')";
        try {
            status = st.executeUpdate(sql);

            ResultSet rsId = st.executeQuery("SELECT LAST_INSERT_ID()");
            if (rsId.next()) {
                int lostId = rsId.getInt(1);

                // 🔁 AUTO MATCH CALL
                autoMatchLostItem(lostId, name, color, location);
            }
        } catch (Exception e) {
            System.out.println(e);
        }
        return status;
    }

    public ResultSet getLostItems(int userId, String name) {
        String sql;
        if (name.equals("")) {

            sql = "select * from lostItems where userId = '" + userId + "'";
        } else {

            sql = "select * from lostItems where userId = '" + userId + "' and itemName = '" + name + "' ";
        }
        try {
            rs = st.executeQuery(sql);
        } catch (Exception e) {
            System.out.println(e);
        }
        return rs;
    }

    public ResultSet getFoundItems(int userId, String name) {
        String sql;
        if (name.equals("")) {

            sql = "select * from foundItems where userId = '" + userId + "'";
        } else {

            sql = "select * from foundItems where userId = '" + userId + "' and itemName = '" + name + "' ";
        }
        try {
            rs = st.executeQuery(sql);
        } catch (Exception e) {
            System.out.println(e);
        }
        return rs;
    }

    public int removeFoundItem(int id) {
        int status = 0;
        String sql = "delete from founditems where foundItemId = '" + id + "'";
        try {
            status = st.executeUpdate(sql);

        } catch (Exception e) {
            System.out.println(e);
        }
        return status;

    }

    public int updateFoundItem(int id, String itemName, String desc, String color, String location, java.sql.Timestamp date) {
        int status = 0;
        String sql = "update founditems set itemName = '" + itemName + "' where foundItemId = '" + id + "'";
        try {
            status = st.executeUpdate(sql);
        } catch (Exception e) {
            System.out.println(e);
        }
        return status;

    }

    public int createMatchItem(int lostId, int foundId) {
        int status = 0;
        String sql = "INSERT INTO matchitems(lostItemId, foundItemId) "
                + "VALUES (" + lostId + "," + foundId + ")";
        try {
            Statement st2 = con.createStatement();
            status = st2.executeUpdate(sql);
        } catch (Exception e) {
            System.out.println(e);
        }
        return status;
    }

    public ResultSet getMatchedItems(int userId) {

        ResultSet rsMatched = null;

        String sql
                = "SELECT m.matchId,m.status, "
                + "l.lostItemId, l.itemName AS lostItemName, l.color, l.location, l.date AS lostDate, "
                + "f.foundItemId, f.itemName AS foundItemName, f.date AS foundDate "
                + "FROM matchitems m "
                + "JOIN lostItems l ON m.lostItemId = l.lostItemId "
                + "JOIN foundItems f ON m.foundItemId = f.foundItemId "
                + "WHERE l.userId = " + userId;

        try {
            Statement st2 = con.createStatement();
            rsMatched = st2.executeQuery(sql);
        } catch (Exception e) {
            System.out.println(e);
        }

        return rsMatched;
    }

    public int createClaimRequestByMatchId(int userId, int matchId) {
        int status = 0;
        try {
            String getItemsSql = "SELECT lostItemId, foundItemId FROM matchitems WHERE matchId = " + matchId;
            ResultSet rs = st.executeQuery(getItemsSql);
            if (rs.next()) {
                int lostItemId = rs.getInt("lostItemId");
                int foundItemId = rs.getInt("foundItemId");

                String insertSql = "INSERT INTO claimRequests(userId, matchId,lostItemId, foundItemId) "
                        + "VALUES (" + userId + ", '"+matchId+"'," + lostItemId + ", " + foundItemId + ")";
                status = st.executeUpdate(insertSql);

                String updateSql
                        = "UPDATE matchitems SET status = 'claimed' WHERE matchId = " + matchId;

                st.executeUpdate(updateSql);
            }

        } catch (Exception e) {
            System.out.println("Error creating claim request: " + e);
        }
        return status;
    }

    public int getUserDataCount(String tableName, int userId) {
        int count = 0;
        try {
            String sql = "SELECT COUNT(*) AS total FROM " + tableName + " WHERE userId = " + userId;
            ResultSet rs = st.executeQuery(sql);
            if (rs.next()) {
                count = rs.getInt("total");
            }
        } catch (Exception e) {
            System.out.println("Error counting data in " + tableName + ": " + e);
        }
        return count;
    }

    public int getUserMatchCount(int userId) {
        int count = 0;
        try {
            String sql = "SELECT COUNT(*) AS total "
                    + "FROM matchitems m "
                    + "JOIN lostItems l ON m.lostItemId = l.lostItemId "
                    + "WHERE l.userId = " + userId;

            ResultSet rs = st.executeQuery(sql);
            if (rs.next()) {
                count = rs.getInt("total");
            }
        } catch (Exception e) {
            System.out.println(e);
        }
        return count;
    }

    public ResultSet getclaimRequest() {

        String sql;
        sql = "SELECT c.claimId, c.status, c.requestDate, "
                + "l.itemName AS lostItemName, l.color, l.location, l.date AS lostDate, "
                + "f.itemName AS foundItemName, f.date AS foundDate, "
                + "u.userId, u.username, u.email, u.phoneNo "
                + "FROM claimrequests c "
                + "JOIN lostItems l ON c.lostItemId = l.lostItemId "
                + "JOIN foundItems f ON c.foundItemId = f.foundItemId "
                + "JOIN user u ON c.userId = u.userId";
        try {
            rs = st.executeQuery(sql);
        } catch (Exception e) {
            System.out.println(e);
        }
        return rs;

    }

    public int updateRequestStatus(int claimId, String status) {

        int statuss = 0;
        try {
            String sql = "update claimrequests set status = '" + status + "' where claimId = '" + claimId + "'";
            statuss = st.executeUpdate(sql);

        } catch (Exception e) {

            System.out.println(e);
        }
        return statuss;
    }

    public int admincheck(int userId) {

        int status = 0;
        try {
            String sql = "select * from user where userId = '" + userId + "'";
            rs = st.executeQuery(sql);

            if (rs.next()) {
                if ("true".equals(rs.getString("admin"))) {
                    status = 1;
                }
            }
        } catch (Exception e) {

            System.out.println(e);
        }
        return status;
    }
}
