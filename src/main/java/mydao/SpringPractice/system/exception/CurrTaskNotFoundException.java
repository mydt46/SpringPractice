package mydao.SpringPractice.system.exception;

import mydao.SpringPractice.system.common.ErrorCode;

import java.util.Map;

public class CurrTaskNotFoundException extends BaseException {
    public CurrTaskNotFoundException(Map<String, Object> data) {
        super(ErrorCode.CURR_TASK_NOT_FOUND, data);
    }
}
