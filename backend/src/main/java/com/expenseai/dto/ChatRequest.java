package com.expenseai.dto;

import lombok.Data;

import javax.validation.constraints.NotBlank;

@Data
public class ChatRequest {

    @NotBlank(message = "Message is required")
    private String message;
}
