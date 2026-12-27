
package edu.sst.peertutoringexchange.dto;

import java.util.Set;
import java.util.stream.Collectors;

public class TutoringOfferPatchRequest {

    private String title;
    private String description;
    private Set<String> tags;
    private Long ownerId;

    private boolean titleProvided;
    private boolean descriptionProvided;
    private boolean tagsProvided;
    private boolean ownerIdProvided;

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.titleProvided = true;
        this.title = title == null ? null : title.trim();
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.descriptionProvided = true;
        this.description = description == null ? null : description.trim();
    }

    public Set<String> getTags() {
        return tags;
    }

    public void setTags(Set<String> tags) {
        this.tagsProvided = true;

        this.tags = tags == null ? null : tags.stream()
            .map(tag -> tag == null ? null : tag.trim())
            .collect(Collectors.toSet());
    }

    public Long getOwnerId() {
        return ownerId;
    }

    public void setOwnerId(Long ownerId) {
        this.ownerIdProvided = true;
        this.ownerId = ownerId;
    }

    public boolean isTitleProvided() {
        return titleProvided;
    }

    public boolean isDescriptionProvided() {
        return descriptionProvided;
    }

    public boolean isTagsProvided() {
        return tagsProvided;
    }

    public boolean isOwnerIdProvided() {
        return ownerIdProvided;
    }
}