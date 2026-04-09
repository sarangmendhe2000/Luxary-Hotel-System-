import React, { useState, useEffect } from "react";
import { useLocation } from "react-router-dom";
import Calendar from "react-calendar";
import "react-calendar/dist/Calendar.css";

const BookingPage = () => {
  const location = useLocation();
  const room = location.state?.room;

  const [checkInDate, setCheckInDate] = useState("");
  const [checkOutDate, setCheckOutDate] = useState("");

  const [isAvailable, setIsAvailable] = useState(null);
  const [loading, setLoading] = useState(false);
  const [bookedDates, setBookedDates] = useState([]);

  // ✅ Fetch booked dates (FIXED LOGIC)
  useEffect(() => {
    const fetchBookings = async () => {
      try {
        const token = localStorage.getItem("token");

        const response = await fetch(
          `http://localhost:8080/api/bookings/room/${room.roomId}`,
          {
            headers: {
              Authorization: `Bearer ${token}`,
            },
          }
        );

        const data = await response.json();

        let dates = [];

        data.forEach((booking) => {
          let start = new Date(booking.checkInDate);
          let end = new Date(booking.checkOutDate);

          // ✅ FIX: checkout date NOT included
          while (start < end) {
            dates.push(new Date(start));
            start.setDate(start.getDate() + 1);
          }
        });

        setBookedDates(dates);
      } catch (error) {
        console.error("Error fetching bookings:", error);
      }
    };

    fetchBookings();
  }, [room.roomId]);

  // ✅ Check Availability
  const checkAvailability = async () => {
    if (!checkInDate || !checkOutDate) {
      alert("Please select dates first");
      return;
    }

    try {
      setLoading(true);
      const token = localStorage.getItem("token");

      const response = await fetch(
        `http://localhost:8080/api/bookings/check?roomId=${room.roomId}&checkIn=${checkInDate}&checkOut=${checkOutDate}`,
        {
          headers: {
            Authorization: `Bearer ${token}`,
          },
        }
      );

      if (response.ok) {
        const data = await response.json();
        setIsAvailable(data);
      } else {
        alert("Error checking availability");
      }
    } catch (error) {
      console.error(error);
      alert("Something went wrong");
    } finally {
      setLoading(false);
    }
  };

  // ✅ Confirm Booking
  const handleConfirmBooking = async () => {
    if (!isAvailable) {
      alert("Room is not available ❌");
      return;
    }

    try {
      const token = localStorage.getItem("token");

      const response = await fetch(
        `http://localhost:8080/api/bookings/book?roomId=${room.roomId}&checkIn=${checkInDate}&checkOut=${checkOutDate}`,
        {
          method: "POST",
          headers: {
            "Content-Type": "application/json",
            Authorization: `Bearer ${token}`,
          },
        }
      );

      if (response.ok) {
        alert("✅ Booking Confirmed!");
      } else {
        const error = await response.text();
        alert("❌ Booking Failed: " + error);
      }
    } catch (err) {
      console.error(err);
      alert("Something went wrong");
    }
  };

  return (
    <div className="p-6 flex gap-10">

      {/* LEFT SIDE */}
      <div className="w-1/2">
        <h2 className="text-2xl font-bold mb-4">Book Room</h2>

        <p>
          <strong>Room Number:</strong> {room?.roomNumber}
        </p>

        <div className="mt-4">
          <label>Check-In Date:</label>
          <input
            type="date"
            value={checkInDate}
            onChange={(e) => {
              setCheckInDate(e.target.value);
              setIsAvailable(null);
            }}
            className="border p-2 block"
          />
        </div>

        <div className="mt-4">
          <label>Check-Out Date:</label>
          <input
            type="date"
            value={checkOutDate}
            onChange={(e) => {
              setCheckOutDate(e.target.value);
              setIsAvailable(null);
            }}
            className="border p-2 block"
          />
        </div>

        <button
          onClick={checkAvailability}
          className="bg-blue-500 text-white px-4 py-2 mt-4 rounded"
        >
          {loading ? "Checking..." : "Check Availability"}
        </button>

        {isAvailable === true && (
          <p className="text-green-600 mt-3 font-semibold">
            ✅ Room is available
          </p>
        )}

        {isAvailable === false && (
          <p className="text-red-500 mt-3 font-semibold">
            ❌ Room not available
          </p>
        )}

        <button
          onClick={handleConfirmBooking}
          disabled={!isAvailable}
          className={`px-4 py-2 mt-4 rounded ${
            isAvailable
              ? "bg-green-500 text-white"
              : "bg-gray-400 text-white cursor-not-allowed"
          }`}
        >
          Confirm Booking
        </button>
      </div>

      {/* RIGHT SIDE - CALENDAR */}
      <div className="w-1/2">
        <h3 className="text-xl font-semibold mb-2">Availability Calendar</h3>

        <Calendar
          tileClassName={({ date }) => {
            const isBooked = bookedDates.some(
              (d) => d.toDateString() === date.toDateString()
            );

            return isBooked ? "bg-red-400 text-white" : "bg-green-100";
          }}
        />

        <div className="mt-4">
          <p>🟢 Available</p>
          <p>🔴 Booked</p>
          <p className="text-sm text-gray-600 mt-2">
            * Checkout date is available for booking
          </p>
        </div>
      </div>
    </div>
  );
};

export default BookingPage;