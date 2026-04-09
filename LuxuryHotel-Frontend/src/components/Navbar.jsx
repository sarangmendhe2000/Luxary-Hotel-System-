import React from "react";
import { useNavigate } from "react-router-dom";

const Navbar = () => {
  const navigate = useNavigate();

  const token = localStorage.getItem("token");
  const fullName = localStorage.getItem("fullName");
  const firstName = fullName ? fullName.split(" ")[0] : "User";

  const handleLogout = () => {
    localStorage.clear();
    navigate("/login");
  };

  return (
    <div className="bg-gray-900 text-white px-6 py-3 flex justify-between items-center shadow-md">

      {/* 🔹 Logo */}
      <h1 
        className="text-xl font-bold cursor-pointer"
        onClick={() => navigate("/dashboard")}
      >
        🏨 Luxury Hotel
      </h1>

      {/* 🔹 Right Side */}
      <div className="flex items-center gap-4">

        {token ? (
          <>
            <span className="text-sm">
              Welcome, {firstName || "User"}
            </span>

            <button
              onClick={() => navigate("/dashboard")}
              className="bg-blue-500 px-3 py-1 rounded"
            >
              Rooms
            </button>

            <button
              onClick={() => navigate("/my-bookings")}
              className="bg-green-500 px-3 py-1 rounded"
            >
              My Bookings
            </button>

            <button
              onClick={handleLogout}
              className="bg-red-500 px-3 py-1 rounded"
            >
              Logout
            </button>
          </>
        ) : (
          <>
            <button
              onClick={() => navigate("/login")}
              className="bg-blue-500 px-3 py-1 rounded"
            >
              Login
            </button>

            <button
              onClick={() => navigate("/register")}
              className="bg-green-500 px-3 py-1 rounded"
            >
              Register
            </button>
          </>
        )}

      </div>
    </div>
  );
};

export default Navbar;