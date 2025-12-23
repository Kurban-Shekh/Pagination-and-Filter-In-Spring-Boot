package com.kurban.StudentsManagement.dto;

public class APIResponse<T>{
    public int responseSize;
    public T response;

    public APIResponse(int responseSize, T response) {
        this.responseSize = responseSize;
        this.response = response;
    }
}
