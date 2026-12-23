package edu.sst.campusequipmentlending.dto;

import com.fasterxml.jackson.annotation.JsonSetter;
import com.fasterxml.jackson.annotation.Nulls;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import java.util.List;

public class EquipmentItemPatchRequest {
  private String name;
  private String description;
  private List<String> tags;
  private Long ownerId;
  private boolean namePresent;
  private boolean descriptionPresent;
  private boolean tagsPresent;
  private boolean ownerIdPresent;

  @JsonSetter(value = "name", nulls = Nulls.FAIL)
  public void setName(String name) { this.name = RequestValues.trim(name); namePresent = true; }
  @JsonSetter(value = "description", nulls = Nulls.FAIL)
  public void setDescription(String description) { this.description = RequestValues.trim(description); descriptionPresent = true; }
  @JsonSetter(value = "tags", nulls = Nulls.FAIL)
  public void setTags(List<String> tags) { this.tags = RequestValues.trimAll(tags); tagsPresent = true; }
  @JsonSetter(value = "ownerId", nulls = Nulls.FAIL)
  public void setOwnerId(Long ownerId) { this.ownerId = ownerId; ownerIdPresent = true; }

  @Size(min = 2, max = 100) @Pattern(regexp = "(?s).*\\S.*")
  public String getName() { return name; }
  @Size(min = 5, max = 1000) @Pattern(regexp = "(?s).*\\S.*")
  public String getDescription() { return description; }
  @Size(max = 10)
  public List<@NotBlank @Size(min = 1, max = 40) String> getTags() { return tags; }
  @Positive public Long getOwnerId() { return ownerId; }
  public boolean hasName() { return namePresent; }
  public boolean hasDescription() { return descriptionPresent; }
  public boolean hasTags() { return tagsPresent; }
  public boolean hasOwnerId() { return ownerIdPresent; }
  public boolean hasChanges() { return namePresent || descriptionPresent || tagsPresent || ownerIdPresent; }
}
