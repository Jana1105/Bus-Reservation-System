package project;
import java.util.List;
import java.util.Scanner;

public class MainApp {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        BusDAO busDAO = new BusDAO();
        BookingDAO bookingDAO = new BookingDAO();

        while (true) {
            System.out.println("\n=== Bus Ticket Booking System ===");
            System.out.println("1. View All Buses");
            System.out.println("2. Search Buses");
            System.out.println("3. Book Ticket");
            System.out.println("4. View All Bookings (detailed)");
            System.out.println("5. Cancel Booking");
            System.out.println("6. Exit");
            System.out.print("Enter choice: ");
            int choice = -1;
            try {
                choice = Integer.parseInt(sc.nextLine().trim());
            } catch (NumberFormatException nfe) {
                System.out.println("Invalid input, enter a number.");
                continue;
            }

            switch (choice) {
                case 1:
                    List<Bus> buses = busDAO.getAllBuses();
                    if (buses.isEmpty()) System.out.println("No buses available.");
                    buses.forEach(System.out::println);
                    break;
                case 2:
                    System.out.print("Enter Source: ");
                    String src = sc.nextLine().trim();
                    System.out.print("Enter Destination: ");
                    String dest = sc.nextLine().trim();
                    System.out.print("Enter Date (YYYY-MM-DD): ");
                    String date = sc.nextLine().trim();
                    List<Bus> results = busDAO.searchBuses(src, dest, date);
                    if (results.isEmpty()) {
                        System.out.println("No buses found for the given route/date.");
                    } else {
                        results.forEach(System.out::println);
                    }
                    break;
                case 3:
                    System.out.print("Enter Passenger Name: ");
                    String name = sc.nextLine().trim();
                    System.out.print("Enter Bus ID: ");
                    int busId;
                    try {
                        busId = Integer.parseInt(sc.nextLine().trim());
                    } catch (NumberFormatException nfe) {
                        System.out.println("Invalid Bus ID.");
                        break;
                    }
                    System.out.print("Enter Seats to Book: ");
                    int seats;
                    try {
                        seats = Integer.parseInt(sc.nextLine().trim());
                    } catch (NumberFormatException nfe) {
                        System.out.println("Invalid seats number.");
                        break;
                    }

                    Bus selectedBus = busDAO.getBusById(busId);
                    if (selectedBus == null) {
                        System.out.println("Bus not found.");
                        break;
                    }

                    if (seats <= 0) {
                        System.out.println("Seats must be at least 1.");
                        break;
                    }

                    if (selectedBus.getSeatsAvailable() < seats) {
                        System.out.println("Not enough seats available. Available: " + selectedBus.getSeatsAvailable());
                        break;
                    }

                    boolean updated = busDAO.updateSeats(busId, seats);
                    if (!updated) {
                        System.out.println("Failed to reserve seats (concurrent booking or DB error). Try again.");
                        break;
                    }

                    double totalFare = seats * selectedBus.getFare();
                    boolean booked = bookingDAO.addBooking(name, busId, seats, totalFare);
                    if (booked) {
                        System.out.println("Booking successful! Total Fare: Rs." + String.format("%.2f", totalFare));
                    } else {
                        // rollback seats if booking failed
                        System.out.println("Booking failed. Rolling back seat reservation.");
                        busDAO.restoreSeats(busId, seats);
                    }
                    break;
                case 4:
                    List<String> details = bookingDAO.getAllBookingsDetailed();
                    if (details.isEmpty()) System.out.println("No bookings found.");
                    details.forEach(System.out::println);
                    break;
                case 5:
                    System.out.print("Enter Booking ID to cancel: ");
                    int bookingId;
                    try {
                        bookingId = Integer.parseInt(sc.nextLine().trim());
                    } catch (NumberFormatException nfe) {
                        System.out.println("Invalid Booking ID.");
                        break;
                    }
                    Booking toCancel = bookingDAO.getBookingById(bookingId);
                    if (toCancel == null) {
                        System.out.println("Booking not found.");
                        break;
                    }
                    boolean cancelled = bookingDAO.cancelBooking(bookingId);
                    if (cancelled) {
                        busDAO.restoreSeats(toCancel.getBusId(), toCancel.getSeatsBooked());
                        System.out.println("Booking cancelled and seats restored.");
                    } else {
                        System.out.println("Failed to cancel booking.");
                    }
                    break;
                case 6:
                    System.out.println("Exiting...");
                    sc.close();
                    return;
                default:
                    System.out.println("Invalid Choice.");
            }
        }
    }
}