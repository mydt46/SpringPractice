package mydao.SpringPractice.system.repository;

import mydao.SpringPractice.system.entity.DailyTask;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface DailyTaskRepository extends JpaRepository<DailyTask, Long> {
    boolean existsByUserIdAndTaskIdAndTimesIdAndTaskDate(Long userId, Long taskId, Long timesId, LocalDate taskDate);

    List<DailyTask> findByUserIdAndTaskDate(Long userId, LocalDate taskDate);
}
