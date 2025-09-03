package project;
public class Booking {
    private int id;
    private String passengerName;
    private int busId;
    private int seatsBooked;
    private double totalFare;

    public Booking(int id, String passengerName, int busId, int seatsBooked, double totalFare) {
        this.id = id;
        this.passengerName = passengerName;
        this.busId = busId;
        this.seatsBooked = seatsBooked;
        this.totalFare = totalFare;
    }

    public int getId() { return id; }
    public String getPassengerName() { return passengerName; }
    public int getBusId() { return busId; }
    public int getSeatsBooked() { return seatsBooked; }
    public double getTotalFare() { return totalFare; }

    @Override
    public String toString() {
        return String.format("%d | Passenger: %s | Bus ID: %d | Seats: %d | Total Fare: Rs.%.2f",
                id, passengerName, busId, seatsBooked, totalFare);
    }
}