
package edu.sst.peertutoringexchange.dto;

import java.util.Set;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Size;

public class TutorProfilePatchRequest {

    private String name;
    private String email;
    private String bio;
    private Set<String> tags;

    private boolean nameProvided;
    private boolean emailProvided;
    private boolean bioProvided;
    private boolean tagsProvided;

    public String getName() {
        return name;
    }

    public void setName(String name) {
        nameProvided = true;
        this.name = name == null ? null : name.trim();
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        emailProvided = true;
        this.email = email == null ? null : email.trim();
    }

    public String getBio() {
        return bio;
    }

    public void setBio(String bio) {
        bioProvided = true;
        this.bio = bio == null ? null : bio.trim();
    }

    public Set<String> getTags() {
        return tags;
    }

    public void setTags(Set<String> tags) {
        tagsProvided = true;
        this.tags = tags == null ? null :
                tags.stream()
                    .map(tag -> tag == null ? null : tag.trim())
                    .collect(java.util.stream.Collectors.toSet());
    }

    public boolean isNameProvided() {
        return nameProvided;
    }

    public boolean isEmailProvided() {
        return emailProvided;
    }

    public boolean isBioProvided() {
        return bioProvided;
    }

    public boolean isTagsProvided() {
        return tagsProvided;
    }
}