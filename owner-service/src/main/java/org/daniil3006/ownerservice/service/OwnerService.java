package org.daniil3006.ownerservice.service;

import lombok.RequiredArgsConstructor;
import org.daniil3006.commonlib.dto.AuthenticatedRequest;
import org.daniil3006.commonlib.dto.OwnerCreateUpdateDto;
import org.daniil3006.commonlib.dto.OwnerDto;
import org.daniil3006.commonlib.exception.PersonNotOwnerException;
import org.daniil3006.ownerservice.entity.Owner;
import org.daniil3006.ownerservice.exception.OwnerNotFoundException;
import org.daniil3006.ownerservice.mapper.OwnerCreateMapper;
import org.daniil3006.ownerservice.mapper.OwnerDtoMapper;
import org.daniil3006.ownerservice.repository.OwnerRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class OwnerService {

    private final OwnerRepository ownerRepository;
    private final OwnerDtoMapper ownerDtoMapper;
    private final OwnerCreateMapper ownerCreateMapper;

    public OwnerDto getById(Long id) {
        return ownerRepository.findById(id)
                .map(ownerDtoMapper::map)
                .orElseThrow(OwnerNotFoundException::new);
    }

    public List<OwnerDto> findAll() {
        return ownerRepository.findAll().stream()
                .map(ownerDtoMapper::map)
                .toList();
    }

    public OwnerDto create(OwnerCreateUpdateDto ownerCreateUpdateDto) {
        return Optional.of(ownerCreateUpdateDto)
                .map(ownerCreateMapper::map)
                .map(ownerRepository::save)
                .map(ownerDtoMapper::map)
                .orElseThrow();
    }

    public OwnerDto update(AuthenticatedRequest<OwnerCreateUpdateDto> authenticatedRequest) {
        OwnerCreateUpdateDto ownerDto = authenticatedRequest.payload();
        Owner owner = ownerRepository.findById(ownerDto.getId())
                .orElseThrow(OwnerNotFoundException::new);

        if (!Objects.equals(owner.getId(), authenticatedRequest.userId()) && !Objects.equals("ADMIN", authenticatedRequest.role())) {
            throw new PersonNotOwnerException();
        }

        owner.setName(ownerDto.getName());
        owner.setBirthday(ownerDto.getBirthDate());
        ownerRepository.save(owner);
        return ownerDtoMapper.map(owner);
    }

    public void delete(AuthenticatedRequest<Long> authenticatedRequest) {
        Owner owner = ownerRepository.findById(authenticatedRequest.payload())
                .orElseThrow(OwnerNotFoundException::new);

        if (!Objects.equals(owner.getId(), authenticatedRequest.userId()) && !Objects.equals("ADMIN", authenticatedRequest.role())) {
            throw new PersonNotOwnerException();
        }

        ownerRepository.delete(owner);
    }
}
