import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Scanner;

/*
 * Hotel Reservation System
 * CodeAlpha Java Programming Internship - Task 4
 *
 * Console based application. Run it and use the menu numbers.
 */
public class Main {

    private static Scanner sc = new Scanner(System.in);
    private static Hotel hotel = new Hotel("Sunrise Grand Hotel");

    public static void main(String[] args) {
        showBanner();

        boolean running = true;
        while (running) {
            showMenu();
            String choice = sc.nextLine().trim();

            if (choice.equals("1")) {
                showAllRooms();
            } else if (choice.equals("2")) {
                searchRooms();
            } else if (choice.equals("3")) {
                bookRoom();
            } else if (choice.equals("4")) {
                cancelBooking();
            } else if (choice.equals("5")) {
                viewBooking();
            } else if (choice.equals("6")) {
                myBookings();
            } else if (choice.equals("0")) {
                System.out.println();
                System.out.println("  Thank you for visiting " + hotel.getName() + ". Have a nice day!");
                System.out.println();
                running = false;
            } else {
                System.out.println();
                System.out.println("  Invalid choice. Please enter a number shown in the menu.");
            }
        }
        sc.close();
    }

    private static void showBanner() {
        System.out.println();
        System.out.println("==================================================================");
        System.out.println("             S U N R I S E   G R A N D   H O T E L");
        System.out.println("                 Online Room Reservation System");
        System.out.println("==================================================================");
        System.out.println("  Today : " + LocalDate.now() + "     Rooms : Standard / Deluxe / Suite");
        System.out.println("==================================================================");
    }

    private static void showMenu() {
        System.out.println();
        System.out.println("--------------------------- MAIN MENU ----------------------------");
        System.out.println("   1. View all rooms");
        System.out.println("   2. Search available rooms");
        System.out.println("   3. Book a room");
        System.out.println("   4. Cancel a reservation");
        System.out.println("   5. View booking details");
        System.out.println("   6. My bookings");
        System.out.println("   0. Exit");
        System.out.println("------------------------------------------------------------------");
        System.out.print("   Enter your choice : ");
    }

    private static void showAllRooms() {
        LocalDate today = LocalDate.now();
        LocalDate tomorrow = today.plusDays(1);

        System.out.println();
        System.out.println("  ROOM LIST   (status shown for tonight, " + today + ")");
        System.out.println("  +----------+------------+----------------+-----------+");
        System.out.println("  | Room No. | Category   | Price / Night  | Status    |");
        System.out.println("  +----------+------------+----------------+-----------+");
        for (Room r : hotel.getRooms()) {
            String status = "Available";
            if (!hotel.isAvailable(r.getRoomNumber(), today, tomorrow)) {
                status = "Booked";
            }
            System.out.printf("  | %-8d | %-10s | %-14s | %-9s |%n",
                    r.getRoomNumber(), r.getCategory(), money(r.getPricePerNight()), status);
        }
        System.out.println("  +----------+------------+----------------+-----------+");
    }

    private static void searchRooms() {
        System.out.println();
        System.out.println("  SEARCH AVAILABLE ROOMS");

        LocalDate checkIn = askDate("  Check-in date  (yyyy-mm-dd) : ");
        if (checkIn == null) {
            return;
        }
        LocalDate checkOut = askDate("  Check-out date (yyyy-mm-dd) : ");
        if (checkOut == null) {
            return;
        }
        if (!checkOut.isAfter(checkIn)) {
            System.out.println("  Check-out date must be after the check-in date.");
            return;
        }

        String category = askCategory();
        List<Room> free = hotel.searchRooms(category, checkIn, checkOut);
        if (free.isEmpty()) {
            System.out.println();
            System.out.println("  Sorry, no room is free for these dates.");
            return;
        }

        System.out.println();
        System.out.println("  " + free.size() + " room(s) available from " + checkIn + " to " + checkOut);
        printRooms(free);
    }

