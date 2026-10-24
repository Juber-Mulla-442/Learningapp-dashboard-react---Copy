package com.learningapp.perf;

import com.learningapp.model.Course;
import com.learningapp.model.Lesson;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;
import org.hibernate.cfg.AvailableSettings;
import org.openjdk.jmh.annotations.Benchmark;
import org.openjdk.jmh.annotations.BenchmarkMode;
import org.openjdk.jmh.annotations.Fork;
import org.openjdk.jmh.annotations.Level;
import org.openjdk.jmh.annotations.Measurement;
import org.openjdk.jmh.annotations.Mode;
import org.openjdk.jmh.annotations.OutputTimeUnit;
import org.openjdk.jmh.annotations.Param;
import org.openjdk.jmh.annotations.Scope;
import org.openjdk.jmh.annotations.Setup;
import org.openjdk.jmh.annotations.State;
import org.openjdk.jmh.annotations.TearDown;
import org.openjdk.jmh.annotations.Warmup;
import org.openjdk.jmh.infra.Blackhole;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;

/**
 * Phase 4 - Testing, item 3: the cost of loading a course together with its lessons.
 *
 * <p>The lesson collection of a course is lazy, so reading it per course issues one extra query
 * for every course. Phase 2 replaced that with a single joined query, and this benchmark is what
 * keeps the difference visible: the two measurements below read exactly the same data, one
 * through the plain lookup and one through the joined lookup, so the number of round trips and
 * the time they take can be compared directly.
 *
 * <p>The benchmark builds its own in-memory database, so it needs no database server and it does
 * not touch the development or production database.
 */
@State(Scope.Benchmark)
@BenchmarkMode(Mode.AverageTime)
@OutputTimeUnit(TimeUnit.MICROSECONDS)
@Warmup(iterations = 3, time = 1)
@Measurement(iterations = 5, time = 1)
@Fork(1)
public class CourseFetchBenchmark {

    /**
     * How many courses the database holds. The number matters, because the plain lookup issues
     * one extra query per course, so its cost grows with the size of the catalogue.
     */
    @Param({"10", "50", "200"})
    public int courseCount;

    /**
     * How many lessons each course holds.
     */
    @Param({"5"})
    public int lessonsPerCourse;

    private EntityManagerFactory entityManagerFactory;
    private Long[] courseIds;

    @Setup(Level.Trial)
    public void setUpDatabase() {
        Map<String, Object> settings = new HashMap<>();
        settings.put(AvailableSettings.DRIVER, "org.h2.Driver");
        settings.put(AvailableSettings.URL, "jdbc:h2:mem:benchmark;DB_CLOSE_DELAY=-1");
        settings.put(AvailableSettings.USER, "sa");
        settings.put(AvailableSettings.DIALECT, "org.hibernate.dialect.H2Dialect");
        settings.put(AvailableSettings.HBM2DDL_AUTO, "create-drop");
        settings.put(AvailableSettings.SHOW_SQL, "false");
        // The remaining settings live in the persistence unit, so the two are read from one place.
        settings.put("jakarta.persistence.jdbc.password", "");
        settings.put("hibernate.open_in_view", "false");

        entityManagerFactory = Persistence.createEntityManagerFactory("benchmark", settings);

        EntityManager entityManager = entityManagerFactory.createEntityManager();
        entityManager.getTransaction().begin();
        try {
            courseIds = new Long[courseCount];
            for (int courseIndex = 0; courseIndex < courseCount; courseIndex++) {
                Course course = new Course();
                course.setTitle("Benchmark course " + courseIndex);
                course.setDescription("A course that exists so the benchmark has something to read.");
                entityManager.persist(course);
                entityManager.flush();

                for (int lessonIndex = 0; lessonIndex < lessonsPerCourse; lessonIndex++) {
                    Lesson lesson = new Lesson();
                    lesson.setTitle("Benchmark lesson " + lessonIndex);
                    lesson.setContent("The content of the lesson.");
                    lesson.setCourse(course);
                    entityManager.persist(lesson);
                }
                entityManager.flush();
                courseIds[courseIndex] = course.getId();
            }
        } finally {
            entityManager.getTransaction().commit();
            entityManager.close();
        }
    }

    @TearDown(Level.Trial)
    public void tearDownDatabase() {
        if (entityManagerFactory != null) {
            entityManagerFactory.close();
        }
    }

    /**
     * Reads every course and then reads the lessons of each one. This is the lazy path, and it
     * issues one extra query per course.
     */
    @Benchmark
    public void readCoursesWithALazyLessonLookup(Blackhole blackhole) {
        EntityManager entityManager = entityManagerFactory.createEntityManager();
        try {
            List<Course> courses = entityManager
                    .createQuery("select c from Course c order by c.id", Course.class)
                    .getResultList();
            for (Course course : courses) {
                blackhole.consume(course.getLessons().size());
            }
        } finally {
            entityManager.close();
        }
    }

    /**
     * Reads every course together with its lessons in a single query. This is the path Phase 2
     * put in place, and it is the one the course endpoints use.
     */
    @Benchmark
    public void readCoursesWithAJoinedLessonLookup(Blackhole blackhole) {
        EntityManager entityManager = entityManagerFactory.createEntityManager();
        try {
            List<Course> courses = entityManager
                    .createQuery("select distinct c from Course c left join fetch c.lessons order by c.id",
                            Course.class)
                    .getResultList();
            for (Course course : courses) {
                blackhole.consume(course.getLessons().size());
            }
        } finally {
            entityManager.close();
        }
    }

    /**
     * Reads a single course together with its lessons in one query, which is what the course
     * detail endpoint does.
     */
    @Benchmark
    public void readOneCourseWithAJointLessonLookup(Blackhole blackhole) {
        EntityManager entityManager = entityManagerFactory.createEntityManager();
        try {
            Course course = entityManager
                    .createQuery("select distinct c from Course c left join fetch c.lessons where c.id = :id",
                            Course.class)
                    .setParameter("id", courseIds[0])
                    .getSingleResult();
            blackhole.consume(course.getLessons().size());
        } finally {
            entityManager.close();
        }
    }
}
