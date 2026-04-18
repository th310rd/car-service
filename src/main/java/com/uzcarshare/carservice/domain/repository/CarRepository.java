package com.uzcarshare.carservice.domain.repository;

import com.uzcarshare.carservice.domain.entity.Car;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CarRepository extends JpaRepository<Car, UUID> {

    boolean existsByPlateNumberIgnoreCase(String plateNumber);

    boolean existsByPlateNumberIgnoreCaseAndIdNot(String plateNumber, UUID excludedCarId);

    List<Car> findAllByOwnerIdOrderByCreatedAtDesc(UUID ownerId);
}
