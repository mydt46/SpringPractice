package mydao.SpringPractice.system.service;

import lombok.RequiredArgsConstructor;
import mydao.SpringPractice.system.common.ActionType;
import mydao.SpringPractice.system.common.TaskStatus;
import mydao.SpringPractice.system.common.TaskType;
import mydao.SpringPractice.system.entity.CurrTask;
import mydao.SpringPractice.system.entity.CurrTime;
import mydao.SpringPractice.system.exception.CurrTaskNotFoundException;
import mydao.SpringPractice.system.exception.InvalidTaskScheduleException;
import mydao.SpringPractice.system.repository.CurrTaskRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.EnumSet;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class CurrTaskService {

    private static final EnumSet<ActionType> WEEKLY_ACTIONS = EnumSet.of(
            ActionType.MONDAY,
            ActionType.TUESDAY,
            ActionType.WEDNESDAY,
            ActionType.THURSDAY,
            ActionType.FRIDAY,
            ActionType.SATURDAY,
            ActionType.SUNDAY
    );
    private static final EnumSet<ActionType> QUARTERLY_ACTIONS = EnumSet.of(
            ActionType.Q1,
            ActionType.Q2,
            ActionType.Q3,
            ActionType.Q4
    );
    private static final EnumSet<ActionType> SEMIANNUAL_ACTIONS = EnumSet.of(ActionType.H1, ActionType.H2);
    private static final EnumSet<ActionType> ANNUAL_ACTIONS = EnumSet.of(
            ActionType.JANUARY,
            ActionType.FEBRUARY,
            ActionType.MARCH,
            ActionType.APRIL,
            ActionType.MAY,
            ActionType.JUNE,
            ActionType.JULY,
            ActionType.AUGUST,
            ActionType.SEPTEMBER,
            ActionType.OCTOBER,
            ActionType.NOVEMBER,
            ActionType.DECEMBER
    );

    private final CurrTaskRepository currTaskRepository;

    @Transactional(rollbackFor = Exception.class)
    public CurrTask create(CurrTask currTask) {
        validateSchedule(currTask);
        return currTaskRepository.save(currTask);
    }

    @Transactional(rollbackFor = Exception.class)
    public CurrTask update(Long taskId, CurrTask requestTask) {
        CurrTask currTask = findById(taskId);
        currTask.setTitle(requestTask.getTitle());
        currTask.setDescription(requestTask.getDescription());
        currTask.setUserId(requestTask.getUserId());
        currTask.setType(requestTask.getType());
        currTask.setStatus(requestTask.getStatus());
        currTask.setExpectedTimes(requestTask.getExpectedTimes());
        currTask.replaceCurrTimes(requestTask.getCurrTimes());
        validateSchedule(currTask);
        return currTaskRepository.save(currTask);
    }

    @Transactional(rollbackFor = Exception.class)
    public void delete(Long taskId) {
        CurrTask currTask = findById(taskId);
        currTaskRepository.delete(currTask);
    }

    public List<CurrTask> findAll(Long userId) {
        if (userId == null) {
            return currTaskRepository.findAll();
        }
        return currTaskRepository.findByUserId(userId);
    }

    public CurrTask findById(Long taskId) {
        return currTaskRepository.findByTaskId(taskId)
                .orElseThrow(() -> new CurrTaskNotFoundException(Map.of("taskId", taskId)));
    }

    private void validateSchedule(CurrTask currTask) {
        if (currTask.getCurrTimes() == null || currTask.getCurrTimes().isEmpty()) {
            return;
        }

        for (CurrTime currTime : currTask.getCurrTimes()) {
            validateCurrTime(currTask.getType(), currTime);
        }
    }

    private void validateCurrTime(TaskType type, CurrTime currTime) {
        switch (type) {
            case DAILY -> requireAction(type, currTime, EnumSet.of(ActionType.DAILY));
            case WEEKLY -> requireAction(type, currTime, WEEKLY_ACTIONS);
            case MONTHLY -> requireExpectedDay(type, currTime);
            case QUARTERLY -> {
                requireAction(type, currTime, QUARTERLY_ACTIONS);
                validateExpectedDayWhenPresent(type, currTime);
            }
            case SEMIANNUAL -> {
                requireAction(type, currTime, SEMIANNUAL_ACTIONS);
                validateExpectedDayWhenPresent(type, currTime);
            }
            case ANNUAL -> {
                requireAction(type, currTime, ANNUAL_ACTIONS);
                validateExpectedDayWhenPresent(type, currTime);
            }
        }
    }

    private void requireAction(TaskType type, CurrTime currTime, EnumSet<ActionType> allowedActions) {
        if (currTime.getActionType() == null || !allowedActions.contains(currTime.getActionType())) {
            throw invalid(type, currTime, "actionType");
        }
    }

    private void requireExpectedDay(TaskType type, CurrTime currTime) {
        validateExpectedDayWhenPresent(type, currTime);
        if (currTime.getExpectedDay() == null) {
            throw invalid(type, currTime, "expectedDay");
        }
    }

    private void validateExpectedDayWhenPresent(TaskType type, CurrTime currTime) {
        Integer expectedDay = currTime.getExpectedDay();
        if (expectedDay != null && (expectedDay < 1 || expectedDay > 31)) {
            throw invalid(type, currTime, "expectedDay");
        }
    }

    private InvalidTaskScheduleException invalid(TaskType type, CurrTime currTime, String field) {
        return new InvalidTaskScheduleException(Map.of(
                "type", type,
                "field", field,
                "actionType", String.valueOf(currTime.getActionType()),
                "expectedDay", String.valueOf(currTime.getExpectedDay())
        ));
    }
}
