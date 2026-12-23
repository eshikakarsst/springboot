package edu.sst.campusequipmentlending.dto;

import jakarta.validation.constraints.*;
import java.util.List;

public record EquipmentItemReplaceRequest(
    @NotNull @NotBlank @Size(min = 2, max = 100) String name,
    @NotNull @NotBlank @Size(min = 5, max = 1000) String description,
    @NotNull @Size(max = 10) List<@NotBlank @Size(min = 1, max = 40) String> tags,
    @NotNull @Positive Long ownerId) {
  public EquipmentItemReplaceRequest {
    name = RequestValues.trim(name);
    description = RequestValues.trim(description);
    tags = RequestValues.trimAll(tags);
  }
}
