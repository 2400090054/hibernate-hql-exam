# Hibernate HQL – Movie Entity
### Package: `com.klef.fsad.exam` | Database: `fsadexam`

---

## Project Structure

```
hibernate-hql-exam/
├── pom.xml
└── src/
    └── main/
        ├── java/
        │   └── com/klef/fsad/exam/
        │       ├── Movie.java          ← Entity class
        │       └── ClientDemo.java     ← HQL operations
        └── resources/
            ├── hibernate.cfg.xml       ← Hibernate + DB config
            └── log4j2.xml              ← Logging config
```

---

## Prerequisites

| Tool | Version |
|------|---------|
| JDK  | 11 +    |
| Maven | 3.6 +  |
| MySQL | 8.0 +  |

---

## Database Setup

Open MySQL and run:

```sql
CREATE DATABASE IF NOT EXISTS fsadexam;
```

> Hibernate will **auto-create** the `movie` table on first run  
> (`hibernate.hbm2ddl.auto = update` in `hibernate.cfg.xml`).

---

## Configuration

Edit `src/main/resources/hibernate.cfg.xml` and update your credentials:

```xml
<property name="hibernate.connection.username">root</property>
<property name="hibernate.connection.password">YOUR_PASSWORD</property>
```

Change the host/port in the URL if MySQL is not on `localhost:3306`.

---

## Build & Run

```bash
# 1. Compile
mvn clean compile

# 2. Run ClientDemo directly
mvn exec:java -Dexec.mainClass="com.klef.fsad.exam.ClientDemo"

# 3. (Optional) Package as fat JAR and run
mvn clean package
java -jar target/hibernate-hql-exam-1.0-SNAPSHOT-jar-with-dependencies.jar
```

---

## What the Demo Does

### I. Insert Records (Persistent Object)
Five `Movie` objects are created and persisted using `session.save()`:

| ID | Movie Name         | Genre               | Language | Rating |
|----|--------------------|---------------------|----------|--------|
| 1  | Avengers: Endgame  | Action / Sci-Fi     | English  | 8.4    |
| 2  | RRR                | Action / Drama      | Telugu   | 7.9    |
| 3  | The Dark Knight    | Action / Crime      | English  | 9.0    |
| 4  | Inception          | Sci-Fi / Thriller   | English  | 8.8    |
| 5  | Kalki 2898-AD      | Sci-Fi / Action     | Telugu   | 6.8    |

### II. Update Name & Status via HQL (Positional Parameters)
```java
String hql = "UPDATE Movie m SET m.name = ?1, m.status = ?2 WHERE m.id = ?3";
query.setParameter(1, newName);
query.setParameter(2, newStatus);
query.setParameter(3, id);
query.executeUpdate();
```
- Movie ID 1 → renamed & status set to "Streaming"  
- Movie ID 3 → renamed & status set to "Streaming"

### Additional HQL Queries
- **SELECT all** movies ordered by ID  
- **SELECT by Status** using positional parameter  
- **SELECT by Rating > threshold** using positional parameter  

---

## Movie Table Schema (auto-generated)

```sql
CREATE TABLE movie (
    movie_id              INT AUTO_INCREMENT PRIMARY KEY,
    movie_name            VARCHAR(150) NOT NULL,
    release_date          DATE,
    status                VARCHAR(50),
    director              VARCHAR(100),
    genre                 VARCHAR(80),
    language              VARCHAR(50),
    box_office_collection DOUBLE,
    rating                DOUBLE
);
```

---

## Key HQL Syntax Reference

```hql
-- Insert (via persistent object, not HQL INSERT)
session.save(movieObject);

-- Update with positional parameters
UPDATE Movie m SET m.name = ?1, m.status = ?2 WHERE m.id = ?3

-- Select all
FROM Movie m ORDER BY m.id

-- Select with filter
FROM Movie m WHERE m.status = ?1

-- Select with numeric comparison
FROM Movie m WHERE m.rating > ?1 ORDER BY m.rating DESC
```
