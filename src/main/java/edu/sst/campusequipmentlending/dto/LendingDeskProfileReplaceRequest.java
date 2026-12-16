package edu.sst.campusequipmentlending.dto;

import jakarta.validation.constraints.*;
import java.util.Set;

public record LendingDeskProfileReplaceRequest(
    @NotNull @Size(max = 255) @Pattern(regexp = "(?s).*\\S.*") String name,
    @NotNull @Size(max = 255) @Pattern(regexp = "(?s).*\\S.*") @Email String email,
    @NotNull @Size(max = 255) @Pattern(regexp = "(?s).*\\S.*") String summary,
    @NotNull @Size(min = 1) Set<@NotBlank @Size(max = 60) String> tags) {}
