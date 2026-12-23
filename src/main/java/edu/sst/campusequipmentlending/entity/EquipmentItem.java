package edu.sst.campusequipmentlending.entity;

import jakarta.persistence.*;
import java.util.Set;

@Entity
public class EquipmentItem {
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  public Long getId() {
    return id;
  }

  @Column(nullable = false)
  private String name;

  public String getName() {
    return name;
  }

  public void setName(String name) {
    this.name = name;
  }

  @Column(nullable = false, length = 1000)
  private String description;

  public String getDescription() {
    return description;
  }

  public void setDescription(String description) {
    this.description = description;
  }

  @ElementCollection
  @Column(name = "tag", nullable = false)
  private Set<String> tags;

  public Set<String> getTags() {
    return tags;
  }

  public void setTags(Set<String> tags) {
    this.tags = tags;
  }

  @ManyToOne(optional = false)
  @JoinColumn(name = "owner_id", nullable = false)
  private LendingDeskProfile owner;

  public LendingDeskProfile getOwner() {
    return owner;
  }

  public void setOwner(LendingDeskProfile owner) {
    this.owner = owner;
  }
}
