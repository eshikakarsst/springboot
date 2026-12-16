package edu.sst.campusequipmentlending.service;

import static org.springframework.http.HttpStatus.*;

import edu.sst.campusequipmentlending.dto.*;
import edu.sst.campusequipmentlending.entity.*;
import edu.sst.campusequipmentlending.repository.*;
import java.util.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
@Transactional
public class EquipmentItemService {
  private final EquipmentItemRepository repository;
  private final LendingDeskProfileRepository profiles;

  public EquipmentItemService(
      EquipmentItemRepository repository, LendingDeskProfileRepository profiles) {
    this.repository = repository;
    this.profiles = profiles;
  }

  private LendingDeskProfile owner(Long id) {
    return profiles
        .findById(id)
        .orElseThrow(() -> new ResponseStatusException(NOT_FOUND, "Owner not found"));
  }

  public List<EquipmentItemResponse> findByOwnerId(Long ownerId) {
    owner(ownerId);
    return repository.findByOwner_Id(ownerId).stream().map(this::response).toList();
  }

  private EquipmentItem get(Long id) {
    return repository.findById(id).orElseThrow(() -> new ResponseStatusException(NOT_FOUND));
  }

  private EquipmentItemResponse response(EquipmentItem e) {
    return new EquipmentItemResponse(
        e.getId(), e.getName(), e.getDescription(), Set.copyOf(e.getTags()), e.getOwner().getId());
  }

  public List<EquipmentItemResponse> findAll() {
    return repository.findAll().stream().map(this::response).toList();
  }

  public EquipmentItemResponse findById(Long id) {
    return response(get(id));
  }

  public List<EquipmentItemResponse> searchByTag(String tag) {
    if (tag.isBlank()) throw new ResponseStatusException(BAD_REQUEST);
    return repository.findDistinctByTag(tag.trim()).stream().map(this::response).toList();
  }

  public EquipmentItemResponse create(EquipmentItemCreateRequest body) {
    EquipmentItem e = new EquipmentItem();
    e.setName(body.name().trim());
    e.setDescription(body.description().trim());
    e.setTags(new HashSet<>(body.tags()));
    e.setOwner(owner(body.ownerId()));
    return response(repository.save(e));
  }

  public EquipmentItemResponse replace(Long id, EquipmentItemReplaceRequest body) {
    EquipmentItem e = get(id);
    e.setName(body.name().trim());
    e.setDescription(body.description().trim());
    e.setTags(new HashSet<>(body.tags()));
    e.setOwner(owner(body.ownerId()));
    return response(repository.save(e));
  }

  public EquipmentItemResponse patch(Long id, EquipmentItemPatchRequest body) {
    EquipmentItem e = get(id);
    if (body.name() == null
        && body.description() == null
        && body.tags() == null
        && body.ownerId() == null)
      throw new ResponseStatusException(BAD_REQUEST, "No changes supplied");
    if (body.name() != null) e.setName(body.name().trim());
    if (body.description() != null) e.setDescription(body.description().trim());
    if (body.tags() != null) e.setTags(new HashSet<>(body.tags()));
    if (body.ownerId() != null) e.setOwner(owner(body.ownerId()));
    return response(repository.save(e));
  }
}
