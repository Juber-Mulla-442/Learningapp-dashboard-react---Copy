package com.learningapp.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import jakarta.persistence.CascadeType;
import jakarta.persistence.OneToMany;

import java.util.ArrayList;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnore;
import org.springframework.util.StringUtils;

@Entity
@Table(name = "qaida_lessons", uniqueConstraints =
        @UniqueConstraint(name = "uk_qaida_lesson_section_order", columnNames = {"section_id", "lesson_order"}))
public class QaidaLesson {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "section_id", nullable = false)
    private QaidaSection section;

    @OneToMany(mappedBy = "lesson", cascade = CascadeType.ALL,
        orphanRemoval = true, fetch = FetchType.LAZY)
    private List<QaidaExercise> exercises = new ArrayList<>();

    @Column(nullable = false)
    private String title;

    @Column(nullable = false, length = 1000)
    private String description;

    // Kept temporarily so existing lesson text remains available during migration.
    @Column(columnDefinition = "text")
    private String content;

    @Column(columnDefinition = "text")
    private String letters;

    @Column(name = "lesson_order", nullable = false)
    private Integer displayOrder;

    @Column(nullable = false)
    private boolean published;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public QaidaSection getSection() { return section; }
    public List<QaidaExercise> getExercises() { return exercises; }
    public void setSection(QaidaSection section) { this.section = section; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }
    public String getLetters() { return letters; }
    public void setLetters(String letters) { this.letters = letters; }
    public Integer getDisplayOrder() { return displayOrder; }
    public void setDisplayOrder(Integer displayOrder) { this.displayOrder = displayOrder; }
    public boolean isPublished() { return published; }
    public void setPublished(boolean published) { this.published = published; }

    /**
     * Parses the JSON letters field into a list of letter objects.
     * Returns empty list if letters field is null, empty, or invalid JSON.
     */
    @JsonIgnore
    public List<LetterData> getLetterDataList() {
        if (!StringUtils.hasText(letters)) {
            return List.of();
        }
        try {
            com.fasterxml.jackson.databind.ObjectMapper mapper = new com.fasterxml.jackson.databind.ObjectMapper();
            return mapper.readValue(letters, mapper.getTypeFactory().constructCollectionType(List.class, LetterData.class));
        } catch (Exception e) {
            return List.of();
        }
    }

    /**
     * Data class for individual Arabic letter information.
     */
    public static class LetterData {
        private String letter;
        private String name;
        private String transliteration;

        public LetterData() {}

        public LetterData(String letter, String name, String transliteration) {
            this.letter = letter;
            this.name = name;
            this.transliteration = transliteration;
        }

        public String getLetter() { return letter; }
        public void setLetter(String letter) { this.letter = letter; }
        public String getName() { return name; }
        public void setName(String name) { this.name = name; }
        public String getTransliteration() { return transliteration; }
        public void setTransliteration(String transliteration) { this.transliteration = transliteration; }
    }
}