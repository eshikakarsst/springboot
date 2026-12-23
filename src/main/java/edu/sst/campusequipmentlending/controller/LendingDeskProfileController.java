package edu.sst.campusequipmentlending.controller;

import edu.sst.campusequipmentlending.dto.*;
import edu.sst.campusequipmentlending.service.LendingDeskProfileService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import org.springframework.http.HttpStatus;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/profiles")
@Validated
public class LendingDeskProfileController {
  private final LendingDeskProfileService service;

  public LendingDeskProfileController(LendingDeskProfileService service) {
    this.service = service;
  }

  @GetMapping
  public LendingDeskProfilePageResponse findAll(
      @RequestParam(defaultValue = "0") @Min(0) int page,
      @RequestParam(defaultValue = "10") @Min(1) @Max(100) int size) {
    return service.findAll(page, size);
  }

  @GetMapping("/{id}")
  public LendingDeskProfileResponse findById(@PathVariable @Positive Long id) {
    return service.findById(id);
  }

  @GetMapping("/search")
  public LendingDeskProfilePageResponse searchByTag(
      @RequestParam @NotBlank @Size(min = 1, max = 40) String tag,
      @RequestParam(defaultValue = "0") @Min(0) int page,
      @RequestParam(defaultValue = "10") @Min(1) @Max(100) int size) {
    return service.searchByTag(tag, page, size);
  }

  @PostMapping
  @ResponseStatus(HttpStatus.CREATED)
  public LendingDeskProfileResponse create(
      @Valid @RequestBody LendingDeskProfileCreateRequest body) {
    return service.create(body);
  }

  @PutMapping("/{id}")
  public LendingDeskProfileResponse replace(
      @PathVariable @Positive Long id, @Valid @RequestBody LendingDeskProfileReplaceRequest body) {
    return service.replace(id, body);
  }

  @PatchMapping("/{id}")
  public LendingDeskProfileResponse patch(
      @PathVariable @Positive Long id, @Valid @RequestBody LendingDeskProfilePatchRequest body) {
    return service.patch(id, body);
  }
}
