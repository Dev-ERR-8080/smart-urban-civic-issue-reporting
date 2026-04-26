package org.example.issue_service.repository;

import org.example.issue_service.model.DTO.WardMapping;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface WardMappingRepository extends MongoRepository<WardMapping, Long> {

}
