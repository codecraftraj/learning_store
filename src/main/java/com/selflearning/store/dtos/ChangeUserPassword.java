package com.selflearning.store.dtos;

import lombok.Data;

@Data
public class ChangeUserPassword {
    private String oldPassword;
    private String newPassword;
}
