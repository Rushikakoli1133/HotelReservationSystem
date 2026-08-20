# Hotel Reservation System

A console based hotel booking application written in core Java.
Made as **Task 4** of the CodeAlpha Java Programming Internship.

The program lets a user search rooms for a date range, book a room after a
simulated payment, view the booking slip and cancel a reservation. All bookings
are stored in a text file, so they are still there the next time the program is
opened.

---

## Features

- Search rooms by **date range** and by **category**
- Room categories - **Standard**, **Deluxe** and **Suite** with different prices
- Booking with guest name, mobile number, check-in and check-out dates
- **Payment simulation** (UPI / Card / Cash) with a generated transaction id
- Printed **booking confirmation slip**
- Cancel a reservation, which frees the room again for other guests
- View a booking by id, or list all bookings of a guest
- Bookings saved in `data/bookings.txt` using **File I/O**

## Rooms available

| Room numbers | Category | Price per night |
|---|---|---|
| 101 - 106 | Standard | Rs. 2500 |
| 201 - 205 | Deluxe   | Rs. 4200 |
| 301 - 303 | Suite    | Rs. 7500 |

## How to run

You need JDK 8 or above installed.

**Option 1 - double click `run.bat`** (Windows). It compiles and starts the program.

**Option 2 - command line:**

```
javac -d out src/*.java
java -cp out Main
```

Run the commands from the project folder, so that the `data` folder is created
in the right place.

## Project structure

```
HotelReservationSystem/
├── src/
│   ├── Main.java      - menu and all the screens
│   ├── Hotel.java     - rooms, bookings, availability, file read/write
│   ├── Room.java      - one room
│   ├── Booking.java   - one reservation
│   └── Payment.java   - simulated payment
├── data/
│   └── bookings.txt   - saved bookings (created automatically)
├── run.bat
└── README.md
```

## How the data is stored

Every booking is one line in `data/bookings.txt`, fields separated by `|` :

```
BK1001|Rahul Sharma|9876543210|201|2026-08-22|2026-08-25|12600.0|CONFIRMED|TXN559663
```

A cancelled booking is not deleted, its status is only changed to `CANCELLED`.
This way the hotel still has the record, but the room becomes free again.

## How availability is decided

A room is free for the asked dates only if no confirmed booking overlaps it.
Two stays overlap when

```
newCheckIn < oldCheckOut  AND  newCheckOut > oldCheckIn
```

So if one guest checks out on the 25th, another guest can check in on the 25th.

## Testing done

| What was tested | Result |
|---|---|
| Book a room and pay | Slip printed, line written to file |
| Restart the program | Old booking loaded back from file |
| Book overlapping dates for the same room | Room correctly hidden from the list |
| Book a room from the check-out day onwards | Room correctly shown as free |
| Cancel a booking | Status changed, room free again |
| Cancel the same booking twice | "Already cancelled" message |
| Wrong booking id | "No booking found" message |
| Name with numbers, phone not 10 digits | Rejected with a message |
| Date typed as 25-08-2026 | Rejected, correct format shown |
| Check-out date before check-in | Rejected |
| Check-in date in the past | Rejected |
| Booking id after a restart | Continues from the last saved id |

## Note

The payment part is only a **simulation** for the project. No real payment
gateway is connected, the program only generates a transaction id and shows a
short waiting message.
