package com.hotel.luxuryhotel.repository;

import com.hotel.luxuryhotel.entity.Room;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RoomRepository extends JpaRepository<Room, Integer> {
}