    private static void bookRoom() {
        System.out.println();
        System.out.println("  NEW BOOKING");

        System.out.print("  Guest name    : ");
        String name = sc.nextLine().trim();
        if (!name.matches("[a-zA-Z ]{3,30}")) {
            System.out.println("  Please enter a proper name (only letters, 3 to 30 characters).");
            return;
        }

        System.out.print("  Mobile number : ");
        String phone = sc.nextLine().trim();
        if (!phone.matches("[0-9]{10}")) {
            System.out.println("  Mobile number must be exactly 10 digits.");
            return;
        }

        LocalDate checkIn = askDate("  Check-in date  (yyyy-mm-dd) : ");
        if (checkIn == null) {
            return;
        }
        LocalDate checkOut = askDate("  Check-out date (yyyy-mm-dd) : ");
        if (checkOut == null) {
            return;
        }
        if (checkIn.isBefore(LocalDate.now())) {
            System.out.println("  Check-in date cannot be in the past.");
            return;
        }
        if (!checkOut.isAfter(checkIn)) {
            System.out.println("  Check-out date must be after the check-in date.");
            return;
        }

        String category = askCategory();
        List<Room> free = hotel.searchRooms(category, checkIn, checkOut);
        if (free.isEmpty()) {
            System.out.println();
            System.out.println("  Sorry, no room is free for these dates.");
            return;
        }
        System.out.println();
        printRooms(free);

        System.out.print("  Enter the room number you want : ");
        int roomNumber = toInt(sc.nextLine().trim());
        Room room = hotel.findRoom(roomNumber);
        if (room == null || !hotel.isAvailable(roomNumber, checkIn, checkOut)) {
            System.out.println("  That room is not available. Please try again.");
            return;
        }

        double amount = hotel.calculateAmount(room, checkIn, checkOut);
        long nights = ChronoUnit.DAYS.between(checkIn, checkOut);

        System.out.println();
        System.out.println("  ------------- BILL SUMMARY -------------");
        System.out.printf("   Room %d  (%s)%n", room.getRoomNumber(), room.getCategory());
        System.out.printf("   %d night(s)  x  %s%n", nights, money(room.getPricePerNight()));
        System.out.println("  ----------------------------------------");
        System.out.printf("   Total payable :  %s%n", money(amount));
        System.out.println("  ----------------------------------------");

        System.out.print("  Confirm this booking and pay now? (y/n) : ");
        if (!sc.nextLine().trim().equalsIgnoreCase("y")) {
            System.out.println("  Booking dropped. Nothing was charged.");
            return;
        }

        System.out.println("  Payment mode :  1. UPI   2. Card   3. Cash at hotel");
        System.out.print("  Enter choice : ");
        String modeChoice = sc.nextLine().trim();
        String mode = "Cash at hotel";
        if (modeChoice.equals("1")) {
            mode = "UPI";
        } else if (modeChoice.equals("2")) {
            mode = "Card";
        }

        Payment payment = new Payment(amount, mode);
        if (!payment.process()) {
            System.out.println("  Payment failed, booking was not confirmed.");
            return;
        }

        Booking booking = hotel.book(name, phone, roomNumber, checkIn, checkOut, payment.getPaymentId());
        if (booking == null) {
            System.out.println("  Sorry, that room just got booked. Please try another one.");
            return;
        }

        System.out.println();
        System.out.println("  Booking confirmed. Please keep the booking id safe.");
        printSlip(booking);
    }

    private static void cancelBooking() {
        System.out.println();
        System.out.print("  Enter booking id to cancel (example BK1001) : ");
        String id = sc.nextLine().trim();

        Booking b = hotel.findBooking(id);
        if (b == null) {
            System.out.println("  No booking found with this id.");
            return;
        }
        if (!b.isActive()) {
            System.out.println("  This booking is already cancelled.");
            return;
        }

        printSlip(b);
        System.out.print("  Are you sure you want to cancel it? (y/n) : ");
        if (!sc.nextLine().trim().equalsIgnoreCase("y")) {
            System.out.println("  Okay, the booking is still active.");
            return;
        }

        hotel.cancelBooking(b.getBookingId());
        System.out.println();
        System.out.println("  Booking " + b.getBookingId() + " has been cancelled.");
        System.out.println("  Refund of " + money(b.getAmount()) + " will be credited in 5-7 working days.");
    }

