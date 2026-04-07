package com.hotel.luxuryhotel.chatbot;

import lombok.Data;

@Data
public class ChatSession {

    private String step; // CHECK_IN, CHECK_OUT, ROOM_ID

    private String checkInDate;
    private String checkOutDate;
    private Integer roomId;
}