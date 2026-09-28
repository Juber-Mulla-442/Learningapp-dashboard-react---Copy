package com.learningapp.service;

import com.learningapp.dto.ProgressDto;
import com.learningapp.dto.ProgressUpdateRequest;
import com.learningapp.exception.ConflictException;
import com.learningapp.exception.ResourceNotFoundException;
import com.learningapp.model.Progress;
import com.learningapp.repository.LessonRepository;
import com.learningapp.repository.ProgressRepository;
import com.learningapp.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.dao.DataIntegrityViolationException;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class ProgressService {

    @Autowired
    private ProgressRepository progressRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private LessonRepository lessonRepository;

    @Transactional
    public ProgressDto createProgress(ProgressDto progressDto) {
        if (progressDto.getUserId() == null) {
            throw new IllegalArgumentException("userId is required for ADMIN-created progress.");
        }
        if (!userRepository.existsById(progressDto.getUserId())) {
            throw new ResourceNotFoundException("User not found with id " + progressDto.getUserId());
        }
        if (!lessonRepository.existsById(progressDto.getLessonId())) {
            throw new ResourceNotFoundException("Lesson not found with id " + progressDto.getLessonId());
        }
        if (progressRepository.existsByUserIdAndLessonId(progressDto.getUserId(), progressDto.getLessonId())) {
            throw new ConflictException("Progress already exists for this user and lesson.");
        }

        Progress progress = new Progress(
                progressDto.getUserId(), progressDto.getLessonId(), progressDto.getProgressPercentage());
        try {
            return toDto(progressRepository.saveAndFlush(progress));
        } catch (DataIntegrityViolationException exception) {
            throw new ConflictException("Progress already exists for this user and lesson.");
        }
    }

    public List<ProgressDto> getAllProgress() {
        return progressRepository.findAll().stream().map(this::toDto).collect(Collectors.toList());
    }

    public List<ProgressDto> getProgressByUserId(Long userId) {
        return progressRepository.findAllByUserId(userId).stream()
                .map(this::toDto)
                .collect(Collectors.toList());
    }

    public ProgressDto getProgressById(Long id) {
        return progressRepository.findById(id).map(this::toDto).orElse(null);
    }

    @Transactional
    public ProgressDto updateProgress(Long id, ProgressUpdateRequest request) {
        Progress progress = progressRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Progress not found with id " + id));
        progress.setProgressPercentage(request.getProgressPercentage());
        return toDto(progressRepository.save(progress));
    }

    @Transactional
    public void deleteProgress(Long id) {
        if (!progressRepository.existsById(id)) {
            throw new ResourceNotFoundException("Progress not found with id " + id);
        }
        progressRepository.deleteById(id);
    }

    private ProgressDto toDto(Progress progress) {
        return new ProgressDto(progress.getId(), progress.getUserId(), progress.getLessonId(), progress.getProgressPercentage());
    }
}