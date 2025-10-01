package com.duong.LMS.auth.dto.response;

import com.duong.LMS.account.entity.AccountRole;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class AuthAccountResponse {
    private UUID id;
    private String email;
    private String fullName;
    private AccountRole role;
}
