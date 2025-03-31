package cz.fi.muni.pa165.team.mappers;

import cz.fi.muni.pa165.api.financeService.TransactionDto;
import cz.fi.muni.pa165.data.model.Transaction;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring", uses = {
        PlayerMapper.class,
        TeamMapper.class
})
public interface TransactionMapper {

    TransactionDto toDto(Transaction transaction);

    Transaction toEntity(TransactionDto dto);
}
