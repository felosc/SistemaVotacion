package com.cleycer.Votacion.service;

import com.cleycer.Votacion.dto.CandidateRequestDto;
import com.cleycer.Votacion.exception.BadRequestException;
import com.cleycer.Votacion.exception.ResourceNotFoundException;
import com.cleycer.Votacion.model.Candidate;
import com.cleycer.Votacion.model.Election;
import com.cleycer.Votacion.repository.ItfCandidateRepository;
import com.cleycer.Votacion.repository.ItfElectionRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CandidateService implements ItfCandidateService {

    private final ItfCandidateRepository candidateRepo;
    private final ItfElectionRepository electionRepo;

    public CandidateService(ItfCandidateRepository candidateRepo, ItfElectionRepository electionRepo) {
        this.candidateRepo = candidateRepo;
        this.electionRepo = electionRepo;
    }

    @Override
    public List<com.cleycer.Votacion.dto.CandidateResponseDto> getCandidates() {
        return candidateRepo.findAll().stream().map(com.cleycer.Votacion.mapper.CandidateMapper::toDto)
                .collect(java.util.stream.Collectors.toList());
    }

    @Override
    public com.cleycer.Votacion.dto.CandidateResponseDto searchCandidateDto(Long codCandidate) {
        Candidate candidate = candidateRepo.findById(codCandidate)
                .orElseThrow(() -> new ResourceNotFoundException("Candidate not found: " + codCandidate));
        return com.cleycer.Votacion.mapper.CandidateMapper.toDto(candidate);
    }

    @Override
    public Candidate searchCandidate(Long codCandidate) {
        // Método de entidad: mantiene contrato null
        return candidateRepo.findById(codCandidate).orElse(null);
    }

    @Override
    public Candidate createCandidate(Candidate candidateData) {
        // Método de entidad: mantiene contrato null
        if (candidateData == null) {
            return null;
        }
        Election electionCandidateRef = candidateData.getElectionCandidate();
        if (electionCandidateRef == null || electionCandidateRef.getCodElection() == null) {
            return null;
        }
        Election election = electionRepo.findById(electionCandidateRef.getCodElection()).orElse(null);
        if (election == null) {
            return null;
        }
        candidateData.setElectionCandidate(election);
        if (!this.validateDataCandidate(candidateData)) {
            return null;
        }
        return candidateRepo.save(candidateData);
    }

    @Override
    public Candidate editCandidate(Long codCandidate, Candidate candidateData) {
        // Método de entidad: mantiene contrato null
        Candidate candidateExisting = searchCandidate(codCandidate);
        if (candidateExisting == null) {
            return null;
        }
        if (!this.validateDataCandidate(candidateData)) {
            return null;
        }
        candidateExisting.setName(candidateData.getName());
        candidateExisting.setImgUrl(candidateData.getImgUrl());
        candidateExisting.setDescription(candidateData.getDescription());
        candidateExisting.setOrderTicket(candidateData.getOrderTicket());
        return candidateRepo.save(candidateExisting);
    }

    @Override
    public com.cleycer.Votacion.dto.CandidateResponseDto createCandidate(
            CandidateRequestDto candidateRequestDto) {
        if (candidateRequestDto == null) {
            throw new BadRequestException("Request body is required");
        }
        if (candidateRequestDto.getCodElection() == null) {
            throw new BadRequestException("codElection is required");
        }
        Election election = electionRepo.findById(candidateRequestDto.getCodElection())
                .orElseThrow(() -> new BadRequestException(
                        "codElection does not exist: " + candidateRequestDto.getCodElection()));

        Candidate candidate = new Candidate();
        candidate.setName(candidateRequestDto.getName());
        candidate.setDescription(candidateRequestDto.getDescription());
        candidate.setOrderTicket(candidateRequestDto.getOrderTicket());
        candidate.setImgUrl(candidateRequestDto.getImgUrl());
        candidate.setElectionCandidate(election);

        validateDataCandidateOrThrow(candidate);

        Candidate saved = candidateRepo.save(candidate);
        return com.cleycer.Votacion.mapper.CandidateMapper.toDto(saved);
    }

    @Override
    public com.cleycer.Votacion.dto.CandidateResponseDto editCandidate(Long codCandidate,
            CandidateRequestDto candidateRequestDto) {
        if (candidateRequestDto == null) {
            throw new BadRequestException("Request body is required");
        }
        Candidate candidateExisting = candidateRepo.findById(codCandidate)
                .orElseThrow(() -> new ResourceNotFoundException("Candidate not found: " + codCandidate));
        if (candidateRequestDto.getCodElection() == null) {
            throw new BadRequestException("codElection is required");
        }
        Election election = electionRepo.findById(candidateRequestDto.getCodElection())
                .orElseThrow(() -> new BadRequestException(
                        "codElection does not exist: " + candidateRequestDto.getCodElection()));

        Candidate candidate = new Candidate();
        candidate.setName(candidateRequestDto.getName());
        candidate.setDescription(candidateRequestDto.getDescription());
        candidate.setOrderTicket(candidateRequestDto.getOrderTicket());
        candidate.setImgUrl(candidateRequestDto.getImgUrl());
        candidate.setElectionCandidate(election);

        validateDataCandidateOrThrow(candidate);

        candidateExisting.setName(candidate.getName());
        candidateExisting.setImgUrl(candidate.getImgUrl());
        candidateExisting.setDescription(candidate.getDescription());
        candidateExisting.setOrderTicket(candidate.getOrderTicket());
        candidateExisting.setElectionCandidate(election);

        Candidate saved = candidateRepo.save(candidateExisting);
        return com.cleycer.Votacion.mapper.CandidateMapper.toDto(saved);
    }

    @Override
    public boolean deleteCandidate(Long codCandidate) {
        Candidate candidateExisting = candidateRepo.findById(codCandidate)
                .orElseThrow(() -> new ResourceNotFoundException("Candidate not found: " + codCandidate));
        candidateRepo.delete(candidateExisting);
        return true;
    }

    public boolean validateDataCandidate(Candidate candidateData) {
        if (candidateData.getName() == null || candidateData.getName().isBlank()) {
            return false;
        }
        if (candidateData.getDescription() == null || candidateData.getDescription().isBlank()) {
            return false;
        }
        if (candidateData.getImgUrl() == null || candidateData.getImgUrl().isBlank()) {
            return false;
        }
        if (candidateData.getOrderTicket() == null || candidateData.getOrderTicket() <= 0) {
            return false;
        }
        if (candidateData.getElectionCandidate() == null
                || candidateData.getElectionCandidate().getCodElection() == null) {
            return false;
        }
        return true;
    }

    private void validateDataCandidateOrThrow(Candidate candidateData) {
        if (candidateData.getName() == null || candidateData.getName().isBlank()) {
            throw new BadRequestException("name is required");
        }
        if (candidateData.getDescription() == null || candidateData.getDescription().isBlank()) {
            throw new BadRequestException("description is required");
        }
        if (candidateData.getImgUrl() == null || candidateData.getImgUrl().isBlank()) {
            throw new BadRequestException("imgUrl is required");
        }
        if (candidateData.getOrderTicket() == null || candidateData.getOrderTicket() <= 0) {
            throw new BadRequestException("orderTicket must be greater than 0");
        }
        if (candidateData.getElectionCandidate() == null
                || candidateData.getElectionCandidate().getCodElection() == null) {
            throw new BadRequestException("codElection is required");
        }
    }
}
