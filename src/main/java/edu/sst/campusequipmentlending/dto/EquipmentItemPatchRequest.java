package edu.sst.campusequipmentlending.dto;

import jakarta.validation.constraints.*;
import java.util.Set;

public record EquipmentItemPatchRequest(
    @Size(max = 255) @Pattern(regexp = "(?s).*\\S.*") String name,
    @Size(max = 255) @Pattern(regexp = "(?s).*\\S.*") String description,
    @Size(min = 1) Set<@NotBlank @Size(max = 60) String> tags,
    @Positive Long ownerId) {}
