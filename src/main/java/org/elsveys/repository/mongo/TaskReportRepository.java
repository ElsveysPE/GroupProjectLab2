package org.elsveys.repository.mongo;

import jakarta.persistence.criteria.CriteriaBuilder;
import org.elsveys.document.TaskReport;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TaskReportRepository extends MongoRepository<TaskReport, String> {
    List<TaskReport> findByUserIdOrderByCompletedAtDesc(Integer userId);
    List<TaskReport> findByTaskIdOrderByCompletedAtDesc(Integer taskId);
    List<TaskReport> findByTaskId(Integer taskId);

    @Query("{$text: {$search:?0}}")
    List<TaskReport> searchByText(String searchText);
}
