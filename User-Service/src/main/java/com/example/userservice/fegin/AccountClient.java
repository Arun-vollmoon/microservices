package com.example.userservice.fegin;

import com.example.userservice.dto.AccountDTO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient("ACCOUNT-SERVICE")
public interface AccountClient {
    @GetMapping("accounts/{accountId}")
    AccountDTO getById(@PathVariable Long accountId);
}
