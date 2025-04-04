package cz.fi.muni.pa165.team.service;

import cz.fi.muni.pa165.api.financeService.TransferFundsDto;
import jakarta.validation.Valid;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

/**
 * Feign client for communication with the Finance Service.
 * Provides an interface to perform financial operations such as fund transfers between team budgets.
 */
@FeignClient(name = "finance-service", url = "${finance.service.url}")
public interface FinanceServiceClient {

    /**
     * Initiates a transfer of funds between two team budgets.
     *
     * @param dto the transfer details including source team, target team, and amount
     */
    @PostMapping("/budgets/transfer")
    void transfer(@Valid @RequestBody TransferFundsDto dto);
}