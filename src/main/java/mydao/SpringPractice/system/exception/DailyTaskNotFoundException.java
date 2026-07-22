package mydao.SpringPractice.system.exception;

import mydao.SpringPractice.system.common.ErrorCode;

import java.util.Map;

public class DailyTaskNotFoundException extends BaseException {
    public DailyTaskNotFoundException(Map<String, Object> data) {
        super(ErrorCode.DAILY_TASK_NOT_FOUND, data);
    }
}
