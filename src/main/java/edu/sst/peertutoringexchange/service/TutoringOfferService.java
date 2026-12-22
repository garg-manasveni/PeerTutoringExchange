
package edu.sst.peertutoringexchange.service;

import java.util.List;
import java.util.HashSet;

import org.springframework.stereotype.Service;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import edu.sst.peertutoringexchange.dto.*;
import edu.sst.peertutoringexchange.entity.TutorProfile;
import edu.sst.peertutoringexchange.entity.TutoringOffer;
import edu.sst.peertutoringexchange.repository.TutorProfileRepository;
import edu.sst.peertutoringexchange.repository.TutoringOfferRepository;

@Service
public class TutoringOfferService {

    private final TutoringOfferRepository repository;
    private final TutorProfileRepository profileRepository;

    public TutoringOfferService(
        TutoringOfferRepository repository,
        TutorProfileRepository profileRepository
    ) {
        this.repository = repository;
        this.profileRepository = profileRepository;
    }

    private TutoringOfferResponse toResponse(TutoringOffer o) {
        return new TutoringOfferResponse(
            o.getId(), o.getTitle(), o.getDescription(),
            new HashSet<>(o.getTags()), o.getOwner().getId()
        );
    }

    private TutorProfile getOwner(Long ownerId) {
        return profileRepository.findById(ownerId)
            .orElseThrow(() -> new ResponseStatusException(
                HttpStatus.NOT_FOUND, "Tutor profile not found"
            ));
    }

    public TutoringOfferResponse create(TutoringOfferCreateRequest request) {
        TutoringOffer o = new TutoringOffer();
        o.setTitle(request.getTitle().trim());
        o.setDescription(request.getDescription().trim());
        o.setTags(new HashSet<>(request.getTags()));
        o.setOwner(getOwner(request.getOwnerId()));

        return toResponse(repository.save(o));
    }

    public List<TutoringOfferResponse> findAll() {
        return repository.findAll().stream()
            .map(this::toResponse).toList();
    }

    public TutoringOfferResponse findById(Long id) {
        TutoringOffer o = repository.findById(id)
            .orElseThrow(() -> new ResponseStatusException(
                HttpStatus.NOT_FOUND, "Tutoring offer not found"
            ));
        return toResponse(o);
    }

    public TutoringOfferResponse replace(Long id, TutoringOfferReplaceRequest request) {
        TutoringOffer o = repository.findById(id)
            .orElseThrow(() -> new ResponseStatusException(
                HttpStatus.NOT_FOUND, "Tutoring offer not found"
            ));

        o.setTitle(request.getTitle().trim());
        o.setDescription(request.getDescription().trim());
        o.setTags(new HashSet<>(request.getTags()));
        o.setOwner(getOwner(request.getOwnerId()));

        return toResponse(repository.save(o));
    }

    public TutoringOfferResponse patch(Long id, TutoringOfferPatchRequest request) {
        TutoringOffer o = repository.findById(id)
            .orElseThrow(() -> new ResponseStatusException(
                HttpStatus.NOT_FOUND, "Tutoring offer not found"
            ));

        if (request.getTitle() != null) {
            if (request.getTitle().isBlank()) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Title cannot be blank");
            }
            o.setTitle(request.getTitle().trim());
        }

        if (request.getDescription() != null) {
            if (request.getDescription().isBlank()) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Description cannot be blank");
            }
            o.setDescription(request.getDescription().trim());
        }

        if (request.getTags() != null) {
            o.setTags(new HashSet<>(request.getTags()));
        }

        if (request.getOwnerId() != null) {
            o.setOwner(getOwner(request.getOwnerId()));
        }

        return toResponse(repository.save(o));
    }

    public List<TutoringOfferResponse> searchByTag(String tag) {
        if (tag == null || tag.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Tag is required");
        }

        return repository.findDistinctByTag(tag.trim()).stream()
            .map(this::toResponse).toList();
    }

    public List<TutoringOfferResponse> findByOwnerId(Long ownerId) {
        if (!profileRepository.existsById(ownerId)) {
            throw new ResponseStatusException(
                HttpStatus.NOT_FOUND, "Tutor profile not found"
            );
        }

        return repository.findByOwner_Id(ownerId).stream()
            .map(this::toResponse).toList();
    }
}