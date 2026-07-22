package mydao.SpringPractice.system.exception;

import mydao.SpringPractice.system.common.ErrorCode;

import java.util.Map;

public class InvalidTaskScheduleException extends BaseException {
    public InvalidTaskScheduleException(Map<String, Object> data) {
        super(ErrorCode.INVALID_TASK_SCHEDULE, data);
    }
}
