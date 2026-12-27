
package edu.sst.peertutoringexchange.service;

import java.util.HashSet;
import java.util.Set;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import edu.sst.peertutoringexchange.dto.*;
import edu.sst.peertutoringexchange.entity.TutorProfile;
import edu.sst.peertutoringexchange.entity.TutoringOffer;
import edu.sst.peertutoringexchange.exception.InvalidRequestException;
import edu.sst.peertutoringexchange.exception.TutorProfileNotFoundException;
import edu.sst.peertutoringexchange.exception.TutoringOfferNotFoundException;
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
            o.getId(),
            o.getTitle(),
            o.getDescription(),
            new HashSet<>(o.getTags()),
            o.getOwner().getId()
        );
    }

    private TutoringOfferPageResponse toPageResponse(Page<TutoringOffer> result) {
        return new TutoringOfferPageResponse(
            result.map(this::toResponse).getContent(),
            result.getNumber(),
            result.getSize(),
            result.getTotalElements(),
            result.getTotalElements() == 0 ? 0 : result.getTotalPages(),
            result.getTotalElements() == 0 || result.isFirst(),
            result.getTotalElements() == 0 || result.isLast()
        );
    }

    private Pageable createPageable(int page, int size) {
        return PageRequest.of(
            page,
            size,
            Sort.by(Sort.Direction.ASC, "id")
        );
    }

    private TutorProfile getOwner(Long ownerId) {
        return profileRepository.findById(ownerId)
            .orElseThrow(() -> new TutorProfileNotFoundException(
                "Tutor profile not found"
            ));
    }

    private void validateTags(Set<String> tags) {
        if (tags == null || tags.size() > 10) {
            throw new InvalidRequestException(
                "Tags must contain between 0 and 10 items"
            );
        }

        for (String tag : tags) {
            if (tag == null || tag.isBlank() || tag.trim().length() > 40) {
                throw new InvalidRequestException(
                    "Each tag must contain 1 to 40 characters"
                );
            }
        }
    }

    public TutoringOfferResponse create(TutoringOfferCreateRequest request) {
        TutoringOffer o = new TutoringOffer();
        o.setTitle(request.getTitle().trim());
        o.setDescription(request.getDescription().trim());
        o.setTags(new HashSet<>(request.getTags()));
        o.setOwner(getOwner(request.getOwnerId()));

        return toResponse(repository.save(o));
    }

    public TutoringOfferPageResponse findAll(int page, int size) {
        Page<TutoringOffer> result =
            repository.findAll(createPageable(page, size));

        return toPageResponse(result);
    }

    public TutoringOfferResponse findById(Long id) {
        TutoringOffer o = repository.findById(id)
            .orElseThrow(() -> new TutoringOfferNotFoundException(
                "Tutoring offer not found"
            ));

        return toResponse(o);
    }

    public TutoringOfferResponse replace(
        Long id,
        TutoringOfferReplaceRequest request
    ) {
        TutoringOffer o = repository.findById(id)
            .orElseThrow(() -> new TutoringOfferNotFoundException(
                "Tutoring offer not found"
            ));

        // Check owner before changing the offer.
        TutorProfile owner = getOwner(request.getOwnerId());

        o.setTitle(request.getTitle().trim());
        o.setDescription(request.getDescription().trim());
        o.setTags(new HashSet<>(request.getTags()));
        o.setOwner(owner);

        return toResponse(repository.save(o));
    }

    public TutoringOfferResponse patch(
        Long id,
        TutoringOfferPatchRequest request
    ) {
        TutoringOffer o = repository.findById(id)
            .orElseThrow(() -> new TutoringOfferNotFoundException(
                "Tutoring offer not found"
            ));

        // Validate all supplied values before changing the entity.

        if (request.isTitleProvided()) {
            String title = request.getTitle();

            if (title == null || title.trim().length() < 2
                || title.trim().length() > 100) {
                throw new InvalidRequestException(
                    "Title must contain 2 to 100 characters"
                );
            }
        }

        if (request.isDescriptionProvided()) {
            String description = request.getDescription();

            if (description == null || description.trim().length() < 5
                || description.trim().length() > 1000) {
                throw new InvalidRequestException(
                    "Description must contain 5 to 1000 characters"
                );
            }
        }

        if (request.isTagsProvided()) {
            validateTags(request.getTags());
        }

        TutorProfile newOwner = null;

        if (request.isOwnerIdProvided()) {
            Long ownerId = request.getOwnerId();

            if (ownerId == null || ownerId <= 0) {
                throw new InvalidRequestException(
                    "Owner ID must be positive"
                );
            }

            newOwner = getOwner(ownerId);
        }

        // Apply changes only after validation succeeds.

        if (request.isTitleProvided()) {
            o.setTitle(request.getTitle().trim());
        }

        if (request.isDescriptionProvided()) {
            o.setDescription(request.getDescription().trim());
        }

        if (request.isTagsProvided()) {
            o.setTags(new HashSet<>(request.getTags()));
        }

        if (request.isOwnerIdProvided()) {
            o.setOwner(newOwner);
        }

        return toResponse(repository.save(o));
    }

    public TutoringOfferPageResponse searchByTag(
        String tag,
        int page,
        int size
    ) {
        if (tag == null || tag.isBlank() || tag.trim().length() > 40) {
            throw new InvalidRequestException(
                "Tag must contain 1 to 40 characters"
            );
        }

        Page<TutoringOffer> result =
            repository.findDistinctByTag(tag.trim(), createPageable(page, size));

        return toPageResponse(result);
    }

    public TutoringOfferPageResponse findByOwnerId(
        Long ownerId,
        int page,
        int size
    ) {
        if (ownerId == null || ownerId <= 0) {
            throw new InvalidRequestException(
                "Owner ID must be positive"
            );
        }

        if (!profileRepository.existsById(ownerId)) {
            throw new TutorProfileNotFoundException(
                "Tutor profile not found"
            );
        }

        Page<TutoringOffer> result =
            repository.findByOwner_Id(ownerId, createPageable(page, size));

        return toPageResponse(result);
    }
}