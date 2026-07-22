package mydao.SpringPractice.system.entity;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import mydao.SpringPractice.system.common.TaskStatus;
import mydao.SpringPractice.system.common.TaskType;

import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "curr_task")
public class CurrTask extends AbstractAuditBase {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "task_id")
    private Long taskId;

    @Column(nullable = false)
    private String title;

    @Column(length = 1000)
    private String description;

    @Column(nullable = false)
    private Long userId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TaskType type;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TaskStatus status = TaskStatus.READY;

    @Column(nullable = false)
    private Integer countedTimes = 0;

    private Integer expectedTimes;

    @OneToMany(mappedBy = "currTask", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    private List<CurrTime> currTimes = new ArrayList<>();

    public CurrTask(String title, String description, Long userId, TaskType type, TaskStatus status, Integer expectedTimes) {
        this.title = title;
        this.description = description;
        this.userId = userId;
        this.type = type;
        this.status = status == null ? TaskStatus.READY : status;
        this.expectedTimes = expectedTimes;
    }

    public void replaceCurrTimes(List<CurrTime> newCurrTimes) {
        this.currTimes.clear();
        if (newCurrTimes == null) {
            return;
        }
        newCurrTimes.forEach(this::addCurrTime);
    }

    public void addCurrTime(CurrTime currTime) {
        currTime.setCurrTask(this);
        this.currTimes.add(currTime);
    }
}
