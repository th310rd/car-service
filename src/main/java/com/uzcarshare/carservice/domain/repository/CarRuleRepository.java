package com.uzcarshare.carservice.domain.repository;

import com.uzcarshare.carservice.domain.entity.CarRule;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CarRuleRepository extends JpaRepository<CarRule, UUID> {

    List<CarRule> findAllByCarIdOrderByCreatedAtAsc(UUID carId);

    List<CarRule> findAllByCarIdAndIsActiveTrueOrderByCreatedAtAsc(UUID carId);
}
