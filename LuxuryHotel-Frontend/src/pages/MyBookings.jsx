import React, { useEffect, useState } from "react";

const MyBookings = () => {
  const [bookings, setBookings] = useState([]);

  // ✅ useEffect with async function inside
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
        setBookings(data);
      } catch (error) {
        console.error("Error:", error);
      }
    };

    fetchBookings();
  }, []);

  // ✅ Cancel Booking
  const handleCancel = async (id) => {
    try {
      const token = localStorage.getItem("token");

      const response = await fetch(
        `http://localhost:8080/api/bookings/cancel/${id}`,
        {
          method: "PUT",
          headers: {
            Authorization: `Bearer ${token}`,
          },
        }
      );

      if (response.ok) {
        alert("Booking Cancelled ❌");

        // ✅ Refresh bookings (re-fetch)
        const updatedResponse = await fetch(
          "http://localhost:8080/api/bookings/my",
          {
            headers: {
              Authorization: `Bearer ${token}`,
            },
          }
        );

        const updatedData = await updatedResponse.json();
        setBookings(updatedData);
      } else {
        alert("Failed to cancel booking");
      }
    } catch (error) {
      console.error(error);
    }
  };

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

            <p>
              <strong>Status:</strong>{" "}
              <span
                className={
                  booking.status === "CANCELLED"
                    ? "text-red-500"
                    : "text-green-600"
                }
              >
                {booking.status}
              </span>
            </p>

            {booking.status !== "CANCELLED" && (
              <button
                onClick={() => handleCancel(booking.bookingId)}
                className="bg-red-500 text-white px-3 py-1 rounded mt-2"
              >
                Cancel Booking
              </button>
            )}
          </div>
        ))
      ) : (
        <p>No bookings found</p>
      )}
    </div>
  );
};

export default MyBookings;