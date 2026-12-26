package com.cinemahub.service;

import com.cinemahub.dto.GenreRequest;
import com.cinemahub.dto.GenreResponse;
import com.cinemahub.entity.Genre;
import com.cinemahub.exception.ResourceNotFoundException;
import com.cinemahub.mapper.GenreMapper;
import com.cinemahub.repository.GenreRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class GenreService {

    private final GenreRepository genreRepository;
    private final GenreMapper genreMapper;

    public GenreService(GenreRepository genreRepository, GenreMapper genreMapper) {
        this.genreRepository = genreRepository;
        this.genreMapper = genreMapper;
    }

    @Transactional(readOnly = true)
    public List<GenreResponse> findAll() {
        return genreRepository.findAll().stream()
                .map(genreMapper::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public GenreResponse findById(Long id) {
        return genreMapper.toResponse(getGenre(id));
    }

    public GenreResponse create(GenreRequest request) {
        Genre saved = genreRepository.save(genreMapper.toEntity(request));
        return genreMapper.toResponse(saved);
    }

    public GenreResponse update(Long id, GenreRequest request) {
        Genre genre = getGenre(id);
        genre.setName(request.name());
        return genreMapper.toResponse(genreRepository.save(genre));
    }

    public void delete(Long id) {
        Genre genre = getGenre(id);
        genreRepository.delete(genre);
    }

    private Genre getGenre(Long id) {
        return genreRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Genre", id));
    }
}
