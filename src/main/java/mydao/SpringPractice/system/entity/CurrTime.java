package mydao.SpringPractice.system.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import mydao.SpringPractice.system.common.ActionType;
import mydao.SpringPractice.system.common.TaskStatus;

@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "curr_times")
public class CurrTime extends AbstractAuditBase {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "times_id")
    private Long timesId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "task_id", nullable = false)
    private CurrTask currTask;

    private Integer expectedDay;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TaskStatus status = TaskStatus.READY;

    @Enumerated(EnumType.STRING)
    private ActionType actionType;

    public CurrTime(CurrTask currTask, Integer expectedDay, TaskStatus status, ActionType actionType) {
        this.currTask = currTask;
        this.expectedDay = expectedDay;
        this.status = status == null ? TaskStatus.READY : status;
        this.actionType = actionType;
    }
}
