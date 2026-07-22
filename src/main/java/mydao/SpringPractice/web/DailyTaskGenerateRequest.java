package mydao.SpringPractice.web;

import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;

public record DailyTaskGenerateRequest(
        @NotNull Long userId,
        LocalDate taskDate
) {
}
