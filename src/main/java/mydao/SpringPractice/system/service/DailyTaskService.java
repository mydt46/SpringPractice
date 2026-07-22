package mydao.SpringPractice.system.service;

import lombok.RequiredArgsConstructor;
import mydao.SpringPractice.system.common.ActionType;
import mydao.SpringPractice.system.common.TaskStatus;
import mydao.SpringPractice.system.common.TaskType;
import mydao.SpringPractice.system.entity.CurrTask;
import mydao.SpringPractice.system.entity.CurrTime;
import mydao.SpringPractice.system.entity.DailyTask;
import mydao.SpringPractice.system.exception.DailyTaskNotFoundException;
import mydao.SpringPractice.system.repository.CurrTaskRepository;
import mydao.SpringPractice.system.repository.DailyTaskRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.Month;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class DailyTaskService {

    private final CurrTaskRepository currTaskRepository;
    private final DailyTaskRepository dailyTaskRepository;

    @Transactional(rollbackFor = Exception.class)
    public List<DailyTask> generate(Long userId, LocalDate taskDate) {
        LocalDate resolvedTaskDate = resolveTaskDate(taskDate);
        List<CurrTask> currTasks = currTaskRepository.findByUserIdAndStatus(userId, TaskStatus.READY);
        List<DailyTask> generatedTasks = new ArrayList<>();

        for (CurrTask currTask : currTasks) {
            for (CurrTime currTime : currTask.getCurrTimes()) {
                if (shouldGenerate(currTask, currTime, resolvedTaskDate) && !alreadyGenerated(currTask, currTime, resolvedTaskDate)) {
                    generatedTasks.add(dailyTaskRepository.save(new DailyTask(currTask, currTime, resolvedTaskDate)));
                }
            }
        }

        return generatedTasks;
    }

    public List<DailyTask> findByUserAndDate(Long userId, LocalDate taskDate) {
        return dailyTaskRepository.findByUserIdAndTaskDate(userId, resolveTaskDate(taskDate));
    }

    @Transactional(rollbackFor = Exception.class)
    public DailyTask updateStatus(Long dailyTaskId, TaskStatus status) {
        DailyTask dailyTask = dailyTaskRepository.findById(dailyTaskId)
                .orElseThrow(() -> new DailyTaskNotFoundException(Map.of("dailyTaskId", dailyTaskId)));
        dailyTask.updateStatus(status);
        return dailyTaskRepository.save(dailyTask);
    }

    private LocalDate resolveTaskDate(LocalDate taskDate) {
        return taskDate == null ? LocalDate.now() : taskDate;
    }

    private boolean alreadyGenerated(CurrTask currTask, CurrTime currTime, LocalDate taskDate) {
        return dailyTaskRepository.existsByUserIdAndTaskIdAndTimesIdAndTaskDate(
                currTask.getUserId(),
                currTask.getTaskId(),
                currTime.getTimesId(),
                taskDate
        );
    }

    private boolean shouldGenerate(CurrTask currTask, CurrTime currTime, LocalDate taskDate) {
        if (!TaskStatus.READY.equals(currTime.getStatus())) {
            return false;
        }

        return switch (currTask.getType()) {
            case DAILY -> ActionType.DAILY.equals(currTime.getActionType());
            case WEEKLY -> matchesDayOfWeek(currTime.getActionType(), taskDate.getDayOfWeek());
            case MONTHLY -> matchesExpectedDay(currTime, taskDate);
            case QUARTERLY -> matchesQuarter(currTime.getActionType(), taskDate) && matchesExpectedDayOrPeriodStart(currTime, taskDate);
            case SEMIANNUAL -> matchesHalfYear(currTime.getActionType(), taskDate) && matchesExpectedDayOrPeriodStart(currTime, taskDate);
            case ANNUAL -> matchesMonth(currTime.getActionType(), taskDate.getMonth()) && matchesExpectedDayOrPeriodStart(currTime, taskDate);
        };
    }

    private boolean matchesExpectedDay(CurrTime currTime, LocalDate taskDate) {
        return currTime.getExpectedDay() != null && currTime.getExpectedDay() == taskDate.getDayOfMonth();
    }

    private boolean matchesExpectedDayOrPeriodStart(CurrTime currTime, LocalDate taskDate) {
        if (currTime.getExpectedDay() == null) {
            return taskDate.getDayOfMonth() == 1;
        }
        return currTime.getExpectedDay() == taskDate.getDayOfMonth();
    }

    private boolean matchesDayOfWeek(ActionType actionType, DayOfWeek dayOfWeek) {
        if (actionType == null) {
            return false;
        }
        return actionType.name().equals(dayOfWeek.name());
    }

    private boolean matchesMonth(ActionType actionType, Month month) {
        if (actionType == null) {
            return false;
        }
        return actionType.name().equals(month.name());
    }

    private boolean matchesQuarter(ActionType actionType, LocalDate taskDate) {
        return switch (taskDate.getMonthValue()) {
            case 1, 2, 3 -> ActionType.Q1.equals(actionType);
            case 4, 5, 6 -> ActionType.Q2.equals(actionType);
            case 7, 8, 9 -> ActionType.Q3.equals(actionType);
            default -> ActionType.Q4.equals(actionType);
        };
    }

    private boolean matchesHalfYear(ActionType actionType, LocalDate taskDate) {
        return taskDate.getMonthValue() <= 6 ? ActionType.H1.equals(actionType) : ActionType.H2.equals(actionType);
    }
}
