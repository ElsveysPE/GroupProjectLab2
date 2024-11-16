package org.elsveys.repository.mongo;

import org.elsveys.document.TaskClarification;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TaskClarificationRepository extends MongoRepository<TaskClarification, String> {
    List<TaskClarification> findByTeamLeadIdOrderByCreatedAtDesc(Integer teamLeadId);
    List<TaskClarification> findByTaskIdOrderByCreatedAtDesc(Integer taskId);
    List<TaskClarification> findByTaskId(Integer taskId);

    @Query("{$text: {$search:?0}}")
    List<TaskClarification> searchByText(String searchText);
}
