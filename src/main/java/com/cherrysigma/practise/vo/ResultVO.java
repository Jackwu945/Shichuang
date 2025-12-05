package src.main.java.com.cherrysigma.practise.vo;

public class ResultVO<T> {
    private Boolean success;
    private String message;
    private T data;

    public ResultVO(Boolean success, String message, T data) {
        this.success = success;
        this.message = message;
        this.data = data;
    }

    public static <T> ResultVO<T> success(T data) {
        return new ResultVO<>(true, "操作成功", data);
    }

    public static <T> ResultVO<T> fail(String message) {
        return new ResultVO<>(false, message, null);
    }

    // Getters and setters
    public Boolean getSuccess() {
        return success;
    }

    public void setSuccess(Boolean success) {
        this.success = success;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public T getData() {
        return data;
    }

    public void setData(T data) {
        this.data = data;
    }
}