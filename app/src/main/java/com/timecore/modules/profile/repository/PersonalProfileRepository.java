package com.timecore.modules.profile.repository;

import com.timecore.modules.profile.model.PersonalProfileEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface PersonalProfileRepository extends JpaRepository<PersonalProfileEntity, Long> {
}
