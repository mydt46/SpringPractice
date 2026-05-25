package mydao.SpringPractice.system.exception;

import mydao.SpringPractice.system.common.ErrorCode;
import mydao.SpringPractice.system.dto.BaseException;

import java.util.Map;

public class UserNameAlreadyExistException extends BaseException {

    public UserNameAlreadyExistException(Map<String, Object> data) {
        super(ErrorCode.USER_NAME_ALREADY_EXIST, data);
    }
}
