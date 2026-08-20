import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;

/*
 * Hotel keeps all the rooms and all the bookings together.
 * It is also the only class that touches the data file.
 */
public class Hotel {

    private static final String DATA_FOLDER = "data";
    private static final String BOOKING_FILE = DATA_FOLDER + File.separator + "bookings.txt";

    private String name;
    private List<Room> rooms = new ArrayList<Room>();
    private List<Booking> bookings = new ArrayList<Booking>();

    public Hotel(String name) {
        this.name = name;
        createRooms();
        loadBookings();
    }

    public String getName() {
        return name;
    }

    public List<Room> getRooms() {
        return rooms;
    }

    public List<Booking> getBookings() {
        return bookings;
    }

    // the hotel building is fixed, so the rooms are created here itself
    private void createRooms() {
        for (int no = 101; no <= 106; no++) {
            rooms.add(new Room(no, "Standard", 2500));
        }
        for (int no = 201; no <= 205; no++) {
            rooms.add(new Room(no, "Deluxe", 4200));
        }
        for (int no = 301; no <= 303; no++) {
            rooms.add(new Room(no, "Suite", 7500));
        }
    }

    public Room findRoom(int roomNumber) {
        for (Room r : rooms) {
            if (r.getRoomNumber() == roomNumber) {
                return r;
            }
        }
        return null;
    }

    /*
     * A room is free only if no confirmed booking overlaps with the given dates.
     * Two date ranges overlap when checkIn is before the other check-out
     * AND checkOut is after the other check-in.
     */
    public boolean isAvailable(int roomNumber, LocalDate checkIn, LocalDate checkOut) {
        for (Booking b : bookings) {
            if (b.getRoomNumber() != roomNumber || !b.isActive()) {
                continue;
            }
            if (checkIn.isBefore(b.getCheckOut()) && checkOut.isAfter(b.getCheckIn())) {
                return false;
            }
        }
        return true;
    }

    // category null means "show me every category"
    public List<Room> searchRooms(String category, LocalDate checkIn, LocalDate checkOut) {
        List<Room> free = new ArrayList<Room>();
        for (Room r : rooms) {
            if (category != null && !r.getCategory().equalsIgnoreCase(category)) {
                continue;
            }
            if (isAvailable(r.getRoomNumber(), checkIn, checkOut)) {
                free.add(r);
            }
        }
        return free;
    }

    public double calculateAmount(Room room, LocalDate checkIn, LocalDate checkOut) {
        long nights = ChronoUnit.DAYS.between(checkIn, checkOut);
        return nights * room.getPricePerNight();
    }

    public Booking book(String guestName, String phone, int roomNumber,
                        LocalDate checkIn, LocalDate checkOut, String paymentId) {
        Room room = findRoom(roomNumber);
        if (room == null || !isAvailable(roomNumber, checkIn, checkOut)) {
            return null;
        }
        Booking b = new Booking(nextBookingId(), guestName, phone, roomNumber, checkIn, checkOut,
                calculateAmount(room, checkIn, checkOut), "CONFIRMED", paymentId);
        bookings.add(b);
        saveBookings();
        return b;
    }

    public boolean cancelBooking(String bookingId) {
        Booking b = findBooking(bookingId);
        if (b == null || !b.isActive()) {
            return false;
        }
        b.cancel();
        saveBookings();
        return true;
    }

    public Booking findBooking(String bookingId) {
        for (Booking b : bookings) {
            if (b.getBookingId().equalsIgnoreCase(bookingId)) {
                return b;
            }
        }
        return null;
    }

    public List<Booking> findByGuest(String guestName) {
        List<Booking> list = new ArrayList<Booking>();
        for (Booking b : bookings) {
            if (b.getGuestName().equalsIgnoreCase(guestName)) {
                list.add(b);
            }
        }
        return list;
    }

    // BK1001, BK1002 ... continue from the highest id already saved
    private String nextBookingId() {
        int last = 1000;
        for (Booking b : bookings) {
            try {
                int number = Integer.parseInt(b.getBookingId().substring(2));
                if (number > last) {
                    last = number;
                }
            } catch (NumberFormatException e) {
                // ignore an id we cannot read
            }
        }
        return "BK" + (last + 1);
    }

    private void loadBookings() {
        File file = new File(BOOKING_FILE);
        if (!file.exists()) {
            return;             // first run, nothing saved yet
        }
        try (BufferedReader br = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = br.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty()) {
                    continue;
                }
                Booking b = Booking.fromFileLine(line);
                if (b != null) {
                    bookings.add(b);
                }
            }
        } catch (Exception e) {
            System.out.println("  Warning: old bookings could not be loaded (" + e.getMessage() + ")");
        }
    }

    public void saveBookings() {
        new File(DATA_FOLDER).mkdirs();
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(BOOKING_FILE))) {
            for (Booking b : bookings) {
                bw.write(b.toFileLine());
                bw.newLine();
            }
        } catch (IOException e) {
            System.out.println("  Warning: bookings could not be saved (" + e.getMessage() + ")");
        }
    }
}
