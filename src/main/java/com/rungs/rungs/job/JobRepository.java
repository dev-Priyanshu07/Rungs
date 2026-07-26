package com.rungs.rungs.job;

import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface JobRepository extends JpaRepository<Job, UUID> {

	Optional<Job> findByUploadId(UUID uploadId);
}
