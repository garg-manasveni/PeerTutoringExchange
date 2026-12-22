
package edu.sst.peertutoringexchange.dto;

import java.util.Set;

public class TutorProfileResponse {
    private Long id;
    private String name;
    private String email;
    private String bio;
    private Set<String> tags;

    public TutorProfileResponse(Long id, String name, String email, String bio, Set<String> tags) {
        this.id = id;
        this.name = name;
        this.email = email;
        this.bio = bio;
        this.tags = tags;
    }

    public Long getId() { return id; }
    public String getName() { return name; }
    public String getEmail() { return email; }
    public String getBio() { return bio; }
    public Set<String> getTags() { return tags; }
}