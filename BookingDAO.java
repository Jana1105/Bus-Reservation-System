package project;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class BookingDAO {
    public boolean addBooking(String passengerName, int busId, int seatsBooked, double totalFare) {
        String sql = "INSERT INTO bookings (passenger_name, bus_id, seats_booked, total_fare) VALUES (?,?,?,?)";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement pst = con.prepareStatement(sql)) {
            pst.setString(1, passengerName);
            pst.setInt(2, busId);
            pst.setInt(3, seatsBooked);
            pst.setDouble(4, totalFare);
            return pst.executeUpdate() > 0;
        } catch (Exception e) {
            System.err.println("addBooking error: " + e.getMessage());
            return false;
        }
    }

    public List<Booking> getAllBookings() {
        List<Booking> list = new ArrayList<>();
        String sql = "SELECT * FROM bookings ORDER BY booking_date DESC";
        try (Connection con = DBConnection.getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                list.add(new Booking(
                        rs.getInt("id"),
                        rs.getString("passenger_name"),
                        rs.getInt("bus_id"),
                        rs.getInt("seats_booked"),
                        rs.getDouble("total_fare")
                ));
            }
        } catch (Exception e) {
            System.err.println("getAllBookings error: " + e.getMessage());
        }
        return list;
    }

    public Booking getBookingById(int bookingId) {
        String sql = "SELECT * FROM bookings WHERE id=?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement pst = con.prepareStatement(sql)) {
            pst.setInt(1, bookingId);
            try (ResultSet rs = pst.executeQuery()) {
                if (rs.next()) {
                    return new Booking(
                            rs.getInt("id"),
                            rs.getString("passenger_name"),
                            rs.getInt("bus_id"),
                            rs.getInt("seats_booked"),
                            rs.getDouble("total_fare")
                    );
                }
            }
        } catch (Exception e) {
            System.err.println("getBookingById error: " + e.getMessage());
        }
        return null;
    }

    public boolean cancelBooking(int bookingId) {
        String sql = "DELETE FROM bookings WHERE id=?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement pst = con.prepareStatement(sql)) {
            pst.setInt(1, bookingId);
            return pst.executeUpdate() > 0;
        } catch (Exception e) {
            System.err.println("cancelBooking error: " + e.getMessage());
            return false;
        }
    }

    public List<String> getAllBookingsDetailed() {
        List<String> list = new ArrayList<>();
        String sql = "SELECT b.id, b.passenger_name, b.seats_booked, b.total_fare, b.booking_date, " +
                "bu.id AS bus_id, bu.bus_name, bu.source, bu.destination, bu.travel_date " +
                "FROM bookings b JOIN buses bu ON b.bus_id = bu.id ORDER BY b.booking_date DESC";
        try (Connection con = DBConnection.getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                String line = String.format("Booking ID: %d | Passenger: %s | Bus: %s (ID:%d) | Route: %s -> %s | Date: %s | Seats: %d | Total Fare: Rs.%.2f | Booked At: %s",
                        rs.getInt("id"),
                        rs.getString("passenger_name"),
                        rs.getString("bus_name"),
                        rs.getInt("bus_id"),
                        rs.getString("source"),
                        rs.getString("destination"),
                        rs.getString("travel_date"),
                        rs.getInt("seats_booked"),
                        rs.getDouble("total_fare"),
                        rs.getTimestamp("booking_date").toString()
                );
                list.add(line);
            }
        } catch (Exception e) {
            System.err.println("getAllBookingsDetailed error: " + e.getMessage());
        }
        return list;
    }
}
