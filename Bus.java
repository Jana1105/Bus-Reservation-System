package project;
public class Bus {
    private int id;
    private String busName;
    private String source;
    private String destination;
    private String travelDate; // yyyy-MM-dd
    private int seatsAvailable;
    private double fare;

    public Bus(int id, String busName, String source, String destination, String travelDate, int seatsAvailable, double fare) {
        this.id = id;
        this.busName = busName;
        this.source = source;
        this.destination = destination;
        this.travelDate = travelDate;
        this.seatsAvailable = seatsAvailable;
        this.fare = fare;
    }

    public int getId() { return id; }
    public String getBusName() { return busName; }
    public String getSource() { return source; }
    public String getDestination() { return destination; }
    public String getTravelDate() { return travelDate; }
    public int getSeatsAvailable() { return seatsAvailable; }
    public double getFare() { return fare; }

    @Override
    public String toString() {
        return String.format("%d | %s | %s -> %s | %s | Seats: %d | Fare: Rs.%.2f",
                id, busName, source, destination, travelDate, seatsAvailable, fare);
    }
}
