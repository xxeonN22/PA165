package cz.fi.muni.pa165.finance.rest;

import cz.fi.muni.pa165.finance.api.dto.*;
import cz.fi.muni.pa165.finance.facade.BudgetFacade;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/budgets")
public class BudgetController {

    private final BudgetFacade budgetFacade;

    @Autowired
    public BudgetController(BudgetFacade budgetFacade) {
        this.budgetFacade = budgetFacade;
    }

    @GetMapping("/{teamId}")
    public ResponseEntity<BudgetDto> getBudget(@PathVariable UUID teamId) {
        BudgetDto budgetDto = budgetFacade.getBudget(teamId);
        return ResponseEntity.ok(budgetDto);
    }

    @PutMapping("/{teamId}/update")
    public ResponseEntity<BudgetDto> updateBudget(
            @PathVariable UUID teamId,
            @RequestBody @Validated UpdateBudgetDto updateBudgetDto) {

        BudgetDto updatedBudgetDto = budgetFacade.updateBudget(teamId, updateBudgetDto.getNewBudget());
        return ResponseEntity.ok(updatedBudgetDto);
    }

    @PostMapping("/{teamId}/funds/deduct")
    public ResponseEntity<Void> deductFunds(
            @PathVariable UUID teamId,
            @RequestBody @Validated DeductFundsDto deductFundsDto) {

        budgetFacade.deductFunds(teamId, deductFundsDto.getPlayerPrice());
        return ResponseEntity.ok().build();
    }

    @PostMapping("/{teamId}/funds/add")
    public ResponseEntity<Void> addFunds(
            @PathVariable UUID teamId,
            @RequestBody @Validated AddFundsDto addFundsDto) {

        budgetFacade.addFunds(teamId, addFundsDto.getSaleAmount());
        return ResponseEntity.ok().build();
    }

    @PostMapping("/funds/transfer")
    public ResponseEntity<Void> transferFunds(
            @RequestBody @Validated TransferFundsDto transferFundsDto) {

        budgetFacade.transferFunds(
                transferFundsDto.getFromBudgetId(),
                transferFundsDto.getToBudgetId(),
                transferFundsDto.getTransferAmount());

        return ResponseEntity.ok().build();
    }
}
