package mydao.SpringPractice.web;

import jakarta.validation.constraints.NotNull;
import mydao.SpringPractice.system.common.TaskStatus;

public record DailyTaskStatusRequest(@NotNull TaskStatus status) {
}
