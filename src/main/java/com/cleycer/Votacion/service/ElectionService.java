package com.cleycer.Votacion.service;

import com.cleycer.Votacion.dto.ElectionRequestDto;
import com.cleycer.Votacion.exception.BadRequestException;
import com.cleycer.Votacion.exception.ResourceNotFoundException;
import com.cleycer.Votacion.model.Election;
import com.cleycer.Votacion.model.Users;
import com.cleycer.Votacion.repository.ItfElectionRepository;
import com.cleycer.Votacion.repository.ItfUsersRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ElectionService implements ItfElectionService {

    private final ItfElectionRepository electionRepo;
    private final ItfUsersRepository usersRepo;

    public ElectionService(ItfElectionRepository electionRepo, ItfUsersRepository usersRepo) {
        this.electionRepo = electionRepo;
        this.usersRepo = usersRepo;
    }

    @Override
    public List<com.cleycer.Votacion.dto.ElectionResponseDto> getElections() {
        return electionRepo.findAll().stream().map(com.cleycer.Votacion.mapper.ElectionMapper::toDto)
                .collect(java.util.stream.Collectors.toList());
    }

    @Override
    public com.cleycer.Votacion.dto.ElectionResponseDto searchElectionDto(Long codElection) {
        Election election = electionRepo.findById(codElection)
                .orElseThrow(() -> new ResourceNotFoundException("Election not found: " + codElection));
        return com.cleycer.Votacion.mapper.ElectionMapper.toDto(election);
    }

    @Override
    public Election searchElection(Long codElection) {
        // Método de entidad: mantiene contrato null (no usado por WebController, pero conservador)
        return electionRepo.findById(codElection).orElse(null);
    }

    @Override
    public Election createElection(Election electionData) {
        // Método de entidad: mantiene contrato null
        if (electionData == null) {
            return null;
        }
        Long codUserCreate = electionData.getUserCreate();
        if (codUserCreate == null) {
            return null;
        }
        Users userCreateElection = usersRepo.findById(codUserCreate).orElse(null);
        if (userCreateElection == null) {
            return null;
        }
        electionData.setUserCreate(userCreateElection);
        boolean valido = this.validateDataElection(electionData);
        if (!valido) {
            return null;
        }
        return electionRepo.save(electionData);
    }

    @Override
    public com.cleycer.Votacion.dto.ElectionResponseDto createElection(ElectionRequestDto electionRequestDto) {
        if (electionRequestDto == null) {
            throw new BadRequestException("Request body is required");
        }
        if (electionRequestDto.getUserCreate() == null) {
            throw new BadRequestException("userCreate is required");
        }
        Users userCreateElection = usersRepo.findById(electionRequestDto.getUserCreate())
                .orElseThrow(() -> new BadRequestException(
                        "userCreate does not exist: " + electionRequestDto.getUserCreate()));

        Election election = new Election();
        election.setTitle(electionRequestDto.getTitle());
        election.setDescription(electionRequestDto.getDescription());
        election.setStartDate(electionRequestDto.getStartDate());
        election.setEndDate(electionRequestDto.getEndDate());
        election.setState(electionRequestDto.getState());
        election.setUserCreate(userCreateElection);

        validateDataElectionOrThrow(election);

        Election saved = electionRepo.save(election);
        return com.cleycer.Votacion.mapper.ElectionMapper.toDto(saved);
    }

    @Override
    public Election editElection(Long codElection, Election electionData) {
        // Método de entidad: mantiene contrato null
        Election electionExisting = searchElection(codElection);
        if (electionExisting == null) {
            return null;
        }
        boolean valido = this.validateDataElection(electionData);
        if (!valido) {
            return null;
        }
        electionExisting.setTitle(electionData.getTitle());
        electionExisting.setDescription(electionData.getDescription());
        electionExisting.setStartDate(electionData.getStartDate());
        electionExisting.setEndDate(electionData.getEndDate());
        electionExisting.setState(electionData.getState());
        electionExisting.setTimestamp(electionData.getTimestamp());
        return electionRepo.save(electionExisting);
    }

    @Override
    public com.cleycer.Votacion.dto.ElectionResponseDto editElection(Long codElection,
            ElectionRequestDto electionRequestDto) {
        if (electionRequestDto == null) {
            throw new BadRequestException("Request body is required");
        }
        Election electionExisting = electionRepo.findById(codElection)
                .orElseThrow(() -> new ResourceNotFoundException("Election not found: " + codElection));
        if (electionRequestDto.getUserCreate() == null) {
            throw new BadRequestException("userCreate is required");
        }
        Users userCreateElection = usersRepo.findById(electionRequestDto.getUserCreate())
                .orElseThrow(() -> new BadRequestException(
                        "userCreate does not exist: " + electionRequestDto.getUserCreate()));

        Election election = new Election();
        election.setTitle(electionRequestDto.getTitle());
        election.setDescription(electionRequestDto.getDescription());
        election.setStartDate(electionRequestDto.getStartDate());
        election.setEndDate(electionRequestDto.getEndDate());
        election.setState(electionRequestDto.getState());
        election.setUserCreate(userCreateElection);

        validateDataElectionOrThrow(election);

        electionExisting.setTitle(election.getTitle());
        electionExisting.setDescription(election.getDescription());
        electionExisting.setStartDate(election.getStartDate());
        electionExisting.setEndDate(election.getEndDate());
        electionExisting.setState(election.getState());
        electionExisting.setUserCreate(userCreateElection);

        Election saved = electionRepo.save(electionExisting);
        return com.cleycer.Votacion.mapper.ElectionMapper.toDto(saved);
    }

    @Override
    public boolean deleteElection(Long codElection) {
        Election electionExisting = electionRepo.findById(codElection)
                .orElseThrow(() -> new ResourceNotFoundException("Election not found: " + codElection));
        electionRepo.delete(electionExisting);
        return true;
    }

    public boolean validateDataElection(Election elecionData) {
        if (elecionData.getTitle() == null || elecionData.getTitle().isBlank()) {
            return false;
        }
        if (elecionData.getDescription() == null || elecionData.getDescription().isBlank()) {
            return false;
        }
        if (elecionData.getState() == null || elecionData.getState().isBlank()) {
            return false;
        }
        if (elecionData.getStartDate() == null) {
            return false;
        }
        if (elecionData.getEndDate() == null) {
            return false;
        }
        if (elecionData.getUserCreate() == null) {
            return false;
        }
        if (elecionData.getStartDate() != null && elecionData.getEndDate() != null
                && elecionData.getEndDate().isBefore(elecionData.getStartDate())) {
            return false;
        }
        return true;
    }

    private void validateDataElectionOrThrow(Election electionData) {
        if (electionData.getTitle() == null || electionData.getTitle().isBlank()) {
            throw new BadRequestException("title is required");
        }
        if (electionData.getDescription() == null || electionData.getDescription().isBlank()) {
            throw new BadRequestException("description is required");
        }
        if (electionData.getState() == null || electionData.getState().isBlank()) {
            throw new BadRequestException("state is required");
        }
        if (electionData.getStartDate() == null) {
            throw new BadRequestException("startDate is required");
        }
        if (electionData.getEndDate() == null) {
            throw new BadRequestException("endDate is required");
        }
        if (electionData.getUserCreate() == null) {
            throw new BadRequestException("userCreate is required");
        }
        if (electionData.getStartDate() != null && electionData.getEndDate() != null
                && electionData.getEndDate().isBefore(electionData.getStartDate())) {
            throw new BadRequestException("endDate must not be before startDate");
        }
    }
}
