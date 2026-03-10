package com.klef.fsad.exam;

import javax.persistence.*;
import java.time.LocalDate;

/**
 * Movie Entity Class - Maps to the 'movie' table in the 'fsadexam' database.
 *
 * @author   com.klef.fsad.exam
 * @version  1.0
 */
@Entity
@Table(name = "movie")
public class Movie {

    // -------------------------------------------------------
    //  Fields
    // -------------------------------------------------------

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "movie_id")
    private int id;

    @Column(name = "movie_name", nullable = false, length = 150)
    private String name;

    /** Release date of the movie */
    @Column(name = "release_date")
    private LocalDate releaseDate;

    /**
     * Status of the movie.
     * Possible values: "Released", "Upcoming", "Streaming", "Discontinued"
     */
    @Column(name = "status", length = 50)
    private String status;

    /** Director's full name */
    @Column(name = "director", length = 100)
    private String director;

    /** Genre (e.g., Action, Drama, Comedy …) */
    @Column(name = "genre", length = 80)
    private String genre;

    /** Language in which the movie was originally produced */
    @Column(name = "language", length = 50)
    private String language;

    /** Box-office collection in USD */
    @Column(name = "box_office_collection")
    private double boxOfficeCollection;

    /** IMDb-style rating (0.0 – 10.0) */
    @Column(name = "rating")
    private double rating;

    // -------------------------------------------------------
    //  Constructors
    // -------------------------------------------------------

    /** Default no-arg constructor required by Hibernate */
    public Movie() {}

    /**
     * Convenience constructor for inserting a new record.
     * The {@code id} is auto-generated, so it is not required here.
     */
    public Movie(String name, LocalDate releaseDate, String status,
                 String director, String genre, String language,
                 double boxOfficeCollection, double rating) {
        this.name                = name;
        this.releaseDate         = releaseDate;
        this.status              = status;
        this.director            = director;
        this.genre               = genre;
        this.language            = language;
        this.boxOfficeCollection = boxOfficeCollection;
        this.rating              = rating;
    }

    // -------------------------------------------------------
    //  Getters and Setters
    // -------------------------------------------------------

    public int getId()                        { return id; }
    public void setId(int id)                 { this.id = id; }

    public String getName()                   { return name; }
    public void setName(String name)          { this.name = name; }

    public LocalDate getReleaseDate()                    { return releaseDate; }
    public void setReleaseDate(LocalDate releaseDate)    { this.releaseDate = releaseDate; }

    public String getStatus()                 { return status; }
    public void setStatus(String status)      { this.status = status; }

    public String getDirector()               { return director; }
    public void setDirector(String director)  { this.director = director; }

    public String getGenre()                  { return genre; }
    public void setGenre(String genre)        { this.genre = genre; }

    public String getLanguage()               { return language; }
    public void setLanguage(String language)  { this.language = language; }

    public double getBoxOfficeCollection()                             { return boxOfficeCollection; }
    public void setBoxOfficeCollection(double boxOfficeCollection)     { this.boxOfficeCollection = boxOfficeCollection; }

    public double getRating()                 { return rating; }
    public void setRating(double rating)      { this.rating = rating; }

    // -------------------------------------------------------
    //  toString
    // -------------------------------------------------------

    @Override
    public String toString() {
        return "Movie {" +
               "id="                  + id                  +
               ", name='"             + name                + '\'' +
               ", releaseDate="       + releaseDate                +
               ", status='"           + status              + '\'' +
               ", director='"         + director            + '\'' +
               ", genre='"            + genre               + '\'' +
               ", language='"         + language            + '\'' +
               ", boxOfficeCollection=" + boxOfficeCollection      +
               ", rating="            + rating                     +
               '}';
    }
}
