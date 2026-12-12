package edu.oakland.csi3370;

import java.io.IOException;
import java.io.InputStream;
import java.time.Clock;
import java.util.List;
import java.util.Properties;

import edu.oakland.csi3370.equipment.domain.EquipmentStatus;
import edu.oakland.csi3370.equipment.domain.Faculty;
import edu.oakland.csi3370.equipment.domain.StaffMember;
import edu.oakland.csi3370.equipment.domain.Student;
import edu.oakland.csi3370.equipment.domain.User;
import edu.oakland.csi3370.equipment.notification.EmailNotificationService;
import edu.oakland.csi3370.equipment.notification.INotificationService;
import edu.oakland.csi3370.equipment.repository.ICheckoutRepository;
import edu.oakland.csi3370.equipment.repository.IEquipmentRepository;
import edu.oakland.csi3370.equipment.repository.IReservationRepository;
import edu.oakland.csi3370.equipment.repository.InMemoryCheckoutRepository;
import edu.oakland.csi3370.equipment.repository.InMemoryEquipmentRepository;
import edu.oakland.csi3370.equipment.repository.InMemoryReservationRepository;
import edu.oakland.csi3370.equipment.repository.InMemoryUserRepository;
import edu.oakland.csi3370.equipment.service.CheckoutConfiguration;
import edu.oakland.csi3370.equipment.service.CheckoutService;
import edu.oakland.csi3370.equipment.service.EquipmentService;
import edu.oakland.csi3370.equipment.service.ReservationLimitPolicy;
import edu.oakland.csi3370.equipment.service.ReservationService;

/**
 * Creates the application's objects and connects them with plain constructor
 * injection (no framework container). Services only see the repository
 * interfaces. this is the one place that picks the in-memory implementations.
 */
public class EquipmentReservationApplication {

    public static final Long SAMPLE_STUDENT_ID = 1L;
    public static final Long SAMPLE_FACULTY_ID = 2L;
    public static final Long SAMPLE_STAFF_ID = 3L;

    private final InMemoryUserRepository userRepository;
    private final EquipmentService equipmentService;
    private final ReservationService reservationService;
    private final CheckoutService checkoutService;

    public EquipmentReservationApplication() {
        CheckoutConfiguration configuration = new CheckoutConfiguration();
        Clock clock = configuration.clock();
        Properties properties = loadProperties();
        ReservationLimitPolicy limitPolicy = configuration.reservationLimitPolicy(
                Integer.parseInt(properties.getProperty("equipment.student.max-active", "3")),
                Integer.parseInt(properties.getProperty("equipment.student.loan-days", "7")),
                Integer.parseInt(properties.getProperty("equipment.faculty.max-active", "5")),
                Integer.parseInt(properties.getProperty("equipment.faculty.loan-days", "14")),
                Integer.parseInt(properties.getProperty("equipment.staff.max-active", "10")),
                Integer.parseInt(properties.getProperty("equipment.staff.loan-days", "14"))
        );

        IEquipmentRepository equipmentRepository = new InMemoryEquipmentRepository();
        IReservationRepository reservationRepository = new InMemoryReservationRepository();
        ICheckoutRepository checkoutRepository = new InMemoryCheckoutRepository();
        INotificationService notificationService = new EmailNotificationService();
        this.userRepository = new InMemoryUserRepository();

        this.equipmentService = new EquipmentService(equipmentRepository, userRepository);
        this.reservationService = new ReservationService(reservationRepository, equipmentRepository,
                userRepository, checkoutRepository, notificationService, limitPolicy, clock);
        this.checkoutService = new CheckoutService(checkoutRepository, equipmentRepository,
                reservationRepository, userRepository, notificationService, limitPolicy, clock);
    }

    /**
     * Same items the UI used to hard-code, now created through the real
     * services.
     */
    public static EquipmentReservationApplication withSampleData() {
        EquipmentReservationApplication app = new EquipmentReservationApplication();
        loadSampleData(app.userRepository, app.equipmentService, app.checkoutService);
        return app;
    }

    /**
     * Adds the sample users, equipment and checkouts. Used by the JavaFX UI
     * (withSampleData) and by the REST API (RestApiApplication).
     */
    public static void loadSampleData(InMemoryUserRepository users, EquipmentService equipment,
            CheckoutService checkouts) {
        users.add(new Student(SAMPLE_STUDENT_ID, "Alice Student", "alice@oakland.edu"));
        users.add(new Faculty(SAMPLE_FACULTY_ID, "Bob Faculty", "bob@oakland.edu"));
        users.add(new StaffMember(SAMPLE_STAFF_ID, "Carol Staff", "carol@oakland.edu"));

        equipment.addEquipment(SAMPLE_STAFF_ID, 101L, "Canon EOS R5", "Camera", EquipmentStatus.AVAILABLE);
        equipment.addEquipment(SAMPLE_STAFF_ID, 102L, "Sony A7 IV", "Camera", EquipmentStatus.AVAILABLE);
        equipment.addEquipment(SAMPLE_STAFF_ID, 103L, "Shure SM7B", "Mic", EquipmentStatus.AVAILABLE);
        equipment.addEquipment(SAMPLE_STAFF_ID, 104L, "Rode NTG5 Shotgun", "Mic", EquipmentStatus.AVAILABLE);
        equipment.addEquipment(SAMPLE_STAFF_ID, 105L, "Dell XPS 15", "Laptop", EquipmentStatus.AVAILABLE);
        equipment.addEquipment(SAMPLE_STAFF_ID, 106L, "ThinkPad X1 Carbon", "Laptop", EquipmentStatus.AVAILABLE);
        equipment.addEquipment(SAMPLE_STAFF_ID, 107L, "Sony FX3 Cinema Camera", "Camera", EquipmentStatus.AVAILABLE);
        equipment.addEquipment(SAMPLE_STAFF_ID, 108L, "MacBook Pro 16\" M3 Max", "Laptop", EquipmentStatus.AVAILABLE);

        checkouts.checkoutEquipment(SAMPLE_STAFF_ID, SAMPLE_STUDENT_ID, 107L);
        checkouts.checkoutEquipment(SAMPLE_STAFF_ID, SAMPLE_STUDENT_ID, 108L);
        checkouts.checkoutEquipment(SAMPLE_STAFF_ID, SAMPLE_FACULTY_ID, 102L);
        checkouts.checkoutEquipment(SAMPLE_STAFF_ID, SAMPLE_FACULTY_ID, 104L);
        checkouts.checkoutEquipment(SAMPLE_STAFF_ID, SAMPLE_FACULTY_ID, 106L);
    }

    public List<User> getUsers() {
        return userRepository.findAll();
    }

    public EquipmentService getEquipmentService() {
        return equipmentService;
    }

    public ReservationService getReservationService() {
        return reservationService;
    }

    public CheckoutService getCheckoutService() {
        return checkoutService;
    }

    private static Properties loadProperties() {
        Properties properties = new Properties();

        try (InputStream input = EquipmentReservationApplication.class
                .getResourceAsStream("/application.properties")) {

            if (input != null) {
                properties.load(input);
            }

        } catch (IOException e) {
            throw new IllegalStateException(
                    "Unable to load application.properties", e);
        }

        return properties;
    }

}
