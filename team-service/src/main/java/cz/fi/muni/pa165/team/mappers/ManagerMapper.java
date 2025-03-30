package cz.fi.muni.pa165.team.mappers;

import cz.fi.muni.pa165.team.api.dto.ManagerDto;
import cz.fi.muni.pa165.team.data.model.Manager;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring", uses = {TeamSimpleResponseMapper.class})
public interface ManagerMapper {

    ManagerDto toDto(Manager user);
}
