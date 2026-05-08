import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;
import org.hibernate.cfg.Configuration;
import org.hibernate.query.Query;

import com.klef.fsad.exam.Service;

import java.time.LocalDate;
import java.util.List;

public class ClientDemo {

    private static SessionFactory factory =
            new Configuration()
                .configure("hibernate.cfg.xml")
                .addAnnotatedClass(Service.class)
                .buildSessionFactory();

    public static void insertRecords() {
        Session session = factory.openSession();
        Transaction tx  = null;

        try {
            tx = session.beginTransaction();

            Service s1 = new Service(
                "Web Development",
                LocalDate.of(2024, 1, 15),
                "Active",
                "Full-stack web development service",
                15000.00
            );
            Service s2 = new Service(
                "Database Management",
                LocalDate.of(2024, 2, 20),
                "Pending",
                "MySQL database design and optimization",
                8000.00
            );
            Service s3 = new Service(
                "Cloud Hosting",
                LocalDate.of(2024, 3, 10),
                "Inactive",
                "AWS cloud infrastructure setup",
                12000.00
            );

            session.save(s1);
            session.save(s2);
            session.save(s3);

            tx.commit();
            System.out.println("Records inserted successfully!");
            System.out.println("Inserted: " + s1);
            System.out.println("Inserted: " + s2);
            System.out.println("Inserted: " + s3);

        } catch (Exception e) {
            if (tx != null) tx.rollback();
            System.err.println("Insert failed: " + e.getMessage());
            e.printStackTrace();
        } finally {
            session.close();
        }
    }

    public static void updateRecord(int id, String newName, String newStatus) {
        Session session = factory.openSession();
        Transaction tx  = null;

        try {
            tx = session.beginTransaction();

            String hql = "UPDATE Service s "
                       + "SET s.name = :newName, s.status = :newStatus "
                       + "WHERE s.id = :serviceId";

            Query<?> query = session.createQuery(hql);
            query.setParameter("newName",   newName);
            query.setParameter("newStatus", newStatus);
            query.setParameter("serviceId", id);

            int rows = query.executeUpdate();
            tx.commit();

            if (rows > 0) {
                System.out.println("Record with ID=" + id + " updated successfully!");
                System.out.println("  New Name   : " + newName);
                System.out.println("  New Status : " + newStatus);
            } else {
                System.out.println("No record found with ID=" + id);
            }

        } catch (Exception e) {
            if (tx != null) tx.rollback();
            System.err.println("Update failed: " + e.getMessage());
            e.printStackTrace();
        } finally {
            session.close();
        }
    }

    public static void displayAllRecords() {
        Session session = factory.openSession();
        try {
            Query<Service> query = session.createQuery("FROM Service", Service.class);
            List<Service> list   = query.getResultList();

            System.out.println("\n--- All Service Records ---");
            if (list.isEmpty()) {
                System.out.println("No records found.");
            } else {
                list.forEach(System.out::println);
            }
            System.out.println("---------------------------\n");

        } catch (Exception e) {
            System.err.println("Select failed: " + e.getMessage());
            e.printStackTrace();
        } finally {
            session.close();
        }
    }

    public static void main(String[] args) {

        System.out.println("=== Hibernate HQL Demo - Service Entity ===\n");

        System.out.println("--- Step 1: Inserting Records ---");
        insertRecords();

        System.out.println("--- Step 2: Records BEFORE Update ---");
        displayAllRecords();

        System.out.println("--- Step 3: Updating Record with ID=1 ---");
        updateRecord(1, "Advanced Web Development", "Completed");

        System.out.println("\n--- Step 4: Updating Record with ID=2 ---");
        updateRecord(2, "Advanced DB Management", "Active");

        System.out.println("\n--- Step 5: Records AFTER Update ---");
        displayAllRecords();

        factory.close();
        System.out.println("=== Demo Complete ===");
    }
}
