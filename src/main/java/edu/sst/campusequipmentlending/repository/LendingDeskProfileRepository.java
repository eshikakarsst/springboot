package edu.sst.campusequipmentlending.repository;

import edu.sst.campusequipmentlending.entity.LendingDeskProfile;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;

public interface LendingDeskProfileRepository extends JpaRepository<LendingDeskProfile, Long> {
  @Query("select distinct e from LendingDeskProfile e join e.tags t where lower(t) = lower(:tag)")
  Page<LendingDeskProfile> findDistinctByTag(@Param("tag") String tag, Pageable pageable);

  Optional<LendingDeskProfile> findByEmailIgnoreCase(String email);
}
