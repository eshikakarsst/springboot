package edu.sst.campusequipmentlending.dto;

import jakarta.validation.constraints.*;
import java.util.Set;

public record EquipmentItemReplaceRequest(
    @NotNull @Size(min = 2, max = 100) @Pattern(regexp = "(?s).*\\S.*") String name,
    @NotNull @Size(min = 5, max = 1000) @Pattern(regexp = "(?s).*\\S.*") String description,
    @NotNull @Size(max = 10) Set<@NotBlank @Size(min = 1, max = 40) String> tags,
    @NotNull @Positive Long ownerId) {}
