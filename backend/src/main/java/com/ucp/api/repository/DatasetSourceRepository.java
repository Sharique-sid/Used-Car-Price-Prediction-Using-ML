package com.ucp.api.repository;

import com.ucp.api.entity.DatasetSource;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface DatasetSourceRepository extends JpaRepository<DatasetSource, Long> {
    Optional<DatasetSource> findBySourceName(String sourceName);
    List<DatasetSource> findByActiveFlagTrue();
}
