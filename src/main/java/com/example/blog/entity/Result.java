package com.example.blog.entity;

public class Result {
    // 1. 属性
    private boolean success;
    private String message;
    private Object data;

    // 2. 无参构造方法 (方便用 new Result())
    public Result() {
    }

    // 3. 全参构造方法 (方便用 new Result(true, "成功", object))
    public Result(boolean success, String message, Object data) {
        this.success = success;
        this.message = message;
        this.data = data;
    }

    // ========== Getter 和 Setter 方法 ==========
    public boolean isSuccess() {
        return success;
    }

    public void setSuccess(boolean success) {
        this.success = success;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public Object getData() {
        return data;
    }

    public void setData(Object data) {
        this.data = data;
    }

    // ========== 你一直想要的静态方法 success() ==========
    public static Result success(String message, Object data) {
        Result result = new Result();
        result.setSuccess(true);
        result.setMessage(message);
        result.setData(data);
        return result;
    }
    public static Result error(String message) {
        Result result = new Result();
        result.setSuccess(false);
        result.setMessage(message);
        result.setData(null);
        return result;
    }
}