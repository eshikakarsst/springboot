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
public class LendingDeskProfileService {
  private final LendingDeskProfileRepository repository;

  public LendingDeskProfileService(LendingDeskProfileRepository repository) {
    this.repository = repository;
  }

  private String uniqueEmail(String email, Long currentId) {
    String normalized = email.toLowerCase(Locale.ROOT);
    if (repository
        .findByEmailIgnoreCase(normalized)
        .filter(p -> !p.getId().equals(currentId))
        .isPresent()) throw new ResponseStatusException(CONFLICT, "Email already used");
    return normalized;
  }

  private LendingDeskProfile get(Long id) {
    return repository.findById(id).orElseThrow(() -> new ResponseStatusException(NOT_FOUND));
  }

  private LendingDeskProfileResponse response(LendingDeskProfile e) {
    return new LendingDeskProfileResponse(
        e.getId(), e.getName(), e.getEmail(), e.getSummary(), Set.copyOf(e.getTags()));
  }

  public List<LendingDeskProfileResponse> findAll() {
    return repository.findAll().stream().map(this::response).toList();
  }

  public LendingDeskProfileResponse findById(Long id) {
    return response(get(id));
  }

  public List<LendingDeskProfileResponse> searchByTag(String tag) {
    if (tag.isBlank()) throw new ResponseStatusException(BAD_REQUEST);
    return repository.findDistinctByTag(tag.trim()).stream().map(this::response).toList();
  }

  public LendingDeskProfileResponse create(LendingDeskProfileCreateRequest body) {
    LendingDeskProfile e = new LendingDeskProfile();
    e.setName(body.name().trim());
    e.setEmail(uniqueEmail(body.email(), e.getId()));
    e.setSummary(body.summary().trim());
    e.setTags(new HashSet<>(body.tags()));
    return response(repository.save(e));
  }

  public LendingDeskProfileResponse replace(Long id, LendingDeskProfileReplaceRequest body) {
    LendingDeskProfile e = get(id);
    e.setName(body.name().trim());
    e.setEmail(uniqueEmail(body.email(), e.getId()));
    e.setSummary(body.summary().trim());
    e.setTags(new HashSet<>(body.tags()));
    return response(repository.save(e));
  }

  public LendingDeskProfileResponse patch(Long id, LendingDeskProfilePatchRequest body) {
    LendingDeskProfile e = get(id);
    if (body.name() == null
        && body.email() == null
        && body.summary() == null
        && body.tags() == null)
      throw new ResponseStatusException(BAD_REQUEST, "No changes supplied");
    if (body.name() != null) e.setName(body.name().trim());
    if (body.email() != null) e.setEmail(uniqueEmail(body.email(), e.getId()));
    if (body.summary() != null) e.setSummary(body.summary().trim());
    if (body.tags() != null) e.setTags(new HashSet<>(body.tags()));
    return response(repository.save(e));
  }
}
