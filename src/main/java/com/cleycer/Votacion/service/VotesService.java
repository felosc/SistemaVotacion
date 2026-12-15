package com.cleycer.Votacion.service;

import com.cleycer.Votacion.dto.VoteRequestDto;
import com.cleycer.Votacion.exception.BadRequestException;
import com.cleycer.Votacion.exception.BusinessException;
import com.cleycer.Votacion.exception.ResourceNotFoundException;
import com.cleycer.Votacion.model.Candidate;
import com.cleycer.Votacion.model.Election;
import com.cleycer.Votacion.model.Users;
import com.cleycer.Votacion.model.Votes;
import com.cleycer.Votacion.repository.ItfCandidateRepository;
import com.cleycer.Votacion.repository.ItfElectionRepository;
import com.cleycer.Votacion.repository.ItfUsersRepository;
import com.cleycer.Votacion.repository.ItfVotesRepository;

import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class VotesService implements ItfVotesService {

    private final ItfVotesRepository votesRepo;
    private final ItfUsersRepository usersRepo;
    private final ItfCandidateRepository candidateRepo;
    private final ItfElectionRepository electionRepo;

    public VotesService(ItfVotesRepository votesRepo, ItfUsersRepository usersRepo,
            ItfCandidateRepository candidateRepo, ItfElectionRepository electionRepo) {
        this.votesRepo = votesRepo;
        this.usersRepo = usersRepo;
        this.candidateRepo = candidateRepo;
        this.electionRepo = electionRepo;
    }

    @Override
    public List<com.cleycer.Votacion.dto.VoteResponseDto> getVotes() {
        return votesRepo.findAll().stream().map(com.cleycer.Votacion.mapper.VoteMapper::toDto)
                .collect(java.util.stream.Collectors.toList());
    }

    @Override
    public List<com.cleycer.Votacion.dto.VoteResponseDto> getVotesUser(Long codUser) {
        return votesRepo.findByUserVote_CodUser(codUser).stream().map(com.cleycer.Votacion.mapper.VoteMapper::toDto)
                .collect(java.util.stream.Collectors.toList());
    }

    @Override
    public List<com.cleycer.Votacion.dto.VoteResponseDto> getVotesCandidate(Long codCandidate) {
        List<Votes> allVotes = votesRepo.findAll();
        return allVotes.stream()
                .filter(vote -> vote.getCandidateVote() != null
                        && vote.getCandidateVote().getCodCandidate().equals(codCandidate))
                .map(com.cleycer.Votacion.mapper.VoteMapper::toDto)
                .collect(Collectors.toList());
    }

    @Override
    public com.cleycer.Votacion.dto.VoteResponseDto searchVoteDto(Long codVote) {
        Votes vote = votesRepo.findById(codVote)
                .orElseThrow(() -> new ResourceNotFoundException("Vote not found: " + codVote));
        return com.cleycer.Votacion.mapper.VoteMapper.toDto(vote);
    }

    @Override
    public Votes searchVote(Long codVote) {
        return votesRepo.findById(codVote)
                .orElseThrow(() -> new ResourceNotFoundException("Vote not found: " + codVote));
    }

    @Override
    public Votes createVote(Votes voteData) {
        if (voteData == null) {
            throw new BadRequestException("Request body is required");
        }

        Users userVoteRef = voteData.getUserVote();
        Candidate candidateVoteRef = voteData.getCandidateVote();

        if (userVoteRef == null || userVoteRef.getCodUser() == null || candidateVoteRef == null
                || candidateVoteRef.getCodCandidate() == null) {
            throw new BadRequestException("codUser and codCandidate are required");
        }

        Users verifyUser = usersRepo.findById(userVoteRef.getCodUser())
                .orElseThrow(() -> new BadRequestException(
                        "codUser does not exist: " + userVoteRef.getCodUser()));
        Candidate verifyCandidate = candidateRepo.findById(candidateVoteRef.getCodCandidate())
                .orElseThrow(() -> new BadRequestException(
                        "codCandidate does not exist: " + candidateVoteRef.getCodCandidate()));

        Election electionFromCandidate = verifyCandidate.getElectionCandidate();
        if (electionFromCandidate == null || electionFromCandidate.getCodElection() == null) {
            throw new BadRequestException("The candidate is not linked to an election");
        }

        Election verifyElection = electionRepo.findById(electionFromCandidate.getCodElection())
                .orElseThrow(() -> new BadRequestException(
                        "codElection does not exist: " + electionFromCandidate.getCodElection()));

        validateVoteOrThrow(verifyUser, verifyElection);

        voteData.setUserVote(verifyUser);
        voteData.setCandidateVote(verifyCandidate);
        voteData.setElectionVote(verifyElection);
        if (voteData.getTimestamp() == null) {
            voteData.setTimestamp(LocalDateTime.now());
        }
        return votesRepo.save(voteData);
    }

    @Override
    public com.cleycer.Votacion.dto.VoteResponseDto createVote(VoteRequestDto voteRequestDto) {
        if (voteRequestDto == null) {
            throw new BadRequestException("Request body is required");
        }
        if (voteRequestDto.getCodUser() == null || voteRequestDto.getCodCandidate() == null) {
            throw new BadRequestException("codUser and codCandidate are required");
        }

        Users verifyUser = usersRepo.findById(voteRequestDto.getCodUser())
                .orElseThrow(() -> new BadRequestException(
                        "codUser does not exist: " + voteRequestDto.getCodUser()));
        Candidate verifyCandidate = candidateRepo.findById(voteRequestDto.getCodCandidate())
                .orElseThrow(() -> new BadRequestException(
                        "codCandidate does not exist: " + voteRequestDto.getCodCandidate()));

        Election electionFromCandidate = verifyCandidate.getElectionCandidate();
        if (electionFromCandidate == null || electionFromCandidate.getCodElection() == null) {
            throw new BadRequestException("The candidate is not linked to an election");
        }

        Election verifyElection = electionRepo.findById(electionFromCandidate.getCodElection())
                .orElseThrow(() -> new BadRequestException(
                        "codElection does not exist: " + electionFromCandidate.getCodElection()));

        validateVoteOrThrow(verifyUser, verifyElection);

        Votes vote = new Votes();
        vote.setUserVote(verifyUser);
        vote.setCandidateVote(verifyCandidate);
        vote.setElectionVote(verifyElection);
        vote.setTimestamp(LocalDateTime.now());

        Votes saved = votesRepo.save(vote);
        return com.cleycer.Votacion.mapper.VoteMapper.toDto(saved);
    }

    @Override
    public Votes editVote(Long codVote, Votes voteData) {
        // Los votos no son editables por diseño del sistema
        throw new BusinessException("Votes cannot be edited");
    }

    @Override
    public boolean deleteVote(Long codVote) {
        Votes voteExisting = votesRepo.findById(codVote)
                .orElseThrow(() -> new ResourceNotFoundException("Vote not found: " + codVote));
        votesRepo.delete(voteExisting);
        return true;
    }

    /**
     * Reglas de negocio comunes a los dos createVote (entidad y DTO).
     */
    private void validateVoteOrThrow(Users user, Election election) {
        if (votesRepo.existsByUserVote_CodUserAndElectionVote_CodElection(
                user.getCodUser(), election.getCodElection())) {
            throw new BusinessException("The user has already voted in this election");
        }

        if (isClosedState(election.getState())) {
            throw new BusinessException("The election is not open (state: " + election.getState() + ")");
        }

        LocalDate now = LocalDate.now();
        if (election.getStartDate() != null && now.isBefore(election.getStartDate())) {
            throw new BusinessException("The election has not started yet");
        }
        if (election.getEndDate() != null && now.isAfter(election.getEndDate())) {
            throw new BusinessException("The election has already ended");
        }
    }

    private boolean isClosedState(String state) {
        if (state == null) {
            return false;
        }
        return "FINALIZE".equalsIgnoreCase(state)
                || "CANCELLED".equalsIgnoreCase(state)
                || "FINALIZADA".equalsIgnoreCase(state)
                || "CANCELADA".equalsIgnoreCase(state);
    }
}
