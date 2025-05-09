package cz.fi.muni.pa165.user.facade;

import cz.fi.muni.pa165.api.userService.ManagerResponseDto;
import cz.fi.muni.pa165.user.api.dto.ManagerCreateDto;
import cz.fi.muni.pa165.user.data.Manager;
import cz.fi.muni.pa165.user.mappers.ManagerMapper;
import cz.fi.muni.pa165.user.service.ManagerService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Slf4j
@Service
public class ManagerFacadeImpl implements ManagerFacade {

    private final ManagerService managerService;
    private final ManagerMapper mapper;

    @Autowired
    public ManagerFacadeImpl(ManagerService userService, ManagerMapper mapper) {
        this.managerService = userService;
        this.mapper = mapper;
    }

    @Override
    public ManagerResponseDto create(ManagerCreateDto dto) {
        log.info("[ManagerFacade] - Registering manager with email: {}", dto.getEmail());

        Manager manager = Manager.builder()
                .firstName(dto.getFirstName())
                .lastName(dto.getLastName())
                .email(dto.getEmail())
                .build();

        Manager saved = managerService.create(manager);

        ManagerResponseDto response = mapper.toDto(saved);
        log.debug("[UserFacade] - Successfully created manager with id: {}", response.getId());
        return response;
    }

    @Override
    public ManagerResponseDto getByEmail(String email) {
        log.info("[UserFacade] - Fetching manager by email: {}", email);

        Manager manager = managerService.findByEmail(email);
        if (manager == null) {
            log.warn("[UserFacade] - Manager with email {} not found", email);
            return null;
        }
        ManagerResponseDto response = mapper.toDto(manager);
        log.debug("[UserFacade] - Successfully fetched manager with email: {}", email);
        return response;
    }

    @Override
    public ManagerResponseDto getById(Long id) {
        log.info("[UserFacade] - Fetching manager by id: {}", id);
        return mapper.toDto(managerService.findById(id));
    }

    @Override
    public List<ManagerResponseDto> getAll() {
        log.info("[UserFacade] - Fetching all managers");
        List<Manager> managers = managerService.findAll();
        return managers.stream().map(mapper::toDto).toList();
    }
}