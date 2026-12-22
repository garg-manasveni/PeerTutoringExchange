
package edu.sst.peertutoringexchange.service;

import java.util.List;
import java.util.HashSet;

import org.springframework.stereotype.Service;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import edu.sst.peertutoringexchange.dto.*;
import edu.sst.peertutoringexchange.entity.TutorProfile;
import edu.sst.peertutoringexchange.repository.TutorProfileRepository;

@Service
public class TutorProfileService {

    private final TutorProfileRepository repository;

    public TutorProfileService(TutorProfileRepository repository) {
        this.repository = repository;
    }

    private TutorProfileResponse toResponse(TutorProfile p) {
        return new TutorProfileResponse(
            p.getId(), p.getName(), p.getEmail(),
            p.getBio(), new HashSet<>(p.getTags())
        );
    }

    public TutorProfileResponse create(TutorProfileCreateRequest request) {
        String email = request.getEmail().trim();

        if (repository.findByEmailIgnoreCase(email).isPresent()) {
            throw new ResponseStatusException(
                HttpStatus.CONFLICT, "Email already exists"
            );
        }

        TutorProfile p = new TutorProfile();
        p.setName(request.getName().trim());
        p.setEmail(email);
        p.setBio(request.getBio());
        p.setTags(new HashSet<>(request.getTags()));

        return toResponse(repository.save(p));
    }

    public List<TutorProfileResponse> findAll() {
        return repository.findAll().stream()
            .map(this::toResponse).toList();
    }

    public TutorProfileResponse findById(Long id) {
        TutorProfile p = repository.findById(id)
            .orElseThrow(() -> new ResponseStatusException(
                HttpStatus.NOT_FOUND, "Tutor profile not found"
            ));
        return toResponse(p);
    }

    public TutorProfileResponse replace(Long id, TutorProfileReplaceRequest request) {
        TutorProfile p = repository.findById(id)
            .orElseThrow(() -> new ResponseStatusException(
                HttpStatus.NOT_FOUND, "Tutor profile not found"
            ));

        String email = request.getEmail().trim();

        repository.findByEmailIgnoreCase(email).ifPresent(existing -> {
            if (!existing.getId().equals(id)) {
                throw new ResponseStatusException(
                    HttpStatus.CONFLICT, "Email already exists"
                );
            }
        });

        p.setName(request.getName().trim());
        p.setEmail(email);
        p.setBio(request.getBio());
        p.setTags(new HashSet<>(request.getTags()));

        return toResponse(repository.save(p));
    }

    public TutorProfileResponse patch(Long id, TutorProfilePatchRequest request) {
        TutorProfile p = repository.findById(id)
            .orElseThrow(() -> new ResponseStatusException(
                HttpStatus.NOT_FOUND, "Tutor profile not found"
            ));

        if (request.getName() != null) {
            if (request.getName().isBlank()) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Name cannot be blank");
            }
            p.setName(request.getName().trim());
        }

        if (request.getEmail() != null) {
            if (request.getEmail().isBlank()) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Email cannot be blank");
            }

            String email = request.getEmail().trim();

            repository.findByEmailIgnoreCase(email).ifPresent(existing -> {
                if (!existing.getId().equals(id)) {
                    throw new ResponseStatusException(
                        HttpStatus.CONFLICT, "Email already exists"
                    );
                }
            });

            p.setEmail(email);
        }

        if (request.getBio() != null) {
            p.setBio(request.getBio());
        }

        if (request.getTags() != null) {
            p.setTags(new HashSet<>(request.getTags()));
        }

        return toResponse(repository.save(p));
    }

    public List<TutorProfileResponse> searchByTag(String tag) {
        if (tag == null || tag.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Tag is required");
        }

        return repository.findDistinctByTag(tag.trim()).stream()
            .map(this::toResponse).toList();
    }
}