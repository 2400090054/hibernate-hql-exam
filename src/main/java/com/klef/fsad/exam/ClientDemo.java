package com.klef.fsad.exam;

import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;
import org.hibernate.cfg.Configuration;
import org.hibernate.query.Query;

import java.time.LocalDate;
import java.util.List;

/**
 * ClientDemo - Demonstrates Hibernate HQL operations on the Movie entity.
 *
 * Operations covered:
 *   I.  Insert records using a persistent object (session.save()).
 *   II. Update Name and Status by ID using HQL with positional parameters.
 *
 * Additional read operations are included for verification.
 *
 * @author  com.klef.fsad.exam
 * @version 1.0
 */
public class ClientDemo {

    // -------------------------------------------------------
    //  Session Factory (shared across the demo)
    // -------------------------------------------------------

    private static SessionFactory sessionFactory;

    static {
        try {
            sessionFactory = new Configuration()
                    .configure("hibernate.cfg.xml")   // loads src/main/resources/hibernate.cfg.xml
                    .addAnnotatedClass(Movie.class)
                    .buildSessionFactory();
        } catch (Exception e) {
            System.err.println("SessionFactory creation failed: " + e.getMessage());
            throw new ExceptionInInitializerError(e);
        }
    }

    // -------------------------------------------------------
    //  Main Entry Point
    // -------------------------------------------------------

    public static void main(String[] args) {

        System.out.println("==========================================================");
        System.out.println("   Hibernate HQL Demo – Movie Entity  |  DB: fsadexam     ");
        System.out.println("==========================================================\n");

        // I. Insert records
        insertMovies();

        // Display all records after insert
        System.out.println("\n--- All Movies After Insert ---");
        displayAllMovies();

        // II. Update Name and Status using HQL positional parameters
        updateMovieNameAndStatus(1, "Avengers: Endgame [Director's Cut]", "Streaming");
        updateMovieNameAndStatus(3, "The Dark Knight Remastered", "Streaming");

        // Display all records after update
        System.out.println("\n--- All Movies After Update ---");
        displayAllMovies();

        // Additional HQL demos
        selectByStatus("Released");
        selectByRatingAbove(8.0);

        // Clean up
        sessionFactory.close();
        System.out.println("\nSessionFactory closed. Demo complete.");
    }

    // -------------------------------------------------------
    //  I. Insert Records Using Persistent Object
    // -------------------------------------------------------

    /**
     * Inserts sample Movie records into the database.
     * Each Movie object is made persistent via {@code session.save()}.
     */
    private static void insertMovies() {
        System.out.println(">>> [I] Inserting Movie Records via Persistent Objects ...\n");

        Movie[] movies = {
            new Movie(
                "Avengers: Endgame",
                LocalDate.of(2019, 4, 26),
                "Released",
                "Anthony Russo, Joe Russo",
                "Action / Sci-Fi",
                "English",
                2_797_501_328.00,
                8.4
            ),
            new Movie(
                "RRR",
                LocalDate.of(2022, 3, 25),
                "Streaming",
                "S. S. Rajamouli",
                "Action / Drama",
                "Telugu",
                175_000_000.00,
                7.9
            ),
            new Movie(
                "The Dark Knight",
                LocalDate.of(2008, 7, 18),
                "Released",
                "Christopher Nolan",
                "Action / Crime / Drama",
                "English",
                1_004_558_444.00,
                9.0
            ),
            new Movie(
                "Inception",
                LocalDate.of(2010, 7, 16),
                "Streaming",
                "Christopher Nolan",
                "Sci-Fi / Thriller",
                "English",
                836_836_967.00,
                8.8
            ),
            new Movie(
                "Kalki 2898-AD",
                LocalDate.of(2024, 6, 27),
                "Released",
                "Nag Ashwin",
                "Sci-Fi / Action",
                "Telugu",
                650_000_000.00,
                6.8
            )
        };

        Session session = sessionFactory.openSession();
        Transaction tx = null;

        try {
            tx = session.beginTransaction();

            for (Movie movie : movies) {
                int generatedId = (int) session.save(movie);   // persistent object save
                System.out.println("   Inserted -> ID: " + generatedId + " | " + movie.getName());
            }

            tx.commit();
            System.out.println("\n   [SUCCESS] All records inserted successfully.");

        } catch (Exception e) {
            if (tx != null) tx.rollback();
            System.err.println("   [ERROR] Insert failed: " + e.getMessage());
            e.printStackTrace();
        } finally {
            session.close();
        }
    }

    // -------------------------------------------------------
    //  II. Update Name and Status Using HQL Positional Parameters
    // -------------------------------------------------------

