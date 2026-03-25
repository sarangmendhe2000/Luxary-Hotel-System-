package com.hotel.luxuryhotel.service;

import com.hotel.luxuryhotel.entity.Room;
import com.hotel.luxuryhotel.repository.RoomRepository;

import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class RoomService {

    private final RoomRepository roomRepository;

    public RoomService(RoomRepository roomRepository) {
        this.roomRepository = roomRepository;
    }

    // ✅ Create Room
    public Room createRoom(Room room) {
        return roomRepository.save(room);
    }

    // ✅ Get All Rooms
    public List<Room> getAllRooms() {
        return roomRepository.findAll();
    }

    // ✅ Delete Room
    public void deleteRoom(Integer id) {
        roomRepository.deleteById(id);
    }

    public Optional<Room> getRoomById(Integer roomId) {
        return roomRepository.findById(roomId);
    }
}