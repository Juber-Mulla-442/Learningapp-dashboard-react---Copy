package com.learningapp.service;

import com.learningapp.dto.QaidaSectionRequest;
import com.learningapp.dto.QaidaSectionResponse;
import com.learningapp.exception.ResourceNotFoundException;
import com.learningapp.model.QaidaSection;
import com.learningapp.repository.QaidaSectionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class QaidaSectionService {
    private final QaidaSectionRepository sectionRepository;

    public QaidaSectionService(QaidaSectionRepository sectionRepository) {
        this.sectionRepository = sectionRepository;
    }

    @Transactional(readOnly = true)
    public List<QaidaSectionResponse> getSections() {
        return sectionRepository.findAllByOrderByDisplayOrderAsc().stream()
                .map(QaidaSectionResponse::new).toList();
    }

    @Transactional(readOnly = true)
    public QaidaSectionResponse getSection(Long id) {
        return new QaidaSectionResponse(findSection(id));
    }

    @Transactional
    public QaidaSectionResponse createSection(QaidaSectionRequest request) {
        ensureOrderAvailable(request.getOrder(), null);
        QaidaSection section = new QaidaSection();
        apply(section, request);
        return new QaidaSectionResponse(sectionRepository.save(section));
    }

    @Transactional
    public QaidaSectionResponse updateSection(Long id, QaidaSectionRequest request) {
        QaidaSection section = findSection(id);
        ensureOrderAvailable(request.getOrder(), id);
        apply(section, request);
        return new QaidaSectionResponse(sectionRepository.save(section));
    }

    @Transactional
    public void deleteSection(Long id) {
        sectionRepository.delete(findSection(id));
    }

    @Transactional(readOnly = true)
    public QaidaSection findSection(Long id) {
        return sectionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Qaida section not found with id " + id));
    }

    private void ensureOrderAvailable(Integer order, Long currentId) {
        boolean exists = currentId == null
                ? sectionRepository.existsByDisplayOrder(order)
                : sectionRepository.existsByDisplayOrderAndIdNot(order, currentId);
        if (exists) {
            throw new IllegalArgumentException("A Qaida section already uses order " + order + ".");
        }
    }

    private void apply(QaidaSection section, QaidaSectionRequest request) {
        section.setTitle(request.getTitle().trim());
        section.setDescription(request.getDescription().trim());
        section.setDisplayOrder(request.getOrder());
    }
}