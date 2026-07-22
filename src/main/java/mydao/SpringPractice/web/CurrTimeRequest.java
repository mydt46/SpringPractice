package mydao.SpringPractice.web;

import mydao.SpringPractice.system.common.ActionType;
import mydao.SpringPractice.system.common.TaskStatus;

public record CurrTimeRequest(
        Integer expectedDay,
        TaskStatus status,
        ActionType actionType
) {
}
