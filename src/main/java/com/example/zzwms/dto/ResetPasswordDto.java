package com.example.zzwms.dto;

import lombok.Data;
import java.util.List;

@Data
public class ResetPasswordDto {
    private Long userId;
    private String newPassword;
}
