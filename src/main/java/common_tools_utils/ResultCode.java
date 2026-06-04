package common_tools_utils;

public enum ResultCode {

        SUCCESS(200, "成功"),
        FAIL(500, "失败"),
        RATE_LIMIT(429, "请求过于频繁"),
        PARAM_ERROR(400, "参数错误"),
        NO_PERMISSION(403, "无权限");

        private final int code;
        private final String msg;

        ResultCode(int code, String msg) {
            this.code = code;
            this.msg = msg;
        }

        public int getCode() {
            return code;
        }

        public String getMsg() {
            return msg;
        }
}