    private static void viewBooking() {
        System.out.println();
        System.out.print("  Enter booking id (example BK1001) : ");
        String id = sc.nextLine().trim();

        Booking b = hotel.findBooking(id);
        if (b == null) {
            System.out.println("  No booking found with this id.");
            return;
        }
        printSlip(b);
    }

    private static void myBookings() {
        System.out.println();
        System.out.print("  Enter guest name : ");
        String name = sc.nextLine().trim();

        List<Booking> list = hotel.findByGuest(name);
        if (list.isEmpty()) {
            System.out.println("  No booking found for " + name + ".");
            return;
        }

        System.out.println();
        System.out.println("  BOOKINGS OF " + name.toUpperCase());
        System.out.println("  +------------+----------------+------+------------+------------+-----------+");
        System.out.println("  | Booking ID | Guest          | Room | Check-In   | Check-Out  | Status    |");
        System.out.println("  +------------+----------------+------+------------+------------+-----------+");
        for (Booking b : list) {
            System.out.printf("  | %-10s | %-14s | %-4d | %-10s | %-10s | %-9s |%n",
                    b.getBookingId(), fit(b.getGuestName(), 14), b.getRoomNumber(),
                    b.getCheckIn(), b.getCheckOut(), b.getStatus());
        }
        System.out.println("  +------------+----------------+------+------------+------------+-----------+");
    }

    private static void printRooms(List<Room> list) {
        System.out.println("  +----------+------------+----------------+");
        System.out.println("  | Room No. | Category   | Price / Night  |");
        System.out.println("  +----------+------------+----------------+");
        for (Room r : list) {
            System.out.printf("  | %-8d | %-10s | %-14s |%n",
                    r.getRoomNumber(), r.getCategory(), money(r.getPricePerNight()));
        }
        System.out.println("  +----------+------------+----------------+");
    }

    private static void printSlip(Booking b) {
        Room room = hotel.findRoom(b.getRoomNumber());
        String roomText = b.getRoomNumber() + "  (" + (room == null ? "-" : room.getCategory()) + ")";

        System.out.println();
        System.out.println("  +----------------------------------------------------+");
        System.out.println("  |             BOOKING  CONFIRMATION  SLIP            |");
        System.out.println("  +----------------------------------------------------+");
        System.out.printf("  | Booking ID   : %-35s |%n", b.getBookingId());
        System.out.printf("  | Guest name   : %-35s |%n", fit(b.getGuestName(), 35));
        System.out.printf("  | Mobile       : %-35s |%n", b.getPhone());
        System.out.printf("  | Room         : %-35s |%n", roomText);
        System.out.printf("  | Check-in     : %-35s |%n", b.getCheckIn());
        System.out.printf("  | Check-out    : %-35s |%n", b.getCheckOut());
        System.out.printf("  | Nights       : %-35d |%n", b.getNights());
        System.out.printf("  | Amount       : %-35s |%n", money(b.getAmount()));
        System.out.printf("  | Payment ID   : %-35s |%n", b.getPaymentId());
        System.out.printf("  | Status       : %-35s |%n", b.getStatus());
        System.out.println("  +----------------------------------------------------+");
    }

    private static String askCategory() {
        System.out.println("  Category :  1. Standard   2. Deluxe   3. Suite   4. All");
        System.out.print("  Enter choice : ");
        String c = sc.nextLine().trim();
        if (c.equals("1")) {
            return "Standard";
        }
        if (c.equals("2")) {
            return "Deluxe";
        }
        if (c.equals("3")) {
            return "Suite";
        }
        return null;            // null is treated as "all categories"
    }

    private static LocalDate askDate(String label) {
        System.out.print(label);
        String text = sc.nextLine().trim();
        try {
            return LocalDate.parse(text);
        } catch (DateTimeParseException e) {
            System.out.println("  Wrong date format. Please use yyyy-mm-dd, for example 2026-08-25.");
            return null;
        }
    }

    private static int toInt(String text) {
        try {
            return Integer.parseInt(text);
        } catch (NumberFormatException e) {
            return -1;
        }
    }

    private static String money(double amount) {
        return String.format("Rs. %.2f", amount);
    }

    // keeps the table columns straight when a name is too long
    private static String fit(String text, int width) {
        if (text.length() <= width) {
            return text;
        }
        return text.substring(0, width - 1) + ".";
    }
}
