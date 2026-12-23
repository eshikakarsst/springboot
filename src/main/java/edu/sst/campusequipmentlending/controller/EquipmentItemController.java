package edu.sst.campusequipmentlending.controller;

import edu.sst.campusequipmentlending.dto.*;
import edu.sst.campusequipmentlending.service.EquipmentItemService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import org.springframework.http.HttpStatus;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/listings")
@Validated
public class EquipmentItemController {
  private final EquipmentItemService service;

  public EquipmentItemController(EquipmentItemService service) {
    this.service = service;
  }

  @GetMapping
  public EquipmentItemPageResponse findAll(
      @RequestParam(defaultValue = "0") @Min(0) int page,
      @RequestParam(defaultValue = "10") @Min(1) @Max(100) int size) {
    return service.findAll(page, size);
  }

  @GetMapping("/{id}")
  public EquipmentItemResponse findById(@PathVariable @Positive Long id) {
    return service.findById(id);
  }

  @GetMapping("/search")
  public EquipmentItemPageResponse searchByTag(
      @RequestParam @NotBlank @Size(min = 1, max = 40) String tag,
      @RequestParam(defaultValue = "0") @Min(0) int page,
      @RequestParam(defaultValue = "10") @Min(1) @Max(100) int size) {
    return service.searchByTag(tag, page, size);
  }

  @GetMapping("/by-owner/{ownerId}")
  public EquipmentItemPageResponse findByOwnerId(
      @PathVariable @Positive Long ownerId,
      @RequestParam(defaultValue = "0") @Min(0) int page,
      @RequestParam(defaultValue = "10") @Min(1) @Max(100) int size) {
    return service.findByOwnerId(ownerId, page, size);
  }

  @PostMapping
  @ResponseStatus(HttpStatus.CREATED)
  public EquipmentItemResponse create(@Valid @RequestBody EquipmentItemCreateRequest body) {
    return service.create(body);
  }

  @PutMapping("/{id}")
  public EquipmentItemResponse replace(
      @PathVariable @Positive Long id, @Valid @RequestBody EquipmentItemReplaceRequest body) {
    return service.replace(id, body);
  }

  @PatchMapping("/{id}")
  public EquipmentItemResponse patch(
      @PathVariable @Positive Long id, @Valid @RequestBody EquipmentItemPatchRequest body) {
    return service.patch(id, body);
  }
}
