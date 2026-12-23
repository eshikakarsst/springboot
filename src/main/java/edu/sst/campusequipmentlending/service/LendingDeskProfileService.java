package edu.sst.campusequipmentlending.service;

import edu.sst.campusequipmentlending.dto.*;
import edu.sst.campusequipmentlending.entity.LendingDeskProfile;
import edu.sst.campusequipmentlending.exception.*;
import edu.sst.campusequipmentlending.repository.LendingDeskProfileRepository;
import java.util.*;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class LendingDeskProfileService {
  private final LendingDeskProfileRepository repository;

  public LendingDeskProfileService(LendingDeskProfileRepository repository) {
    this.repository = repository;
  }

  private String trimRequired(String value, String field, int min, int max) {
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

  private String email(String email) {
    String trimmed = trimRequired(email, "email", 1, 254);
    if (!trimmed.matches("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$"))
      throw new InvalidRequestException("email must be a valid email address");
    return trimmed.toLowerCase(Locale.ROOT);
  }

  private void ensureUniqueEmail(String email, Long currentId) {
    repository.findByEmailIgnoreCase(email)
        .filter(p -> !Objects.equals(p.getId(), currentId))
        .ifPresent(p -> { throw new DuplicateLendingDeskProfileEmailException("Email already belongs to another profile"); });
  }

  private LendingDeskProfile get(Long id) {
    return repository.findById(id).orElseThrow(
        () -> new LendingDeskProfileNotFoundException("Lending desk profile not found"));
  }

  private LendingDeskProfileResponse response(LendingDeskProfile e) {
    return new LendingDeskProfileResponse(e.getId(), e.getName(), e.getEmail(), e.getSummary(),
        Set.copyOf(e.getTags()));
  }

  private LendingDeskProfilePageResponse page(Page<LendingDeskProfile> page, int requestedSize) {
    List<LendingDeskProfileResponse> content = page.getContent().stream().map(this::response).toList();
    boolean empty = page.getTotalElements() == 0;
    boolean first = empty || page.getNumber() == 0;
    boolean last = empty || (long) page.getNumber() + 1 >= page.getTotalPages();
    return new LendingDeskProfilePageResponse(content, page.getNumber(), requestedSize,
        page.getTotalElements(), page.getTotalPages(), first, last);
  }

  private boolean offsetExceedsDatabaseLimit(int page, int size) {
    return (long) page * size > Integer.MAX_VALUE;
  }

  private Page<LendingDeskProfile> emptyPage(int page, int size, long totalElements) {
    Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.ASC, "id"));
    return new PageImpl<>(List.of(), pageable, totalElements);
  }

  public LendingDeskProfilePageResponse findAll(int page, int size) {
    if (offsetExceedsDatabaseLimit(page, size)) {
      long totalElements = repository.findAll(PageRequest.of(0, 1)).getTotalElements();
      return page(emptyPage(page, size, totalElements), size);
    }
    return page(repository.findAll(PageRequest.of(page, size, Sort.by(Sort.Direction.ASC, "id"))), size);
  }

  public LendingDeskProfileResponse findById(Long id) { return response(get(id)); }

  public LendingDeskProfilePageResponse searchByTag(String tag, int page, int size) {
    String trimmed = tag == null ? "" : tag.trim();
    if (trimmed.isEmpty() || trimmed.length() > 40)
      throw new InvalidRequestException("tag must contain 1 to 40 characters after trimming");
    Page<LendingDeskProfile> result;
    if (offsetExceedsDatabaseLimit(page, size)) {
      long totalElements = repository.findDistinctByTag(trimmed, PageRequest.of(0, 1)).getTotalElements();
      result = emptyPage(page, size, totalElements);
    } else {
      result = repository.findDistinctByTag(trimmed,
          PageRequest.of(page, size, Sort.by(Sort.Direction.ASC, "id")));
    }
    return page(result, size);
  }

  public LendingDeskProfileResponse create(LendingDeskProfileCreateRequest body) {
    LendingDeskProfile e = new LendingDeskProfile();
    e.setName(trimRequired(body.name(), "name", 2, 100));
    e.setEmail(email(body.email()));
    ensureUniqueEmail(e.getEmail(), null);
    e.setSummary(trimRequired(body.summary(), "summary", 5, 1000));
    e.setTags(tags(body.tags()));
    try { return response(repository.saveAndFlush(e)); }
    catch (DataIntegrityViolationException ex) { throw new DuplicateLendingDeskProfileEmailException("Email already belongs to another profile"); }
  }

  public LendingDeskProfileResponse replace(Long id, LendingDeskProfileReplaceRequest body) {
    LendingDeskProfile e = get(id);
    String normalizedEmail = email(body.email());
    ensureUniqueEmail(normalizedEmail, e.getId());
    e.setName(trimRequired(body.name(), "name", 2, 100));
    e.setEmail(normalizedEmail);
    e.setSummary(trimRequired(body.summary(), "summary", 5, 1000));
    e.setTags(tags(body.tags()));
    try { return response(repository.saveAndFlush(e)); }
    catch (DataIntegrityViolationException ex) { throw new DuplicateLendingDeskProfileEmailException("Email already belongs to another profile"); }
  }

  public LendingDeskProfileResponse patch(Long id, LendingDeskProfilePatchRequest body) {
    LendingDeskProfile e = get(id);
    if (!body.hasChanges()) return response(e);
    if (body.hasName()) e.setName(trimRequired(body.getName(), "name", 2, 100));
    if (body.hasEmail()) {
      String normalizedEmail = email(body.getEmail());
      ensureUniqueEmail(normalizedEmail, e.getId());
      e.setEmail(normalizedEmail);
    }
    if (body.hasSummary()) e.setSummary(trimRequired(body.getSummary(), "summary", 5, 1000));
    if (body.hasTags()) e.setTags(tags(body.getTags()));
    try { return response(repository.saveAndFlush(e)); }
    catch (DataIntegrityViolationException ex) { throw new DuplicateLendingDeskProfileEmailException("Email already belongs to another profile"); }
  }
}
