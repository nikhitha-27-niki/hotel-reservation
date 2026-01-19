package com.example.demo.service;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import org.springframework.stereotype.Service;

import com.example.demo.model.Room;

@Service
public class BookingService {

    private List<Room> rooms = new ArrayList<>();

    public BookingService() {

        // Floors 1–9 (10 rooms each)
        for (int floor = 1; floor <= 9; floor++) {
            for (int r = 1; r <= 10; r++) {
                rooms.add(new Room(floor * 100 + r));
            }
        }

        // Floor 10 (7 rooms)
        for (int r = 1; r <= 7; r++) {
            rooms.add(new Room(1000 + r));
        }
    }

    public List<Room> getAllRooms() {
        return rooms;
    }

    public void resetRooms() {
        for (Room room : rooms) {
            room.setBooked(false);
        }
    }

    public void randomOccupy() {
        Random random = new Random();
        for (Room room : rooms) {
            room.setBooked(random.nextBoolean());
        }
    }

    //BOOKING 

    public void bookRooms(int count) {

        if (count <= 0 || count > 5) return;

        List<Room> bookedNow = new ArrayList<>();

        // STEP 1: Find a floor that already has booked rooms
        int targetFloor = -1;

        for (int floor = 1; floor <= 10; floor++) {
            for (Room room : rooms) {
                if (room.isBooked() && room.getRoomNumber() / 100 == floor) {
                    targetFloor = floor;
                    break;
                }
            }
            if (targetFloor != -1) break;
        }

        // STEP 2: Take remaining free rooms from that floor (PARTIAL allowed)
        if (targetFloor != -1) {
            for (Room room : rooms) {
                if (!room.isBooked()
                        && room.getRoomNumber() / 100 == targetFloor
                        && bookedNow.size() < count) {

                    bookedNow.add(room);
                }
            }
        }

        // STEP 3: If still rooms needed → travel-time logic
        if (bookedNow.size() < count) {

            List<Room> freeRooms = new ArrayList<>();

            for (Room room : rooms) {
                if (!room.isBooked() && !bookedNow.contains(room)) {
                    freeRooms.add(room);
                }
            }

            int remaining = count - bookedNow.size();
            int minTime = Integer.MAX_VALUE;
            List<Room> bestSet = new ArrayList<>();

            for (int i = 0; i <= freeRooms.size() - remaining; i++) {

                List<Room> tempSet = freeRooms.subList(i, i + remaining);

                Room start = bookedNow.isEmpty()
                        ? tempSet.get(0)
                        : bookedNow.get(0);

                int time = calculateTravelTime(
                        start,
                        tempSet.get(tempSet.size() - 1)
                );

                if (time < minTime) {
                    minTime = time;
                    bestSet = new ArrayList<>(tempSet);
                }
            }

            bookedNow.addAll(bestSet);
        }

        // STEP 4: Final booking
        for (Room room : bookedNow) {
            room.setBooked(true);
        }
    }

    

    private int getLastBookedFloor() {

        int lastFloor = -1;

        for (Room room : rooms) {
            if (room.isBooked()) {
                lastFloor = room.getRoomNumber() / 100;
            }
        }

        return lastFloor;
    }

    private int calculateTravelTime(Room r1, Room r2) {

        int floor1 = r1.getRoomNumber() / 100;
        int floor2 = r2.getRoomNumber() / 100;

        int verticalTime = Math.abs(floor1 - floor2) * 2;
        int horizontalTime = Math.abs(r1.getRoomNumber() - r2.getRoomNumber());

        return verticalTime + horizontalTime;
    }
}
