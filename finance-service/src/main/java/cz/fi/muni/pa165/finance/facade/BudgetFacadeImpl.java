package cz.fi.muni.pa165.finance.facade;

import cz.fi.muni.pa165.api.financeService.TransferFundsDto;
import cz.fi.muni.pa165.finance.api.dto.BudgetRequestDto;
import cz.fi.muni.pa165.finance.api.dto.BudgetResponseDto;
import cz.fi.muni.pa165.finance.api.dto.UpdateBudgetRequestDto;
import cz.fi.muni.pa165.finance.data.model.Budget;
import cz.fi.muni.pa165.finance.mappers.BudgetMapper;
import cz.fi.muni.pa165.finance.service.BudgetService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Slf4j
@Service
public class BudgetFacadeImpl implements BudgetFacade {

    private final BudgetService budgetService;
    private final BudgetMapper mapper;

    public BudgetFacadeImpl(BudgetService budgetService, BudgetMapper mapper) {
        this.budgetService = budgetService;
        this.mapper = mapper;
    }

    @Override
    public BudgetResponseDto create(BudgetRequestDto dto) {
        log.info("[BudgetFacade] - Creating new budget for team {}", dto.getTeamId());
        Budget created = budgetService.create(mapper.toEntity(dto));
        return mapper.toBudgetResponseDto(created);
    }

    @Override
    public BudgetResponseDto update(UUID id, UpdateBudgetRequestDto dto) {
        log.info("[BudgetFacade] - Updating budget with ID: {}", id);
        Budget updated = budgetService.update(id, mapper.toEntity(dto));
        return mapper.toBudgetResponseDto(updated);
    }

    @Override
    public BudgetResponseDto findById(UUID id) {
        log.info("[BudgetFacade] - Finding budget by ID: {}", id);
        return mapper.toBudgetResponseDto(budgetService.findById(id));
    }

    @Override
    public BudgetResponseDto findByTeamId(UUID teamId) {
        log.info("[BudgetFacade] - Finding budget for team ID: {}", teamId);
        return mapper.toBudgetResponseDto(budgetService.findByTeamId(teamId));
    }

    @Override
    public List<BudgetResponseDto> findAll() {
        log.info("[BudgetFacade] - Retrieving all budgets");
        return budgetService.findAll().stream()
                .map(mapper::toBudgetResponseDto)
                .toList();
    }

    @Override
    public void delete(UUID id) {
        log.info("[BudgetFacade] - Deleting budget with ID: {}", id);
        budgetService.delete(id);
    }

    @Override
    public BudgetResponseDto deduct(UUID teamId, UpdateBudgetRequestDto dto) {
        log.info("[BudgetFacade] - Deducting {} from team {}", dto.getAmount(), teamId);
        return mapper.toBudgetResponseDto(budgetService.deduct(teamId, dto));
    }

    @Override
    public BudgetResponseDto add(UUID teamId, UpdateBudgetRequestDto dto) {
        log.info("[BudgetFacade] - Adding {} to team {}", dto.getAmount(), teamId);
        return mapper.toBudgetResponseDto(budgetService.add(teamId, dto));
    }

    @Override
    public void transferFunds(TransferFundsDto dto) {
        log.info("[BudgetFacade] - Transferring {} from {} to {}", dto.getAmount(), dto.getFromTeamId(), dto.getToTeamId());
        budgetService.transferFunds(dto);
    }
}