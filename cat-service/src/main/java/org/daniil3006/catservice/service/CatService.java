package org.daniil3006.catservice.service;

import lombok.RequiredArgsConstructor;
import org.daniil3006.catservice.repository.CatSpecification;
import org.daniil3006.commonlib.dto.*;
import org.daniil3006.catservice.entity.Cat;
import org.daniil3006.catservice.exception.CatNotFoundException;
import org.daniil3006.catservice.exception.CatsAlreadyFriendsException;
import org.daniil3006.catservice.mapper.CatCreateMapper;
import org.daniil3006.catservice.mapper.CatDtoMapper;
import org.daniil3006.catservice.repository.CatRepository;
import org.daniil3006.commonlib.exception.PersonNotOwnerException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Objects;

@Service
@RequiredArgsConstructor
public class CatService {

    private final CatRepository catRepository;
    private final CatDtoMapper catDtoMapper;
    private final CatCreateMapper catCreateMapper;

    public ResponseCatDto findById(Long id) {
        return catRepository.findById(id)
                .map(catDtoMapper::map)
                .orElseThrow(CatNotFoundException::new);
    }

    public List<ResponseCatDto> findCatsByOwnerId(Long id) {
        return catRepository.findCatsByOwnerId(id)
                .stream()
                .map(catDtoMapper::map)
                .toList();
    }

    public Page<ResponseCatDto> findAllByFilter(CatFilter catFilter, Pageable pageable) {
        return catRepository.findAll(CatSpecification.filter(catFilter), pageable)
                .map(catDtoMapper::map);
    }

    public ResponseCatDto create(AuthenticatedRequest<RequestCatDto> authenticatedRequest) {
        RequestCatDto requestCatDto = authenticatedRequest.payload();
        Cat cat = catCreateMapper.map(requestCatDto);
        cat.setOwnerId(authenticatedRequest.userId());
        Cat savedCat = catRepository.save(cat);
        return catDtoMapper.map(savedCat);
    }

    public ResponseCatDto update(AuthenticatedRequest<RequestCatDto> authenticatedRequest) {
        RequestCatDto catDto = authenticatedRequest.payload();
        Cat cat = catRepository.findById(catDto.getId())
                .orElseThrow(CatNotFoundException::new);
        if (!Objects.equals(cat.getOwnerId(), authenticatedRequest.userId()) && !Objects.equals(authenticatedRequest.role(), "ADMIN")) {
            throw new PersonNotOwnerException();
        }
        cat.setName(catDto.getName());
        cat.setBirthday(catDto.getBirthDate());
        cat.setColor(catDto.getColor());
        cat.setBreed(catDto.getBreed());
        catRepository.save(cat);
        return catDtoMapper.map(cat);
    }

    public void delete(AuthenticatedRequest<Long> authenticatedRequest) {
        Cat cat = catRepository.findById(authenticatedRequest.payload())
                .orElseThrow(CatNotFoundException::new);

        if (!Objects.equals(cat.getOwnerId(), authenticatedRequest.userId()) && !Objects.equals(authenticatedRequest.role(), "ADMIN")) {
            throw new PersonNotOwnerException();
        }

        catRepository.delete(cat);
    }

    @Transactional
    public List<ResponseCatDto> getFriends(Long id) {
        Cat cat = catRepository.findById(id)
                .orElseThrow(CatNotFoundException::new);
        return cat.getFriends()
                .stream()
                .map(catDtoMapper::map)
                .toList();
    }

    @Transactional
    public void makeFriends(AuthenticatedRequest<MakeFriendsDto> authenticatedRequest) {
        MakeFriendsDto makeFriendsDto = authenticatedRequest.payload();
        Cat cat = catRepository.findById(makeFriendsDto.getId())
                .orElseThrow(CatNotFoundException::new);
        Cat friend = catRepository.findById(makeFriendsDto.getFriendId())
                .orElseThrow(CatNotFoundException::new);

        if (!Objects.equals(cat.getOwnerId(), authenticatedRequest.userId())
                && !Objects.equals(friend.getOwnerId(), authenticatedRequest.userId())
                && !Objects.equals(authenticatedRequest.role(), "ADMIN")) {
            throw new PersonNotOwnerException();
        }

        if (cat.getFriends().contains(friend) || friend.getFriends().contains(cat)) {
            throw new CatsAlreadyFriendsException();
        }

        cat.getFriends().add(friend);
        friend.getFriends().add(cat);
        catRepository.save(cat);
        catRepository.save(friend);
    }
}