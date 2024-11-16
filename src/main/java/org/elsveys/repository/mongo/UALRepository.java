package org.elsveys.repository.mongo;

import org.elsveys.document.UAL;
import org.elsveys.enums.Action;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface UALRepository extends MongoRepository<UAL, String> {
    List<UAL> findByUserId(Integer userId);
    List<UAL> findByUserIdOrderByTimestamp(Integer userId);
    List<UAL> findByActionOrderByTimestamp(Action action);

}
