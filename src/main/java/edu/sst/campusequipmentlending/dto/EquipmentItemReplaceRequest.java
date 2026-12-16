package edu.sst.campusequipmentlending.dto;

import jakarta.validation.constraints.*;
import java.util.Set;

public record EquipmentItemReplaceRequest(
    @NotNull @Size(max = 255) @Pattern(regexp = "(?s).*\\S.*") String name,
    @NotNull @Size(max = 255) @Pattern(regexp = "(?s).*\\S.*") String description,
    @NotNull @Size(min = 1) Set<@NotBlank @Size(max = 60) String> tags,
    @NotNull @Positive Long ownerId) {}
