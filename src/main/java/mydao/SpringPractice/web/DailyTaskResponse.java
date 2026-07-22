package mydao.SpringPractice.web;

import mydao.SpringPractice.system.common.TaskStatus;
import mydao.SpringPractice.system.common.TaskType;
import mydao.SpringPractice.system.entity.DailyTask;

import java.time.LocalDate;
import java.time.LocalDateTime;

public record DailyTaskResponse(
        Long dailyTaskId,
        Long userId,
        Long taskId,
        Long timesId,
        String title,
        String description,
        TaskType type,
        TaskStatus status,
        LocalDate taskDate,
        LocalDateTime completedDate,
        String timeCustom
) {
    public static DailyTaskResponse from(DailyTask dailyTask) {
        return new DailyTaskResponse(
                dailyTask.getDailyTaskId(),
                dailyTask.getUserId(),
                dailyTask.getTaskId(),
                dailyTask.getTimesId(),
                dailyTask.getTitle(),
                dailyTask.getDescription(),
                dailyTask.getType(),
                dailyTask.getStatus(),
                dailyTask.getTaskDate(),
                dailyTask.getCompletedDate(),
                dailyTask.getTimeCustom()
        );
    }
}
