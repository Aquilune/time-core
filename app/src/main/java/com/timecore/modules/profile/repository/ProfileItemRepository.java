package com.timecore.modules.profile.repository;

import com.timecore.modules.profile.model.ProfileItemEntity;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ProfileItemRepository extends JpaRepository<ProfileItemEntity, Long> {
    List<ProfileItemEntity> findAllByOrderByTypeAscSortOrderAscIdAsc();
    void deleteAllInBatch();
}
