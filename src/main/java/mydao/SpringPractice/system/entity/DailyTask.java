package mydao.SpringPractice.system.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import mydao.SpringPractice.system.common.TaskStatus;
import mydao.SpringPractice.system.common.TaskType;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "daily_task")
public class DailyTask extends AbstractAuditBase {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "daily_task_id")
    private Long dailyTaskId;

    @Column(nullable = false)
    private Long userId;

    @Column(nullable = false)
    private Long taskId;

    @Column(nullable = false)
    private Long timesId;

    @Column(nullable = false)
    private String title;

    @Column(length = 1000)
    private String description;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TaskType type;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TaskStatus status = TaskStatus.READY;

    @Column(nullable = false)
    private LocalDate taskDate;

    private LocalDateTime completedDate;

    private String timeCustom;

    public DailyTask(CurrTask currTask, CurrTime currTime, LocalDate taskDate) {
        this.userId = currTask.getUserId();
        this.taskId = currTask.getTaskId();
        this.timesId = currTime.getTimesId();
        this.title = currTask.getTitle();
        this.description = currTask.getDescription();
        this.type = currTask.getType();
        this.status = TaskStatus.READY;
        this.taskDate = taskDate;
    }

    public void updateStatus(TaskStatus status) {
        this.status = status;
        this.completedDate = TaskStatus.DONE.equals(status) ? LocalDateTime.now() : null;
    }
}
