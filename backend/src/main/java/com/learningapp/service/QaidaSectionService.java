package com.learningapp.service;

import com.learningapp.dto.QaidaSectionRequest;
import com.learningapp.dto.QaidaSectionResponse;
import com.learningapp.model.QaidaSection;
import com.learningapp.repository.QaidaSectionRepository;
import com.learningapp.service.validation.RequestValidator;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class QaidaSectionService extends BaseService {
    private final QaidaSectionRepository sectionRepository;
    private final RequestValidator requestValidator;

    public QaidaSectionService(QaidaSectionRepository sectionRepository, RequestValidator requestValidator) {
        this.sectionRepository = sectionRepository;
        this.requestValidator = requestValidator;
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
        requestValidator.requireFreeQaidaSectionOrder(request.getOrder(), null);
        QaidaSection section = new QaidaSection();
        apply(section, request);
        return new QaidaSectionResponse(sectionRepository.save(section));
    }

    @Transactional
    public QaidaSectionResponse updateSection(Long id, QaidaSectionRequest request) {
        QaidaSection section = findSection(id);
        requestValidator.requireFreeQaidaSectionOrder(request.getOrder(), id);
        apply(section, request);
        return new QaidaSectionResponse(sectionRepository.save(section));
    }

    @Transactional
    public void deleteSection(Long id) {
        sectionRepository.delete(findSection(id));
    }

    @Transactional(readOnly = true)
    public QaidaSection findSection(Long id) {
        return requireFound(sectionRepository.findById(id), "Qaida section", id);
    }

    private void apply(QaidaSection section, QaidaSectionRequest request) {
        section.setTitle(request.getTitle().trim());
        section.setDescription(request.getDescription().trim());
        section.setDisplayOrder(request.getOrder());
    }
}
