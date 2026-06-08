import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class Main {

    public static void main(String[] args) {

        List<Student> students = new ArrayList<>();

        students.add(new Student("S001", "Anna Kowalska", "12c", 120));

        students.add(new Student("S002", "Marek Nowak", "12c", 40));

        students.add(new Student("S003", "Julia Zielińska", "13a", 0));

        List<Equipment> equipment = new ArrayList<>();

        equipment.add(new LaptopSet("E001", "Lenovo ThinkPad Lab", 80, 32, true));

        equipment.add(new LaptopSet("E002", "Dell XPS Demo", 100, 16, false));

        equipment.add(new CameraKit("E003", "Sony Content Kit", 90, 3, true));

        equipment.add(new CameraKit("E004", "Canon Interview Kit", 70, 1, true));

        ReservationService service = new ReservationService(students, equipment, new LoyaltyDiscountPolicy());

        Scanner scanner = new Scanner(System.in);

        while (true) {

            System.out.println("""
                    1. Lista studentów
                    2. Lista sprzętu
                    3. Utwórz rezerwację
                    4. Zwróć sprzęt
                    5. Aktywne rezerwacje
                    6. Raport
                    0. Koniec
                    """);

            int option = Integer.parseInt(scanner.nextLine());

            switch (option) {

                case 1 -> {
                    System.out.println("\n=== STUDENCI ===");
                    students.forEach(System.out::println);
                }

                case 2 -> {
                    System.out.println("\n=== SPRZĘT ===");
                    equipment.forEach(e -> System.out.println(e.getDisplayText()));
                }

                case 3 -> {

                    try {

                        System.out.print("Podaj ID studenta: ");
                        String studentId = scanner.nextLine();

                        System.out.print("Podaj ID sprzętu: ");
                        String equipmentId = scanner.nextLine();

                        System.out.print("Podaj liczbę dni: ");
                        int days = Integer.parseInt(scanner.nextLine());

                        Reservation reservation = service.createReservation(studentId, equipmentId, days);

                        double cost = reservation.calculateTotalCost(new LoyaltyDiscountPolicy());

                        System.out.println();

                        System.out.println("Utworzono rezerwację " + reservation.getId());

                        System.out.println("Sprzęt: " + reservation.getEquipment().getName());

                        System.out.println("Koszt: " + String.format("%.2f", cost) + " PLN");

                        System.out.println("Status: " + reservation.getStatus());

                    } catch (Exception e) {

                        System.out.println("Błąd: " + e.getMessage());
                    }
                }

                case 4 -> {

                    try {

                        System.out.print("Podaj ID rezerwacji: ");

                        String reservationId = scanner.nextLine();

                        service.returnEquipment(reservationId);

                        System.out.println("Sprzęt został zwrócony.");

                    } catch (Exception e) {

                        System.out.println("Błąd: " + e.getMessage());
                    }
                }

                case 5 -> service.printActiveReservations();

                case 6 -> service.printReport();

                case 0 -> {

                    System.out.println(
                            "Zakończono program.");

                    return;
                }

                default -> System.out.println(
                        "Nieprawidłowa opcja.");
            }
        }
    }
}