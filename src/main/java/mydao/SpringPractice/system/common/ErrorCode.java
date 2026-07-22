package mydao.SpringPractice.system.common;

import lombok.Getter;
import org.springframework.http.HttpStatus;

@Getter
public enum ErrorCode {
    USER_NAME_ALREADY_EXIST(1001, HttpStatus.BAD_REQUEST, "Username already exists"),
    Role_NOT_FOUND(1002, HttpStatus.NOT_FOUND, "Role not found"),
    USER_NAME_NOT_FOUND(1002, HttpStatus.NOT_FOUND, "User not found"),
    VERIFY_JWT_FAILED(1003, HttpStatus.UNAUTHORIZED, "Token verification failed"),
    METHOD_ARGUMENT_NOT_VALID(1003, HttpStatus.BAD_REQUEST, "Method parameter verification failed"),
    CURR_TASK_NOT_FOUND(2001, HttpStatus.NOT_FOUND, "Current task not found"),
    DAILY_TASK_NOT_FOUND(2002, HttpStatus.NOT_FOUND, "Daily task not found"),
    INVALID_TASK_SCHEDULE(2003, HttpStatus.BAD_REQUEST, "Invalid task schedule");
    private final int code;

    private final HttpStatus status;

    private final String message;

    ErrorCode(int code, HttpStatus status, String message) {
        this.code = code;
        this.status = status;
        this.message = message;
    }
}
