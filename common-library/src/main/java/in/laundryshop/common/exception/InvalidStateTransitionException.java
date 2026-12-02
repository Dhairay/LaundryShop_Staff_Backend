package in.laundryshop.common.exception;

import org.springframework.http.HttpStatus;

public class InvalidStateTransitionException extends BusinessException {
    public InvalidStateTransitionException(String currentState, String targetState) {
        super(String.format("Cannot transition order/task status from '%s' to '%s'", currentState, targetState),
                HttpStatus.CONFLICT, "INVALID_STATE_TRANSITION");
    }

    public InvalidStateTransitionException(String message) {
        super(message, HttpStatus.CONFLICT, "INVALID_STATE_TRANSITION");
    }
}
