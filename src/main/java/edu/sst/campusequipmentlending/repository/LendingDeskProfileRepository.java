package edu.sst.campusequipmentlending.repository;

import edu.sst.campusequipmentlending.entity.LendingDeskProfile;
import java.util.List;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;

public interface LendingDeskProfileRepository extends JpaRepository<LendingDeskProfile, Long> {
  @Query("select distinct e from LendingDeskProfile e join e.tags t where lower(t) = lower(:tag)")
  List<LendingDeskProfile> findDistinctByTag(@Param("tag") String tag);

  java.util.Optional<LendingDeskProfile> findByEmailIgnoreCase(String email);
}
