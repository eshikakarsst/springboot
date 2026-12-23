package edu.sst.campusequipmentlending.dto;

import com.fasterxml.jackson.annotation.JsonSetter;
import com.fasterxml.jackson.annotation.Nulls;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.util.List;

public class LendingDeskProfilePatchRequest {
  private String name;
  private String email;
  private String summary;
  private List<String> tags;
  private boolean namePresent;
  private boolean emailPresent;
  private boolean summaryPresent;
  private boolean tagsPresent;

  @JsonSetter(value = "name", nulls = Nulls.FAIL)
  public void setName(String name) { this.name = RequestValues.trim(name); namePresent = true; }
  @JsonSetter(value = "email", nulls = Nulls.FAIL)
  public void setEmail(String email) { this.email = RequestValues.trim(email); emailPresent = true; }
  @JsonSetter(value = "summary", nulls = Nulls.FAIL)
  public void setSummary(String summary) { this.summary = RequestValues.trim(summary); summaryPresent = true; }
  @JsonSetter(value = "tags", nulls = Nulls.FAIL)
  public void setTags(List<String> tags) { this.tags = RequestValues.trimAll(tags); tagsPresent = true; }

  @Size(min = 2, max = 100) @Pattern(regexp = "(?s).*\\S.*")
  public String getName() { return name; }
  @Email @Size(max = 254) public String getEmail() { return email; }
  @Size(min = 5, max = 1000) @Pattern(regexp = "(?s).*\\S.*")
  public String getSummary() { return summary; }
  @Size(max = 10)
  public List<@NotBlank @Size(min = 1, max = 40) String> getTags() { return tags; }
  public boolean hasName() { return namePresent; }
  public boolean hasEmail() { return emailPresent; }
  public boolean hasSummary() { return summaryPresent; }
  public boolean hasTags() { return tagsPresent; }
  public boolean hasChanges() { return namePresent || emailPresent || summaryPresent || tagsPresent; }
}
