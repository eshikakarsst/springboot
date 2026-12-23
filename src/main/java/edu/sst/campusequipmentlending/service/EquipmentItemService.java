package edu.sst.campusequipmentlending.service;

import edu.sst.campusequipmentlending.dto.*;
import edu.sst.campusequipmentlending.entity.*;
import edu.sst.campusequipmentlending.exception.*;
import edu.sst.campusequipmentlending.repository.*;
import java.util.*;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class EquipmentItemService {
  private final EquipmentItemRepository repository;
  private final LendingDeskProfileRepository profiles;

  public EquipmentItemService(EquipmentItemRepository repository, LendingDeskProfileRepository profiles) {
    this.repository = repository;
    this.profiles = profiles;
  }

  private String required(String value, String field, int min, int max) {
    String trimmed = value == null ? null : value.trim();
    if (trimmed == null || trimmed.length() < min || trimmed.length() > max)
      throw new InvalidRequestException(field + " must contain " + min + " to " + max + " characters after trimming");
    return trimmed;
  }

  private Set<String> tags(Collection<String> tags) {
    if (tags == null) throw new InvalidRequestException("tags is required");
    if (tags.size() > 10) throw new InvalidRequestException("tags must contain 0 to 10 items");
    Set<String> normalized = new HashSet<>();
    for (String tag : tags) {
      if (tag == null) throw new InvalidRequestException("tag must be nonblank");
      String trimmed = tag.trim();
      if (trimmed.isEmpty() || trimmed.length() > 40)
        throw new InvalidRequestException("tag must contain 1 to 40 characters after trimming");
      normalized.add(trimmed);
    }
    return normalized;
  }

  private LendingDeskProfile owner(Long id) {
    if (id == null || id <= 0) throw new InvalidRequestException("ownerId must be a positive integer");
    return profiles.findById(id).orElseThrow(
        () -> new LendingDeskProfileNotFoundException("Lending desk owner not found"));
  }

  private EquipmentItem get(Long id) {
    return repository.findById(id).orElseThrow(
        () -> new EquipmentItemNotFoundException("Equipment item not found"));
  }

  private EquipmentItemResponse response(EquipmentItem e) {
    return new EquipmentItemResponse(e.getId(), e.getName(), e.getDescription(),
        Set.copyOf(e.getTags()), e.getOwner().getId());
  }

  private EquipmentItemPageResponse page(Page<EquipmentItem> page, int requestedSize) {
    List<EquipmentItemResponse> content = page.getContent().stream().map(this::response).toList();
    boolean empty = page.getTotalElements() == 0;
    boolean first = empty || page.getNumber() == 0;
    boolean last = empty || (long) page.getNumber() + 1 >= page.getTotalPages();
    return new EquipmentItemPageResponse(content, page.getNumber(), requestedSize,
        page.getTotalElements(), page.getTotalPages(), first, last);
  }

  private boolean offsetExceedsDatabaseLimit(int page, int size) {
    return (long) page * size > Integer.MAX_VALUE;
  }

  private Page<EquipmentItem> emptyPage(int page, int size, long totalElements) {
    Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.ASC, "id"));
    return new PageImpl<>(List.of(), pageable, totalElements);
  }

  public EquipmentItemPageResponse findAll(int page, int size) {
    if (offsetExceedsDatabaseLimit(page, size)) {
      long totalElements = repository.findAll(PageRequest.of(0, 1)).getTotalElements();
      return page(emptyPage(page, size, totalElements), size);
    }
    return page(repository.findAll(PageRequest.of(page, size, Sort.by(Sort.Direction.ASC, "id"))), size);
  }

  public EquipmentItemResponse findById(Long id) { return response(get(id)); }

  public EquipmentItemPageResponse searchByTag(String tag, int page, int size) {
    String trimmed = tag == null ? "" : tag.trim();
    if (trimmed.isEmpty() || trimmed.length() > 40)
      throw new InvalidRequestException("tag must contain 1 to 40 characters after trimming");
    if (offsetExceedsDatabaseLimit(page, size)) {
      long totalElements = repository.findDistinctByTag(trimmed, PageRequest.of(0, 1)).getTotalElements();
      return page(emptyPage(page, size, totalElements), size);
    }
    return page(repository.findDistinctByTag(trimmed,
        PageRequest.of(page, size, Sort.by(Sort.Direction.ASC, "id"))), size);
  }

  public EquipmentItemPageResponse findByOwnerId(Long ownerId, int page, int size) {
    owner(ownerId);
    if (offsetExceedsDatabaseLimit(page, size)) {
      long totalElements = repository.findByOwner_Id(ownerId, PageRequest.of(0, 1)).getTotalElements();
      return page(emptyPage(page, size, totalElements), size);
    }
    return page(repository.findByOwner_Id(ownerId,
        PageRequest.of(page, size, Sort.by(Sort.Direction.ASC, "id"))), size);
  }

  public EquipmentItemResponse create(EquipmentItemCreateRequest body) {
    EquipmentItem e = new EquipmentItem();
    e.setName(required(body.name(), "name", 2, 100));
    e.setDescription(required(body.description(), "description", 5, 1000));
    e.setTags(tags(body.tags()));
    e.setOwner(owner(body.ownerId()));
    return response(repository.save(e));
  }

  public EquipmentItemResponse replace(Long id, EquipmentItemReplaceRequest body) {
    EquipmentItem e = get(id);
    e.setName(required(body.name(), "name", 2, 100));
    e.setDescription(required(body.description(), "description", 5, 1000));
    e.setTags(tags(body.tags()));
    e.setOwner(owner(body.ownerId()));
    return response(repository.save(e));
  }

  public EquipmentItemResponse patch(Long id, EquipmentItemPatchRequest body) {
    EquipmentItem e = get(id);
    if (!body.hasChanges()) return response(e);
    if (body.hasName()) e.setName(required(body.getName(), "name", 2, 100));
    if (body.hasDescription()) e.setDescription(required(body.getDescription(), "description", 5, 1000));
    if (body.hasTags()) e.setTags(tags(body.getTags()));
    if (body.hasOwnerId()) e.setOwner(owner(body.getOwnerId()));
    return response(repository.save(e));
  }
}
