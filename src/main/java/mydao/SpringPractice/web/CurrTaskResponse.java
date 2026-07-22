package mydao.SpringPractice.web;

import mydao.SpringPractice.system.common.TaskStatus;
import mydao.SpringPractice.system.common.TaskType;
import mydao.SpringPractice.system.entity.CurrTask;

import java.util.List;

public record CurrTaskResponse(
        Long taskId,
        String title,
        String description,
        Long userId,
        TaskType type,
        TaskStatus status,
        Integer countedTimes,
        Integer expectedTimes,
        List<CurrTimeResponse> currTimes
) {
    public static CurrTaskResponse from(CurrTask currTask) {
        return new CurrTaskResponse(
                currTask.getTaskId(),
                currTask.getTitle(),
                currTask.getDescription(),
                currTask.getUserId(),
                currTask.getType(),
                currTask.getStatus(),
                currTask.getCountedTimes(),
                currTask.getExpectedTimes(),
                currTask.getCurrTimes().stream().map(CurrTimeResponse::from).toList()
        );
    }
}
