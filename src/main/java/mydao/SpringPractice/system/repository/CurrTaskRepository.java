package mydao.SpringPractice.system.repository;

import mydao.SpringPractice.system.common.TaskStatus;
import mydao.SpringPractice.system.entity.CurrTask;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CurrTaskRepository extends JpaRepository<CurrTask, Long> {

    @Override
    @EntityGraph(attributePaths = "currTimes")
    List<CurrTask> findAll();

    @EntityGraph(attributePaths = "currTimes")
    List<CurrTask> findByUserId(Long userId);

    @EntityGraph(attributePaths = "currTimes")
    List<CurrTask> findByUserIdAndStatus(Long userId, TaskStatus status);

    @EntityGraph(attributePaths = "currTimes")
    Optional<CurrTask> findByTaskId(Long taskId);
}
