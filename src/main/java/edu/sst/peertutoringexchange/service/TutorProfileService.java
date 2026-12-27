
package edu.sst.peertutoringexchange.service;

import java.util.HashSet;
import java.util.Set;
import java.util.regex.Pattern;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import edu.sst.peertutoringexchange.dto.*;
import edu.sst.peertutoringexchange.entity.TutorProfile;
import edu.sst.peertutoringexchange.exception.DuplicateTutorProfileEmailException;
import edu.sst.peertutoringexchange.exception.InvalidRequestException;
import edu.sst.peertutoringexchange.exception.TutorProfileNotFoundException;
import edu.sst.peertutoringexchange.repository.TutorProfileRepository;

@Service
public class TutorProfileService {

    private final TutorProfileRepository repository;

    private static final Pattern EMAIL_PATTERN =
        Pattern.compile("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$");

    public TutorProfileService(TutorProfileRepository repository) {
        this.repository = repository;
    }

    private TutorProfileResponse toResponse(TutorProfile p) {
        return new TutorProfileResponse(
            p.getId(),
            p.getName(),
            p.getEmail(),
            p.getBio(),
            new HashSet<>(p.getTags())
        );
    }

    private TutorProfilePageResponse toPageResponse(Page<TutorProfile> result) {
        return new TutorProfilePageResponse(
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

    private void checkEmailAvailability(String email, Long currentId) {
        repository.findByEmailIgnoreCase(email).ifPresent(existing -> {
            if (currentId == null || !existing.getId().equals(currentId)) {
                throw new DuplicateTutorProfileEmailException(
                    "Email already exists"
                );
            }
        });
    }

    private TutorProfile saveProfile(TutorProfile profile) {
        try {
            return repository.save(profile);
        } catch (DataIntegrityViolationException ex) {
            throw new DuplicateTutorProfileEmailException(
                "Email already exists"
            );
        }
    }

    public TutorProfileResponse create(TutorProfileCreateRequest request) {
        String email = request.getEmail().trim();
        checkEmailAvailability(email, null);

        TutorProfile p = new TutorProfile();
        p.setName(request.getName().trim());
        p.setEmail(email);
        p.setBio(request.getBio().trim());
        p.setTags(new HashSet<>(request.getTags()));

        return toResponse(saveProfile(p));
    }

    public TutorProfilePageResponse findAll(int page, int size) {
        Page<TutorProfile> result =
            repository.findAll(createPageable(page, size));

        return toPageResponse(result);
    }

    public TutorProfileResponse findById(Long id) {
        TutorProfile p = repository.findById(id)
            .orElseThrow(() -> new TutorProfileNotFoundException(
                "Tutor profile not found"
            ));

        return toResponse(p);
    }

    public TutorProfileResponse replace(
        Long id,
        TutorProfileReplaceRequest request
    ) {
        TutorProfile p = repository.findById(id)
            .orElseThrow(() -> new TutorProfileNotFoundException(
                "Tutor profile not found"
            ));

        String email = request.getEmail().trim();
        checkEmailAvailability(email, id);

        p.setName(request.getName().trim());
        p.setEmail(email);
        p.setBio(request.getBio().trim());
        p.setTags(new HashSet<>(request.getTags()));

        return toResponse(saveProfile(p));
    }

    public TutorProfileResponse patch(
        Long id,
        TutorProfilePatchRequest request
    ) {
        TutorProfile p = repository.findById(id)
            .orElseThrow(() -> new TutorProfileNotFoundException(
                "Tutor profile not found"
            ));

        // Validate all supplied values before changing the entity.

        if (request.isNameProvided()) {
            String name = request.getName();

            if (name == null || name.trim().length() < 2
                || name.trim().length() > 100) {
                throw new InvalidRequestException(
                    "Name must contain 2 to 100 characters"
                );
            }
        }

        if (request.isEmailProvided()) {
            String email = request.getEmail();

            if (email == null || email.length() > 254
                || !EMAIL_PATTERN.matcher(email.trim()).matches()) {
                throw new InvalidRequestException(
                    "A valid email is required"
                );
            }

            checkEmailAvailability(email.trim(), id);
        }

        if (request.isBioProvided()) {
            String bio = request.getBio();

            if (bio == null || bio.trim().length() < 5
                || bio.trim().length() > 1000) {
                throw new InvalidRequestException(
                    "Bio must contain 5 to 1000 characters"
                );
            }
        }

        if (request.isTagsProvided()) {
            validateTags(request.getTags());
        }

        // Apply changes only after all validation succeeds.

        if (request.isNameProvided()) {
            p.setName(request.getName().trim());
        }

        if (request.isEmailProvided()) {
            p.setEmail(request.getEmail().trim());
        }

        if (request.isBioProvided()) {
            p.setBio(request.getBio().trim());
        }

        if (request.isTagsProvided()) {
            p.setTags(new HashSet<>(request.getTags()));
        }

        return toResponse(saveProfile(p));
    }

    public TutorProfilePageResponse searchByTag(
        String tag,
        int page,
        int size
    ) {
        if (tag == null || tag.isBlank() || tag.trim().length() > 40) {
            throw new InvalidRequestException(
                "Tag must contain 1 to 40 characters"
            );
        }

        Page<TutorProfile> result =
            repository.findDistinctByTag(tag.trim(), createPageable(page, size));

        return toPageResponse(result);
    }
}