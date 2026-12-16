package edu.sst.campusequipmentlending.repository;

import edu.sst.campusequipmentlending.entity.EquipmentItem;
import java.util.List;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;

public interface EquipmentItemRepository extends JpaRepository<EquipmentItem, Long> {
  @Query("select distinct e from EquipmentItem e join e.tags t where lower(t) = lower(:tag)")
  List<EquipmentItem> findDistinctByTag(@Param("tag") String tag);

  List<EquipmentItem> findByOwner_Id(Long ownerId);
}
