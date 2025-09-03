package project;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class BusDAO {
    public List<Bus> getAllBuses() {
        List<Bus> list = new ArrayList<>();
        String sql = "SELECT * FROM buses ORDER BY travel_date, id";
        try (Connection con = DBConnection.getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {

            while (rs.next()) {
                list.add(new Bus(
                        rs.getInt("id"),
                        rs.getString("bus_name"),
                        rs.getString("source"),
                        rs.getString("destination"),
                        rs.getString("travel_date"),
                        rs.getInt("seats_available"),
                        rs.getDouble("fare")
                ));
            }
        } catch (Exception e) {
            System.err.println("getAllBuses error: " + e.getMessage());
        }
        return list;
    }

    public List<Bus> searchBuses(String source, String destination, String date) {
        List<Bus> list = new ArrayList<>();
        String sql = "SELECT * FROM buses WHERE source=? AND destination=? AND travel_date=?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement pst = con.prepareStatement(sql)) {

            pst.setString(1, source);
            pst.setString(2, destination);
            pst.setString(3, date);

            try (ResultSet rs = pst.executeQuery()) {
                while (rs.next()) {
                    list.add(new Bus(
                            rs.getInt("id"),
                            rs.getString("bus_name"),
                            rs.getString("source"),
                            rs.getString("destination"),
                            rs.getString("travel_date"),
                            rs.getInt("seats_available"),
                            rs.getDouble("fare")
                    ));
                }
            }
        } catch (Exception e) {
            System.err.println("searchBuses error: " + e.getMessage());
        }
        return list;
    }

    public Bus getBusById(int busId) {
        String sql = "SELECT * FROM buses WHERE id=?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement pst = con.prepareStatement(sql)) {
            pst.setInt(1, busId);
            try (ResultSet rs = pst.executeQuery()) {
                if (rs.next()) {
                    return new Bus(
                            rs.getInt("id"),
                            rs.getString("bus_name"),
                            rs.getString("source"),
                            rs.getString("destination"),
                            rs.getString("travel_date"),
                            rs.getInt("seats_available"),
                            rs.getDouble("fare")
                    );
                }
            }
        } catch (Exception e) {
            System.err.println("getBusById error: " + e.getMessage());
        }
        return null;
    }

    public boolean updateSeats(int busId, int seats) {
        String sql = "UPDATE buses SET seats_available = seats_available - ? WHERE id=? AND seats_available >= ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement pst = con.prepareStatement(sql)) {
            pst.setInt(1, seats);
            pst.setInt(2, busId);
            pst.setInt(3, seats);
            return pst.executeUpdate() > 0;
        } catch (Exception e) {
            System.err.println("updateSeats error: " + e.getMessage());
            return false;
        }
    }

    public boolean restoreSeats(int busId, int seats) {
        String sql = "UPDATE buses SET seats_available = seats_available + ? WHERE id=?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement pst = con.prepareStatement(sql)) {
            pst.setInt(1, seats);
            pst.setInt(2, busId);
            return pst.executeUpdate() > 0;
        } catch (Exception e) {
            System.err.println("restoreSeats error: " + e.getMessage());
            return false;
        }
    }
}
