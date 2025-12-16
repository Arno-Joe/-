package com.example.guandan_review.dto;

import lombok.Data;

@Data
public class CommonResp<T> {
    /**
     * 响应码：200成功，500失败
     */
    private Integer code;

    /**
     * 响应消息
     */
    private String msg;

    /**
     * 响应数据
     */
    private T data;

    // 成功响应
    public static <T> CommonResp<T> success() {
        return success(null);
    }

    public static <T> CommonResp<T> success(T data) {
        CommonResp<T> resp = new CommonResp<>();
        resp.setCode(200);
        resp.setMsg("操作成功");
        resp.setData(data);
        return resp;
    }

    // 失败响应
    public static <T> CommonResp<T> fail(String msg) {
        return fail(msg, null);
    }

    public static <T> CommonResp<T> fail(String msg, T data) {
        CommonResp<T> resp = new CommonResp<>();
        resp.setCode(500);
        resp.setMsg(msg);
        resp.setData(data);
        return resp;
    }
}