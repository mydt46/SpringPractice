package mydao.SpringPractice.web;

import mydao.SpringPractice.system.common.ActionType;
import mydao.SpringPractice.system.common.TaskStatus;
import mydao.SpringPractice.system.entity.CurrTime;

public record CurrTimeResponse(
        Long timesId,
        Integer expectedDay,
        TaskStatus status,
        ActionType actionType
) {
    public static CurrTimeResponse from(CurrTime currTime) {
        return new CurrTimeResponse(
                currTime.getTimesId(),
                currTime.getExpectedDay(),
                currTime.getStatus(),
                currTime.getActionType()
        );
    }
}
