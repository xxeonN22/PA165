package cz.fi.muni.pa165.team.mappers;

import cz.fi.muni.pa165.team.api.dto.TransactionDto;
import cz.fi.muni.pa165.team.data.model.Transaction;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring", uses = {
        PlayerMapper.class,
        TeamMapper.class
})
public interface TransactionMapper {

    TransactionDto toDto(Transaction transaction);

    Transaction toEntity(TransactionDto dto);
}
