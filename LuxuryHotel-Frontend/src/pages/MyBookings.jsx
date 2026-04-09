import React, { useEffect, useState } from "react";

const MyBookings = () => {
  const [bookings, setBookings] = useState([]);

  useEffect(() => {
    const fetchBookings = async () => {
      try {
        const token = localStorage.getItem("token");

        const response = await fetch("http://localhost:8080/api/bookings/my", {
          headers: {
            Authorization: `Bearer ${token}`,
          },
        });

        const data = await response.json();

        console.log("Bookings:", data);

        setBookings(data);
      } catch (error) {
        console.error("Error:", error);
      }
    };

    fetchBookings(); // ✅ called inside useEffect
  }, []);

  return (
    <div className="min-h-screen bg-gray-100 p-6">
      <h2 className="text-2xl font-bold mb-4">My Bookings</h2>

      {bookings.length > 0 ? (
        bookings.map((booking, index) => (
          <div
            key={booking.bookingId || index}
            className="bg-white p-4 mb-4 rounded-xl shadow"
          >
            <p><strong>Room:</strong> {booking.roomId}</p>
            <p><strong>Check-In:</strong> {booking.checkInDate}</p>
            <p><strong>Check-Out:</strong> {booking.checkOutDate}</p>
            <p><strong>Status:</strong> {booking.status}</p>
          </div>
        ))
      ) : (
        <p>No bookings found</p>
      )}
    </div>
  );
};

export default MyBookings;