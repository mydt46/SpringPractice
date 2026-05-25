package mydao.SpringPractice.system.exception;

import mydao.SpringPractice.system.common.ErrorCode;
import mydao.SpringPractice.system.dto.BaseException;

import java.util.Map;

public class UserNameNotFoundException extends BaseException {
    public UserNameNotFoundException(Map<String, Object> data) {
        super(ErrorCode.USER_NAME_NOT_FOUND, data);
    }
}
