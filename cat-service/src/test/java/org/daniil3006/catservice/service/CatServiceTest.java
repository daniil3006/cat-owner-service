package org.daniil3006.catservice.service;

import org.daniil3006.catservice.entity.Cat;
import org.daniil3006.catservice.exception.CatNotFoundException;
import org.daniil3006.catservice.mapper.CatCreateMapper;
import org.daniil3006.catservice.mapper.CatDtoMapper;
import org.daniil3006.catservice.repository.CatRepository;
import org.daniil3006.commonlib.dto.*;
import org.daniil3006.commonlib.enums.Breeds;
import org.daniil3006.commonlib.enums.Colors;
import org.daniil3006.commonlib.exception.PersonNotOwnerException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class CatServiceTest {

    private CatRepository catRepository;
    private CatDtoMapper catDtoMapper;
    private CatCreateMapper catCreateMapper;
    private CatService catService;

    @BeforeEach
    void setup() {
        catRepository = mock(CatRepository.class);
        catDtoMapper = mock(CatDtoMapper.class);
        catCreateMapper = mock(CatCreateMapper.class);
        catService = new CatService(catRepository, catDtoMapper, catCreateMapper);
    }

    @Test
    void findById() {
        Cat cat = new Cat("Tom", LocalDate.now(), Colors.BLACK, Breeds.BENGAL, 1L);
        cat.setId(1L);
        ResponseCatDto dto = new ResponseCatDto(1L, "Tom", LocalDate.now(), Colors.BLACK, Breeds.BENGAL, 1L);

        when(catRepository.findById(1L)).thenReturn(Optional.of(cat));
        when(catDtoMapper.map(cat)).thenReturn(dto);

        ResponseCatDto result = catService.findById(1L);

        assertEquals(1L, result.getId());
    }

    @Test
    void testFindById_catNotFoundException() {
        when(catRepository.findById(1L)).thenReturn(Optional.empty());
        assertThrows(CatNotFoundException.class, () -> catService.findById(1L));
    }

    @Test
    void findCatsByOwnerId() {
        Cat cat = new Cat("Tom", LocalDate.now(), Colors.BLACK, Breeds.BENGAL, 1L);
        when(catRepository.findCatsByOwnerId(1L)).thenReturn(List.of(cat));
        when(catDtoMapper.map(cat)).thenReturn(new ResponseCatDto(1L, "Tom", LocalDate.now(), Colors.BLACK, Breeds.BENGAL, 1L));

        List<ResponseCatDto> result = catService.findCatsByOwnerId(1L);
        assertEquals(1, result.size());
    }

    @Test
    void create() {
        RequestCatDto dto = new RequestCatDto(null, "Murka", LocalDate.now(), Colors.BLACK, Breeds.BENGAL);
        AuthenticatedRequest<RequestCatDto> request = new AuthenticatedRequest<>(dto, 10L, "USER");
        Cat cat = new Cat("Murka", dto.getBirthDate(), dto.getColor(), dto.getBreed(), 10L);
        Cat saved = new Cat(1L, "Murka", dto.getBirthDate(), dto.getColor(), dto.getBreed(), 10L, List.of());
        ResponseCatDto response = new ResponseCatDto(1L, "Murka", dto.getBirthDate(), dto.getColor(), dto.getBreed(), 10L);

        when(catCreateMapper.map(dto)).thenReturn(cat);
        when(catRepository.save(cat)).thenReturn(saved);
        when(catDtoMapper.map(saved)).thenReturn(response);

        ResponseCatDto result = catService.create(request);
        assertEquals(1L, result.getId());
    }

    @Test
    void update() {
        RequestCatDto dto = new RequestCatDto(1L, "Murka", LocalDate.now(), Colors.BLACK, Breeds.BENGAL);
        AuthenticatedRequest<RequestCatDto> request = new AuthenticatedRequest<>(dto, 10L, "USER");
        Cat existing = new Cat(1L, "Murka", dto.getBirthDate(), dto.getColor(), dto.getBreed(), 10L, List.of());
        ResponseCatDto updated = new ResponseCatDto(1L, "Murka", dto.getBirthDate(), dto.getColor(), dto.getBreed(), 10L);

        when(catRepository.findById(1L)).thenReturn(Optional.of(existing));
        when(catDtoMapper.map(existing)).thenReturn(updated);

        ResponseCatDto result = catService.update(request);

        assertEquals(1L, result.getId());
        verify(catRepository).save(existing);
    }

    @Test
    void update_personNotOwnerException() {
        RequestCatDto dto = new RequestCatDto(1L, "Murka", LocalDate.now(), Colors.BLACK, Breeds.BENGAL);
        AuthenticatedRequest<RequestCatDto> request = new AuthenticatedRequest<>(dto, 99L, "USER");
        Cat existing = new Cat(1L, "RealCat", LocalDate.now(), Colors.BLACK, Breeds.BENGAL, 5L, List.of());

        when(catRepository.findById(1L)).thenReturn(Optional.of(existing));

        assertThrows(PersonNotOwnerException.class, () -> catService.update(request));
    }

    @Test
    void delete() {
        Cat cat = new Cat(1L, "Misha", LocalDate.now(), Colors.BLACK, Breeds.BENGAL, 5L, List.of());
        AuthenticatedRequest<Long> request = new AuthenticatedRequest<>(1L, 5L, "USER");

        when(catRepository.findById(1L)).thenReturn(Optional.of(cat));

        catService.delete(request);

        verify(catRepository).delete(cat);
    }

    @Test
    void getFriends() {
        Cat friend = new Cat(2L, "Friend", LocalDate.now(), Colors.BLACK, Breeds.BENGAL, 5L, List.of());
        Cat main = new Cat(1L, "Main", LocalDate.now(), Colors.BLACK, Breeds.BENGAL, 5L, List.of(friend));

        when(catRepository.findById(1L)).thenReturn(Optional.of(main));
        when(catDtoMapper.map(friend)).thenReturn(new ResponseCatDto(2L, "Friend", LocalDate.now(), Colors.BLACK, Breeds.BENGAL, 5L));

        List<ResponseCatDto> result = catService.getFriends(1L);

        assertEquals(1, result.size());
    }

    @Test
    void makeFriends() {
        Cat cat = new Cat(1L, "A", LocalDate.now(), Colors.BLACK, Breeds.BENGAL, 5L, new ArrayList<>());
        Cat friend = new Cat(2L, "B", LocalDate.now(), Colors.BLACK, Breeds.BENGAL, 5L, new ArrayList<>());

        MakeFriendsDto dto = new MakeFriendsDto(1L, 2L);
        AuthenticatedRequest<MakeFriendsDto> request = new AuthenticatedRequest<>(dto, 5L, "USER");

        when(catRepository.findById(1L)).thenReturn(Optional.of(cat));
        when(catRepository.findById(2L)).thenReturn(Optional.of(friend));

        catService.makeFriends(request);

        verify(catRepository, times(2)).save(any());
        assertTrue(cat.getFriends().contains(friend));
        assertTrue(friend.getFriends().contains(cat));
    }
}
