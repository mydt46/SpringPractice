package mydao.SpringPractice.system.exception;

import mydao.SpringPractice.system.common.ErrorCode;
import mydao.SpringPractice.system.dto.BaseException;

import java.util.Map;

public class RoleNotFoundException extends BaseException {
    public RoleNotFoundException(Map<String, Object> data) {
        super(ErrorCode.Role_NOT_FOUND, data);
    }
}
