package edu.sst.campusequipmentlending.dto;

import jakarta.validation.constraints.*;
import java.util.Set;

public record LendingDeskProfileReplaceRequest(
    @NotNull @Size(min = 2, max = 100) @Pattern(regexp = "(?s).*\\S.*") String name,
    @NotNull @Email @Size(max = 254) String email,
    @NotNull @Size(min = 5, max = 1000) @Pattern(regexp = "(?s).*\\S.*") String summary,
    @NotNull @Size(max = 10) Set<@NotBlank @Size(min = 1, max = 40) String> tags) {}
