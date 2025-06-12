package com.cherrysigma.practise.vo;

import java.util.Map;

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

    public static <T> ResultVO<T> fail(String message, Map<String, String> errors) {
        return new ResultVO<>(false, message, null);
    }

    public static <T> ResultVO<T> fail(String message, T data) {
        return new ResultVO<>(false, message, data);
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