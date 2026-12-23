package edu.sst.campusequipmentlending.dto;

import jakarta.validation.constraints.*;
import java.util.List;

public record LendingDeskProfileReplaceRequest(
    @NotNull @NotBlank @Size(min = 2, max = 100) String name,
    @NotNull @Email @Size(max = 254) String email,
    @NotNull @NotBlank @Size(min = 5, max = 1000) String summary,
    @NotNull @Size(max = 10) List<@NotBlank @Size(min = 1, max = 40) String> tags) {
  public LendingDeskProfileReplaceRequest {
    name = RequestValues.trim(name);
    email = RequestValues.trim(email);
    summary = RequestValues.trim(summary);
    tags = RequestValues.trimAll(tags);
  }
}
