package org.example.issue_service.repository;

import org.example.issue_service.model.IssueDuplicate;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface IssueDuplicateRepository extends MongoRepository<IssueDuplicate,Long> {
}
