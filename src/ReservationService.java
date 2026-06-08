import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class ReservationService {

    private List<Student> students;
    private List<Equipment> equipmentList;
    private List<Reservation> reservations;

    private DiscountPolicy discountPolicy;

    private int reservationCounter = 1;

    public ReservationService(List<Student> students, List<Equipment> equipmentList, DiscountPolicy discountPolicy) {
        this.students = students;
        this.equipmentList = equipmentList;
        this.discountPolicy = discountPolicy;
        reservations = new ArrayList<>();
    }

    public Reservation createReservation(String studentId, String equipmentId, int days) {
        if (days < 1 || days > 14) {
            throw new IllegalArgumentException(
                    "Liczba dni musi być 1-14");
        }

        Student student = students.stream()
                .filter(s -> s.getId().equals(studentId))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Brak studenta"));

        Equipment equipment = equipmentList.stream()
                .filter(e -> e.getId().equals(equipmentId))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Brak sprzętu"));

        if (!equipment.isAvailable()) {
            throw new IllegalArgumentException("Sprzęt" + equipmentId + "niedostępny");
        }

        equipment.setAvailable(false);

        String reservationId = String.format("R%03d", reservationCounter++);

        Reservation reservation = new Reservation(reservationId, student, equipment, days);

        reservations.add(reservation);

        return reservation;
    }

    public void returnEquipment(String reservationId) {


        Reservation reservation = reservations.stream()
                .filter(r -> r.getId().equals(reservationId))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Nie znaleziono rezerwacji."));

        if (reservation.getStatus()
                != ReservationStatus.ACTIVE) {

            throw new IllegalArgumentException("Rezerwacja nie jest aktywna.");
        }

        reservation.setStatus(ReservationStatus.RETURNED);

        reservation.getEquipment().setAvailable(true);

        double totalCost = reservation.calculateTotalCost(discountPolicy);

        int points = (int) (totalCost / 10);

        reservation.getStudent().addPoints(points);
        System.out.println("Zwrócono sprzęt. Student otrzymał " + points + " punktów lojalnościowych.");
    }

    public List<Reservation> getReservations() {
        return reservations;
    }

    public void printActiveReservations() {

        System.out.println("\n=== AKTYWNE REZERWACJE ===");

        List<Reservation> activeReservations = reservations.stream()
                .filter(r -> r.getStatus() == ReservationStatus.ACTIVE)
                .toList();

        if (activeReservations.isEmpty()) {
            System.out.println("Brak aktywnych rezerwacji.");
            return;
        }

        activeReservations.forEach(r -> System.out.println(r.getDisplayText()));
    }

    public double getRevenue() {

        return reservations.stream()
                .filter(r -> r.getStatus() == ReservationStatus.RETURNED)
                .mapToDouble(r -> r.calculateTotalCost(discountPolicy))
                .sum();
    }
    public void printReport() {

        System.out.println("\n=== ZAKOŃCZONE REZERWACJE ===");

        reservations.stream()
                .filter(r -> r.getStatus() == ReservationStatus.RETURNED)
                .forEach(r -> {
                    double cost = r.calculateTotalCost(discountPolicy);

                    System.out.println(
                            r.getDisplayText() + " | koszt: " + String.format("%.2f", cost) + " PLN");
                });

        System.out.println();

        System.out.println("Łączny przychód: " + String.format("%.2f", getRevenue()) + " PLN");

        Student bestStudent = students.stream()
                        .max(Comparator.comparingInt(Student::getLoyaltyPoints))
                        .orElse(null);

        if (bestStudent != null) {
            System.out.println(
                    "Najwięcej punktów posiada: "
                            + bestStudent.getFullName()
                            + " ("
                            + bestStudent.getLoyaltyPoints()
                            + " pkt)");
        }
    }
}