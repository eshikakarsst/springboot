package edu.sst.campusequipmentlending.repository;

import edu.sst.campusequipmentlending.entity.EquipmentItem;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;

public interface EquipmentItemRepository extends JpaRepository<EquipmentItem, Long> {
  @Query("select distinct e from EquipmentItem e join e.tags t where lower(t) = lower(:tag)")
  Page<EquipmentItem> findDistinctByTag(@Param("tag") String tag, Pageable pageable);

  Page<EquipmentItem> findByOwner_Id(Long ownerId, Pageable pageable);
}
