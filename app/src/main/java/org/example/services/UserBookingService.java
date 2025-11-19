package org.example.services;
import com.fasterxml.jackson.core.type.TypeReference;
import org.example.entities.Ticket;
import org.example.entities.Train;
import org.example.entities.User;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.example.util.UserServiceUtil;

import java.io.IOException;
import java.util.List;
import java.io.File;
import java.util.Optional;
import java.util.Scanner;

public class UserBookingService {
    User user;
    List<User>userList;
    private static final ObjectMapper object_mapper = new ObjectMapper();
    private static final String USER_PATH = "C:/Users/HP/Desktop/IRCTC/app/src/main/java/org/example/localDB/user.json";
    private List<User> loadUsers() throws IOException {
        File users = new File(USER_PATH);
        return object_mapper.readValue(users, new TypeReference<List<User>>(){});
    }
    public UserBookingService() throws IOException {
        userList = loadUsers();
    }
    public UserBookingService(User user) throws IOException {
        this.user = user;
        userList = loadUsers();
    }
    public Boolean loginUser() {
        Optional<User> foundUser = userList.stream().filter(user1 ->{
            return user1.getName().equals(user.getName()) && UserServiceUtil.checkPassword(user.getPassword(),user1.getHashedPassword());
        }).findFirst();
        return foundUser.isPresent();
    }
    public Boolean signUpUser(User user) {
        try{
            userList.add(user);
            saveToFile();
            return Boolean.TRUE;
        }catch(Exception e){
            System.out.println("Something went wrong"+ e);
            return Boolean.FALSE;
        }
    }
    public void saveToFile() throws IOException {
        File file = new File(USER_PATH);
        object_mapper.writeValue(file, userList);
        // json ->  Object -: Deserialize
        // Object -> json -: Serialize

    }
    public void fetchBooking() {
        user.printTickets();
    }
    public Boolean cancelBooking(){

        Scanner s = new Scanner(System.in);
        System.out.println("Enter the ticket id to cancel");
        String ticketId = s.next();

        if (ticketId == null || ticketId.isEmpty()) {
            System.out.println("Ticket ID cannot be null or empty.");
            return Boolean.FALSE;
        }

        String finalTicketId1 = ticketId;  //Because strings are immutable
        boolean removed = user.getTicketsBooked().removeIf(ticket -> ticket.getTicketId().equals(finalTicketId1));
        //user.getTicketsBooked().removeIf(Ticket -> Ticket.getTicketId().equals(finalTicketId));
        if (removed) {
            System.out.println("Ticket with ID " + ticketId + " has been canceled.");
            return Boolean.TRUE;
        }else{
            System.out.println("No ticket found with ID " + ticketId);
            return Boolean.FALSE;
        }
    }
    public List<List<Integer>> fetchSeats(Train train){
        if (train == null) {
            System.out.println("Train is null");
            return null;
        }
        if (train.getSeats() == null) {
            System.out.println("Seats are null for train: " + train.getTrainId());
            return null;
        }
        return train.getSeats();
    }
    public Boolean bookTrainSeat(Train train, int row, int seat) {
        try{
            TrainService trainService = new TrainService();
            List<List<Integer>> seats = train.getSeats();
            if (row >= 0 && row < seats.size() && seat >= 0 && seat < seats.get(row).size()) {
                if (seats.get(row).get(seat) == 0) {
                    seats.get(row).set(seat, 1);
                    train.setSeats(seats);
                    trainService.addTrain(train);
                    return true; // Booking successful
                } else {
                    return false; // Seat is already booked
                }
            } else {
                return false; // Invalid row or seat index
            }
        }catch (IOException ex){
            System.out.println("Something went wrong"+ ex);
            return Boolean.FALSE;
        }
    }
    public List<Train> getTrains(String source,String destination) {
        try {
            TrainService trainService = new TrainService();
           return trainService.searchTrains(source,destination);
        }catch(Exception e){
            System.out.println("Something went wrong " + e);
            return null;
        }
    }
}
