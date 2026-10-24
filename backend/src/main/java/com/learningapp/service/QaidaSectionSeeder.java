package com.learningapp.service;

import com.learningapp.model.QaidaSection;
import com.learningapp.repository.QaidaSectionRepository;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Component
@Order(1)
public class QaidaSectionSeeder implements ApplicationRunner {
    private final QaidaSectionRepository sectionRepository;

    public QaidaSectionSeeder(QaidaSectionRepository sectionRepository) {
        this.sectionRepository = sectionRepository;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        if (sectionRepository.count() != 0) {
            return;
        }

        sectionRepository.saveAll(List.of(
                section(1, "The Alphabets", "Meet the Arabic letters and their forms."),
                section(2, "Joint Letters", "Explore how letters connect in words."),
                section(3, "Muqattiat Letters", "A section for the separated letter forms."),
                section(4, "Movements (Harakat)", "An introduction to the short-vowel marks."),
                section(5, "Tanween", "A section for the tanween marks."),
                section(6, "Standing Fatha, Kasrah and Dhumma", "Review the standing vowel marks."),
                section(7, "Madd", "A section for the madd rule."),
                section(8, "Maddo Leen", "A section for Maddo Leen."),
                section(9, "Sakoon / Jazm", "A section for the sakoon mark."),
                section(10, "Tasheed", "A section for the tasheed rule."),
                section(11, "Tasheed with Sakoon", "A section combining tasheed and sakoon."),
                section(12, "Tasheed with Madd", "A section combining tasheed and madd."),
                section(13, "Reading Practice / Exercises", "A place for future reading practice."),
                section(14, "Review of Rules", "A section reserved for reviewing the rules.")
        ));
    }

    private QaidaSection section(int order, String title, String description) {
        QaidaSection section = new QaidaSection();
        section.setDisplayOrder(order);
        section.setTitle(title);
        section.setDescription(description);
        return section;
    }
}