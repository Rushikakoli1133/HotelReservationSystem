import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

/*
 * One reservation made by a guest.
 * Objects of this class are also the rows we keep in data/bookings.txt
 */
public class Booking {

    private String bookingId;
    private String guestName;
    private String phone;
    private int roomNumber;
    private LocalDate checkIn;
    private LocalDate checkOut;
    private double amount;
    private String status;      // CONFIRMED or CANCELLED
    private String paymentId;

    public Booking(String bookingId, String guestName, String phone, int roomNumber,
                   LocalDate checkIn, LocalDate checkOut, double amount,
                   String status, String paymentId) {
        this.bookingId = bookingId;
        this.guestName = guestName;
        this.phone = phone;
        this.roomNumber = roomNumber;
        this.checkIn = checkIn;
        this.checkOut = checkOut;
        this.amount = amount;
        this.status = status;
        this.paymentId = paymentId;
    }

    public String getBookingId() {
        return bookingId;
    }

    public String getGuestName() {
        return guestName;
    }

    public String getPhone() {
        return phone;
    }

    public int getRoomNumber() {
        return roomNumber;
    }

    public LocalDate getCheckIn() {
        return checkIn;
    }

    public LocalDate getCheckOut() {
        return checkOut;
    }

    public double getAmount() {
        return amount;
    }

    public String getStatus() {
        return status;
    }

    public String getPaymentId() {
        return paymentId;
    }

    public int getNights() {
        return (int) ChronoUnit.DAYS.between(checkIn, checkOut);
    }

    public boolean isActive() {
        return status.equals("CONFIRMED");
    }

    public void cancel() {
        this.status = "CANCELLED";
    }

    // one booking = one line in the file, fields separated by |
    public String toFileLine() {
        return bookingId + "|" + guestName + "|" + phone + "|" + roomNumber + "|"
                + checkIn + "|" + checkOut + "|" + amount + "|" + status + "|" + paymentId;
    }

    public static Booking fromFileLine(String line) {
        String[] part = line.split("[|]");
        if (part.length != 9) {
            return null;        // broken line, skip it
        }
        return new Booking(part[0], part[1], part[2], Integer.parseInt(part[3]),
                LocalDate.parse(part[4]), LocalDate.parse(part[5]),
                Double.parseDouble(part[6]), part[7], part[8]);
    }
}
