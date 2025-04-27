package cz.fi.muni.pa165.finance.rest;

import cz.fi.muni.pa165.api.commonDto.ApiResponseDto;
import cz.fi.muni.pa165.api.financeService.BudgetRequestDto;
import cz.fi.muni.pa165.api.financeService.BudgetResponseDto;
import cz.fi.muni.pa165.api.financeService.UpdateBudgetRequestDto;
import cz.fi.muni.pa165.exceptions.ConflictException;
import cz.fi.muni.pa165.exceptions.ResourceNotFoundException;
import cz.fi.muni.pa165.finance.facade.BudgetFacade;
import cz.fi.muni.pa165.finance.util.BudgetTestDataFactory;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class BudgetControllerTest {

    @Mock
    private BudgetFacade budgetFacade;

    @InjectMocks
    private BudgetController budgetController;

    private final Long budgetId = BudgetTestDataFactory.DEFAULT_BUDGET_ID;

    @Test
    void create_validRequest_returnsCreatedBudget() {
        BudgetRequestDto request = BudgetTestDataFactory.createBudgetRequestDto();
        BudgetResponseDto expected = BudgetTestDataFactory.createBudgetResponseDto();

        when(budgetFacade.create(request)).thenReturn(expected);

        ResponseEntity<ApiResponseDto<BudgetResponseDto>> response = budgetController.create(request);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().getData()).isEqualTo(expected);

        verify(budgetFacade, times(1)).create(request);
    }

    @Test
    void create_duplicateBudget_throwsConflictException() {
        BudgetRequestDto request = BudgetTestDataFactory.createBudgetRequestDto();

        when(budgetFacade.create(request))
                .thenThrow(new ConflictException("Budget already exists for this team"));

        assertThatThrownBy(() -> budgetController.create(request))
                .isInstanceOf(ConflictException.class)
                .hasMessageContaining("Budget already exists");

        verify(budgetFacade).create(request);
    }

    @Test
    void update_validRequest_returnsUpdatedBudget() {
        UpdateBudgetRequestDto request = BudgetTestDataFactory.createUpdateBudgetRequestDto();
        BudgetResponseDto updated = BudgetTestDataFactory.createBudgetResponseDto();

        when(budgetFacade.update(budgetId, request)).thenReturn(updated);

        ResponseEntity<ApiResponseDto<BudgetResponseDto>> response = budgetController.update(budgetId, request);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().getData()).isEqualTo(updated);

        verify(budgetFacade).update(budgetId, request);
    }

    @Test
    void update_nonExistingBudget_throwsResourceNotFoundException() {
        UpdateBudgetRequestDto request = BudgetTestDataFactory.createUpdateBudgetRequestDto();

        when(budgetFacade.update(budgetId, request))
                .thenThrow(new ResourceNotFoundException("Budget not found"));

        assertThatThrownBy(() -> budgetController.update(budgetId, request))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("Budget not found");

        verify(budgetFacade).update(budgetId, request);
    }

    @Test
    void delete_existingBudget_success() {
        doNothing().when(budgetFacade).delete(budgetId);

        ResponseEntity<Void> response = budgetController.delete(budgetId);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NO_CONTENT);
        assertThat(response.getBody()).isNull();

        verify(budgetFacade).delete(budgetId);
    }

    @Test
    void delete_nonExistingBudget_throwsResourceNotFoundException() {
        doThrow(new ResourceNotFoundException("Budget not found")).when(budgetFacade).delete(budgetId);

        assertThatThrownBy(() -> budgetController.delete(budgetId))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("Budget not found");

        verify(budgetFacade).delete(budgetId);
    }

    @Test
    void getById_existingBudget_returnsBudget() {
        BudgetResponseDto expected = BudgetTestDataFactory.createBudgetResponseDto();

        when(budgetFacade.findById(budgetId)).thenReturn(expected);

        ResponseEntity<ApiResponseDto<BudgetResponseDto>> response = budgetController.getById(budgetId);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().getData()).isEqualTo(expected);

        verify(budgetFacade).findById(budgetId);
    }

    @Test
    void getByTeamId_existingBudget_returnsBudget() {
        Long teamId = BudgetTestDataFactory.DEFAULT_TEAM_ID;
        BudgetResponseDto expected = BudgetTestDataFactory.createBudgetResponseDto();

        when(budgetFacade.findByTeamId(teamId)).thenReturn(expected);

        ResponseEntity<ApiResponseDto<BudgetResponseDto>> response = budgetController.getByTeamId(teamId);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().getData()).isEqualTo(expected);

        verify(budgetFacade).findByTeamId(teamId);
    }

    @Test
    void getById_nonExistingBudget_throwsResourceNotFoundException() {
        when(budgetFacade.findById(budgetId))
                .thenThrow(new ResourceNotFoundException("Budget not found"));

        assertThatThrownBy(() -> budgetController.getById(budgetId))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("Budget not found");

        verify(budgetFacade).findById(budgetId);
    }

    @Test
    void getByTeamId_nonExistingBudget_throwsResourceNotFoundException() {
        Long teamId = BudgetTestDataFactory.DEFAULT_TEAM_ID;

        when(budgetFacade.findByTeamId(teamId))
                .thenThrow(new ResourceNotFoundException("Budget for team not found"));

        assertThatThrownBy(() -> budgetController.getByTeamId(teamId))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("Budget for team not found");

        verify(budgetFacade).findByTeamId(teamId);
    }
}