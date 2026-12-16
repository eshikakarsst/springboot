package edu.sst.campusequipmentlending.dto;

import jakarta.validation.constraints.*;
import java.util.Set;

public record LendingDeskProfilePatchRequest(
    @Size(max = 255) @Pattern(regexp = "(?s).*\\S.*") String name,
    @Size(max = 255) @Pattern(regexp = "(?s).*\\S.*") @Email String email,
    @Size(max = 255) @Pattern(regexp = "(?s).*\\S.*") String summary,
    @Size(min = 1) Set<@NotBlank @Size(max = 60) String> tags) {}
