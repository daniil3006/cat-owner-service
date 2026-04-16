package org.daniil3006.ownerservice.service;

import org.daniil3006.commonlib.dto.AuthenticatedRequest;
import org.daniil3006.commonlib.dto.OwnerCreateUpdateDto;
import org.daniil3006.commonlib.dto.OwnerDto;
import org.daniil3006.commonlib.exception.PersonNotOwnerException;
import org.daniil3006.ownerservice.entity.Owner;
import org.daniil3006.ownerservice.exception.OwnerNotFoundException;
import org.daniil3006.ownerservice.mapper.OwnerCreateMapper;
import org.daniil3006.ownerservice.mapper.OwnerDtoMapper;
import org.daniil3006.ownerservice.repository.OwnerRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class OwnerServiceTest {

    private OwnerRepository ownerRepository;
    private OwnerDtoMapper ownerDtoMapper;
    private OwnerCreateMapper ownerCreateMapper;
    private OwnerService ownerService;

    @BeforeEach
    void setup() {
        ownerRepository = mock(OwnerRepository.class);
        ownerDtoMapper = mock(OwnerDtoMapper.class);
        ownerCreateMapper = mock(OwnerCreateMapper.class);
        ownerService = new OwnerService(ownerRepository, ownerDtoMapper, ownerCreateMapper);
    }

    @Test
    void getById() {
        Owner owner = new Owner(1L, "Ivan", LocalDate.of(1990, 1, 1));
        OwnerDto ownerDto = new OwnerDto(1L, "Ivan", LocalDate.of(1990, 1, 1));
        when(ownerRepository.findById(1L)).thenReturn(Optional.of(owner));
        when(ownerDtoMapper.map(owner)).thenReturn(ownerDto);

        OwnerDto result = ownerService.getById(1L);

        assertEquals("Ivan", result.getName());
        verify(ownerRepository).findById(1L);
    }

    @Test
    void getById_ownerNotFoundException() {
        when(ownerRepository.findById(1L)).thenReturn(Optional.empty());
        assertThrows(OwnerNotFoundException.class, () -> ownerService.getById(1L));
    }

    @Test
    void findAll() {
        List<Owner> owners = List.of(new Owner(1L, "Ivan", LocalDate.now()));
        List<OwnerDto> dtos = List.of(new OwnerDto(1L, "Ivan", LocalDate.now()));

        when(ownerRepository.findAll()).thenReturn(owners);
        when(ownerDtoMapper.map(any())).thenReturn(dtos.get(0));

        List<OwnerDto> result = ownerService.findAll();

        assertEquals(1, result.size());
        verify(ownerRepository).findAll();
    }

    @Test
    void create() {
        OwnerCreateUpdateDto dto = new OwnerCreateUpdateDto(null, "Anna", LocalDate.of(1995, 5, 10));
        Owner owner = new Owner(2L, "Anna", LocalDate.of(1995, 5, 10));
        OwnerDto resultDto = new OwnerDto(2L, "Anna", LocalDate.of(1995, 5, 10));

        when(ownerCreateMapper.map(dto)).thenReturn(owner);
        when(ownerRepository.save(owner)).thenReturn(owner);
        when(ownerDtoMapper.map(owner)).thenReturn(resultDto);

        OwnerDto result = ownerService.create(dto);

        assertEquals("Anna", result.getName());
        verify(ownerRepository).save(owner);
    }

    @Test
    void update() {
        OwnerCreateUpdateDto payload = new OwnerCreateUpdateDto(1L, "Petya", LocalDate.of(1988, 3, 15));
        AuthenticatedRequest<OwnerCreateUpdateDto> request = new AuthenticatedRequest<>(payload, 1L, "USER");
        Owner existing = new Owner(1L, "Ivan", LocalDate.of(1990, 1, 1));
        OwnerDto resultDto = new OwnerDto(1L, "Petya", LocalDate.of(1988, 3, 15));

        when(ownerRepository.findById(1L)).thenReturn(Optional.of(existing));
        when(ownerDtoMapper.map(existing)).thenReturn(resultDto);

        OwnerDto updated = ownerService.update(request);

        assertEquals("Petya", updated.getName());
        verify(ownerRepository).save(existing);
    }

    @Test
    void update_personNotOwnerException() {
        OwnerCreateUpdateDto payload = new OwnerCreateUpdateDto(1L, "Name", LocalDate.now());
        AuthenticatedRequest<OwnerCreateUpdateDto> request = new AuthenticatedRequest<>(payload, 2L, "USER");
        Owner existing = new Owner(1L, "Old", LocalDate.now());

        when(ownerRepository.findById(1L)).thenReturn(Optional.of(existing));

        assertThrows(PersonNotOwnerException.class, () -> ownerService.update(request));
    }

    @Test
    void delete() {
        Owner owner = new Owner(1L, "ToDelete", LocalDate.now());
        AuthenticatedRequest<Long> request = new AuthenticatedRequest<>(1L, 1L, "USER");

        when(ownerRepository.findById(1L)).thenReturn(Optional.of(owner));

        ownerService.delete(request);

        verify(ownerRepository).delete(owner);
    }
}
