package common_tools_utils.Exception;

public class BusinessException extends RuntimeException{
    //自定义异常的写法，首先是需要一个code作为标识

    private final int code;

    //两种有参构造，默认代码code
    public BusinessException(String message) {
        super(message);
        this.code = 500;
    }

    public BusinessException(int code, String message) {
        super(message);
        this.code = code;
    }

    public int getCode() {
        return code;
    }
}
