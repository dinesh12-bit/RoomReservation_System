package com.project;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.Scanner;

public class RoomReservationSystem {

    private static final String URL = "jdbc:mysql://localhost:3306/hotel_db";
    private static final String USERNAME = "root";
    private static final String PASSWORD = "YOUR_DATABASE_PASWORD";

    public static void main(String[] args) {

        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            System.out.println("MySQL JDBC Driver not found.");
            e.printStackTrace();
            return;
        }

        try (
                Connection connection =
                        DriverManager.getConnection(URL, USERNAME, PASSWORD);
                Scanner sc = new Scanner(System.in)
        ) {

            while (true) {

                System.out.println("\n===== HOTEL MANAGEMENT SYSTEM =====");
                System.out.println("1. Reserve a Room");
                System.out.println("2. View Reservations");
                System.out.println("3. Get Room Number");
                System.out.println("4. Update Reservation");
                System.out.println("5. Delete Reservation");
                System.out.println("6. Exit");

                System.out.print("Choose an option: ");

                int choice = sc.nextInt();

                switch (choice) {

                    case 1:
                        reserveRoom(connection, sc);
                        break;

                    case 2:
                        viewReservations(connection);
                        break;

                    case 3:
                        getRoomNumber(connection, sc);
                        break;

                    case 4:
                        updateReservation(connection, sc);
                        break;

                    case 5:
                        deleteReservation(connection, sc);
                        break;

                    case 6:
                        System.out.println(
                                "Thank you for using Hotel Management System."
                        );
                        return;

                    default:
                        System.out.println("Invalid choice. Try again.");
                }
            }

        } catch (SQLException e) {
            System.out.println("Database connection error.");
            e.printStackTrace();
        }
    }

    //  RESERVE ROOM

    private static void reserveRoom(
            Connection connection,
            Scanner sc) {

        System.out.print("Enter guest name: ");
        sc.nextLine();
        String guestName = sc.nextLine();

        System.out.print("Enter room number: ");
        int roomNumber = sc.nextInt();

        System.out.print("Enter contact number: ");
        String contactNumber = sc.next();

        String sql =
                "INSERT INTO reservation " +
                        "(guest_name, room_number, contact_number) " +
                        "VALUES (?, ?, ?)";

        try (PreparedStatement preparedStatement =
                     connection.prepareStatement(sql)) {

            preparedStatement.setString(1, guestName);
            preparedStatement.setInt(2, roomNumber);
            preparedStatement.setString(3, contactNumber);

            int rowsAffected =
                    preparedStatement.executeUpdate();

            if (rowsAffected > 0) {
                System.out.println("Reservation successful.");
            } else {
                System.out.println("Reservation failed.");
            }

        } catch (SQLException e) {
            System.out.println("Error while creating reservation.");
            e.printStackTrace();
        }
    }

    //  VIEW RESERVATIONS

    private static void viewReservations(
            Connection connection) {

        String sql = "SELECT * FROM reservation";

        try (
                PreparedStatement preparedStatement =
                        connection.prepareStatement(sql);
                ResultSet resultSet =
                        preparedStatement.executeQuery()
        ) {

            System.out.println("\n===== RESERVATIONS =====");

            boolean found = false;

            while (resultSet.next()) {

                found = true;

                int reservationId =
                        resultSet.getInt("reservation_id");

                String guestName =
                        resultSet.getString("guest_name");

                int roomNumber =
                        resultSet.getInt("room_number");

                String contactNumber =
                        resultSet.getString("contact_number");

                Timestamp reservationDate =
                        resultSet.getTimestamp("reservation_date");

                System.out.println(
                        "Reservation ID: " + reservationId
                );

                System.out.println(
                        "Guest Name: " + guestName
                );

                System.out.println(
                        "Room Number: " + roomNumber
                );

                System.out.println(
                        "Contact Number: " + contactNumber
                );

                System.out.println(
                        "Reservation Date: " + reservationDate
                );

                System.out.println("----------------------------");
            }

            if (!found) {
                System.out.println("No reservations found.");
            }

        } catch (SQLException e) {
            System.out.println("Error while viewing reservations.");
            e.printStackTrace();
        }
    }

    // GET ROOM NUMBER

    private static void getRoomNumber(
            Connection connection,
            Scanner sc) {

        System.out.print("Enter reservation ID: ");
        int reservationId = sc.nextInt();

        System.out.print("Enter guest name: ");
        sc.nextLine();
        String guestName = sc.nextLine();

        String sql =
                "SELECT room_number " +
                        "FROM reservation " +
                        "WHERE reservation_id = ? " +
                        "AND guest_name = ?";

        try (PreparedStatement preparedStatement =
                     connection.prepareStatement(sql)) {

            preparedStatement.setInt(1, reservationId);
            preparedStatement.setString(2, guestName);

            try (ResultSet resultSet =
                         preparedStatement.executeQuery()) {

                if (resultSet.next()) {

                    System.out.println(
                            "Room Number: " +
                                    resultSet.getInt("room_number")
                    );

                } else {

                    System.out.println(
                            "Reservation not found."
                    );
                }
            }

        } catch (SQLException e) {
            System.out.println("Error while getting room number.");
            e.printStackTrace();
        }
    }

    // UPDATE RESERVATION

    private static void updateReservation(
            Connection connection,
            Scanner sc) {

        System.out.print("Enter reservation ID for update: ");
        int reservationId = sc.nextInt();

        if (!reservationExists(connection, reservationId)) {

            System.out.println(
                    "Reservation not found."
            );

            return;
        }

        System.out.print("Enter new guest name: ");
        sc.nextLine();
        String guestName = sc.nextLine();

        System.out.print("Enter new room number: ");
        int roomNumber = sc.nextInt();

        System.out.print("Enter new contact number: ");
        String contactNumber = sc.next();

        String sql =
                "UPDATE reservation SET " +
                        "guest_name = ?, " +
                        "room_number = ?, " +
                        "contact_number = ? " +
                        "WHERE reservation_id = ?";

        try (PreparedStatement preparedStatement =
                     connection.prepareStatement(sql)) {

            preparedStatement.setString(1, guestName);
            preparedStatement.setInt(2, roomNumber);
            preparedStatement.setString(3, contactNumber);
            preparedStatement.setInt(4, reservationId);

            int rowsAffected =
                    preparedStatement.executeUpdate();

            if (rowsAffected > 0) {

                System.out.println(
                        "Reservation updated successfully."
                );

            } else {

                System.out.println(
                        "Reservation update failed."
                );
            }

        } catch (SQLException e) {
            System.out.println("Error while updating reservation.");
            e.printStackTrace();
        }
    }

    //  DELETE RESERVATION

    private static void deleteReservation(
            Connection connection,
            Scanner sc) {

        System.out.print("Enter reservation ID for delete: ");
        int reservationId = sc.nextInt();

        if (!reservationExists(connection, reservationId)) {

            System.out.println(
                    "Reservation not found."
            );

            return;
        }

        String sql =
                "DELETE FROM reservation " +
                        "WHERE reservation_id = ?";

        try (PreparedStatement preparedStatement =
                     connection.prepareStatement(sql)) {

            preparedStatement.setInt(1, reservationId);

            int rowsAffected =
                    preparedStatement.executeUpdate();

            if (rowsAffected > 0) {

                System.out.println(
                        "Reservation deleted successfully."
                );

            } else {

                System.out.println(
                        "Reservation deletion failed."
                );
            }

        } catch (SQLException e) {
            System.out.println("Error while deleting reservation.");
            e.printStackTrace();
        }
    }

    // CHECK RESERVATION

    private static boolean reservationExists(
            Connection connection,
            int reservationId) {

        String sql =
                "SELECT reservation_id " +
                        "FROM reservation " +
                        "WHERE reservation_id = ?";

        try (PreparedStatement preparedStatement =
                     connection.prepareStatement(sql)) {

            preparedStatement.setInt(1, reservationId);

            try (ResultSet resultSet =
                         preparedStatement.executeQuery()) {

                return resultSet.next();
            }

        } catch (SQLException e) {
            System.out.println(
                    "Error while checking reservation."
            );
            e.printStackTrace();
        }

        return false;
    }
}