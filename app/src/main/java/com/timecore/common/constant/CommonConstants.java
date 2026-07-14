package com.timecore.common.constant;

public final class CommonConstants {

    private CommonConstants() {
    }

    public static final class StatusCode {
        public static final int SUCCESS = 0;
        public static final int BAD_REQUEST = 400;
        public static final int NOT_FOUND = 404;
        public static final int SERVER_ERROR = 500;

        private StatusCode() {
        }
    }
}