    /**
     * Updates the {@code name} and {@code status} of a Movie identified by {@code id}
     * using HQL with <em>positional parameters</em> (?1, ?2, ?3).
     *
     * @param id        primary key of the movie to update
     * @param newName   new movie name
     * @param newStatus new status value
     */
    private static void updateMovieNameAndStatus(int id, String newName, String newStatus) {
        System.out.println("\n>>> [II] Updating Movie ID = " + id +
                           " | New Name: \"" + newName + "\" | New Status: \"" + newStatus + "\"");

        // HQL update with positional parameters  (?1, ?2, ?3)
        String hql = "UPDATE Movie m SET m.name = ?1, m.status = ?2 WHERE m.id = ?3";

        Session session = sessionFactory.openSession();
        Transaction tx = null;

        try {
            tx = session.beginTransaction();

            Query<?> query = session.createQuery(hql);
            query.setParameter(1, newName);    // ?1 -> newName
            query.setParameter(2, newStatus);  // ?2 -> newStatus
            query.setParameter(3, id);         // ?3 -> id

            int rowsAffected = query.executeUpdate();
            tx.commit();

            if (rowsAffected > 0) {
                System.out.println("   [SUCCESS] Updated " + rowsAffected + " row(s).");
            } else {
                System.out.println("   [WARNING] No rows updated. Check if ID " + id + " exists.");
            }

        } catch (Exception e) {
            if (tx != null) tx.rollback();
            System.err.println("   [ERROR] Update failed: " + e.getMessage());
            e.printStackTrace();
        } finally {
            session.close();
        }
    }

    // -------------------------------------------------------
    //  Helper – Display All Movies (SELECT HQL)
    // -------------------------------------------------------

    /**
     * Retrieves and prints all Movie records using HQL SELECT.
     */
    private static void displayAllMovies() {
        String hql = "FROM Movie m ORDER BY m.id";

        Session session = sessionFactory.openSession();
        try {
            List<Movie> movies = session.createQuery(hql, Movie.class).list();

            System.out.printf("%-5s %-45s %-15s %-12s %-30s %-10s %-10s%n",
                    "ID", "Name", "Status", "Release Date", "Director", "Rating", "Language");
            System.out.println("-".repeat(135));

            for (Movie m : movies) {
                System.out.printf("%-5d %-45s %-15s %-12s %-30s %-10.1f %-10s%n",
                        m.getId(),
                        m.getName(),
                        m.getStatus(),
                        m.getReleaseDate(),
                        m.getDirector(),
                        m.getRating(),
                        m.getLanguage());
            }

        } catch (Exception e) {
            System.err.println("   [ERROR] Select all failed: " + e.getMessage());
        } finally {
            session.close();
        }
    }

    // -------------------------------------------------------
    //  Bonus HQL – Select by Status
    // -------------------------------------------------------

    /**
     * Retrieves movies filtered by status using HQL with a named positional parameter.
     *
     * @param status status to filter by
     */
    private static void selectByStatus(String status) {
        System.out.println("\n>>> [HQL SELECT] Movies with Status = \"" + status + "\"");

        // Using named positional parameter (?1) for filtering
        String hql = "FROM Movie m WHERE m.status = ?1 ORDER BY m.name";

        Session session = sessionFactory.openSession();
        try {
            Query<Movie> query = session.createQuery(hql, Movie.class);
            query.setParameter(1, status);   // positional parameter ?1

            List<Movie> movies = query.list();
            System.out.println("   Found " + movies.size() + " movie(s):");
            movies.forEach(m -> System.out.println("   -> [ID: " + m.getId() + "] " + m.getName() +
                                                    " | Rating: " + m.getRating()));
        } catch (Exception e) {
            System.err.println("   [ERROR]: " + e.getMessage());
        } finally {
            session.close();
        }
    }

    // -------------------------------------------------------
    //  Bonus HQL – Select by Rating
    // -------------------------------------------------------

    /**
     * Retrieves movies with a rating above the given threshold.
     *
     * @param minRating minimum rating threshold
     */
    private static void selectByRatingAbove(double minRating) {
        System.out.println("\n>>> [HQL SELECT] Movies with Rating > " + minRating);

        // Using positional parameter ?1 for numeric comparison
        String hql = "FROM Movie m WHERE m.rating > ?1 ORDER BY m.rating DESC";

        Session session = sessionFactory.openSession();
        try {
            Query<Movie> query = session.createQuery(hql, Movie.class);
            query.setParameter(1, minRating);  // positional parameter ?1

            List<Movie> movies = query.list();
            System.out.println("   Found " + movies.size() + " movie(s):");
            movies.forEach(m -> System.out.println("   -> [ID: " + m.getId() + "] " +
                                                    m.getName() + " | Rating: " + m.getRating()));
        } catch (Exception e) {
            System.err.println("   [ERROR]: " + e.getMessage());
        } finally {
            session.close();
        }
    }
}
