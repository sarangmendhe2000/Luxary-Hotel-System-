import React, { useState } from "react";
import { useLocation } from "react-router-dom";

const BookingPage = () => {
  const location = useLocation();
  const room = location.state?.room;

  const [checkInDate, setCheckInDate] = useState("");
  const [checkOutDate, setCheckOutDate] = useState("");

  const handleConfirmBooking = async () => {
    try {
      const userId = localStorage.getItem("userId");
      const token = localStorage.getItem("token");

      const bookingData = {
        userId: Number(userId),
        roomId: room.roomId || room.id, // handle both cases
        checkInDate,
        checkOutDate,
      };

      console.log("Booking Data:", bookingData);

      const response = await fetch(
        "http://localhost:8080/api/bookings/book?roomId=" +
          room.roomId +
          "&checkIn=" +
          checkInDate +
          "&checkOut=" +
          checkOutDate,
        {
          method: "POST",
          headers: {
            "Content-Type": "application/json",
            Authorization: `Bearer ${token}`,
          },
          body: JSON.stringify(bookingData),
        },
      );

      if (response.ok) {
        alert("✅ Booking Confirmed!");
      } else {
        const error = await response.text();
        alert("❌ Booking Failed: " + error);
      }
    } catch (err) {
      console.error(err);
      alert("❌ Something went wrong");
    }
  };

  return (
    <div className="p-5">
      <h2 className="text-2xl font-bold mb-4">Book Room</h2>

      <p>
        <strong>Room Number:</strong> {room?.roomNumber}
      </p>

      <div className="mt-4">
        <label>Check-In Date:</label>
        <input
          type="date"
          value={checkInDate}
          onChange={(e) => setCheckInDate(e.target.value)}
          className="border p-2 block"
        />
      </div>

      <div className="mt-4">
        <label>Check-Out Date:</label>
        <input
          type="date"
          value={checkOutDate}
          onChange={(e) => setCheckOutDate(e.target.value)}
          className="border p-2 block"
        />
      </div>

      <button
        onClick={handleConfirmBooking}
        className="bg-green-500 text-white px-4 py-2 mt-4 rounded"
      >
        Confirm Booking
      </button>
    </div>
  );
};

export default BookingPage;
