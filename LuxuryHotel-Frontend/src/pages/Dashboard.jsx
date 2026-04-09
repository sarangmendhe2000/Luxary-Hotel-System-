import { useEffect, useState, useContext } from "react";
import API from "../services/api";
import { AuthContext } from "../context/AuthContext";
import { useNavigate } from "react-router-dom";

function Dashboard() {
  const [rooms, setRooms] = useState([]);
  const { logout } = useContext(AuthContext);
  const navigate = useNavigate();

  const handleBooking = (room) => {
    navigate("/booking", { state: { room } });
  };

  useEffect(() => {
    const loadRooms = async () => {
      try {
        const response = await API.get("/rooms");

        console.log("ROOM API RESPONSE:", response);

        // ✅ Handle both response formats
        const roomData = response.data?.data || response.data;

        setRooms(roomData);
      } catch (error) {
        console.error("Error fetching rooms", error);
      }
    };

    loadRooms();
  }, []);

  const handleLogout = () => {
    logout();
    navigate("/");
  };

  return (
    <div className="min-h-screen bg-gray-100 p-6">
      {/* Navbar */}
      <div className="flex justify-between items-center mb-6">
        <h1 className="text-2xl font-bold">Luxury Hotel Dashboard</h1>
        <button
          onClick={handleLogout}
          className="bg-red-500 text-white px-4 py-2 rounded-lg"
        >
          Logout
        </button>
      </div>

      {/* Rooms */}
      <div className="grid grid-cols-1 md:grid-cols-3 gap-6">
        {rooms.map((room, index) => (
          <div
            key={room.id || index} // ✅ safe key
            className="bg-white p-4 rounded-xl shadow"
          >
            <h2 className="text-xl font-semibold mb-2">
              {/* ✅ fallback values */}
              Room {room.roomNumber || 101 + index} - {room.type || "Standard"}
            </h2>

            <p className="text-gray-600">₹{room.price}/night</p>
            <button
              onClick={() => handleBooking(room)}
              className="bg-blue-500 text-white px-4 py-2 rounded mt-2"
            >
              Book Now
            </button>
          </div>
        ))}
      </div>
    </div>
  );
}

export default Dashboard;
