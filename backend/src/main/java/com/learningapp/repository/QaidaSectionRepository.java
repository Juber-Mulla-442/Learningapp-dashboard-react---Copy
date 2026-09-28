package com.learningapp.repository;

import com.learningapp.model.QaidaSection;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface QaidaSectionRepository extends JpaRepository<QaidaSection, Long> {
    List<QaidaSection> findAllByOrderByDisplayOrderAsc();
    boolean existsByDisplayOrder(Integer displayOrder);
    boolean existsByDisplayOrderAndIdNot(Integer displayOrder, Long id);
}