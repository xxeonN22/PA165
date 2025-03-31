package cz.fi.muni.pa165.player.mappers;

import cz.fi.muni.pa165.api.teamService.ManagerDto;
import cz.fi.muni.pa165.player.data.model.Manager;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring", uses = {TeamSimpleResponseMapper.class})
public interface ManagerMapper {

    ManagerDto toDto(Manager user);
}