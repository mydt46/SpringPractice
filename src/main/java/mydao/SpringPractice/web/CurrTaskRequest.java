package mydao.SpringPractice.web;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import mydao.SpringPractice.system.common.TaskStatus;
import mydao.SpringPractice.system.common.TaskType;

import java.util.List;

public record CurrTaskRequest(
        @NotBlank String title,
        String description,
        @NotNull Long userId,
        @NotNull TaskType type,
        TaskStatus status,
        Integer expectedTimes,
        @Valid List<CurrTimeRequest> currTimes
) {
}
