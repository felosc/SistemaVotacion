package com.cleycer.Votacion.service;

import com.cleycer.Votacion.dto.VoteRequestDto;
import com.cleycer.Votacion.exception.BadRequestException;
import com.cleycer.Votacion.exception.BusinessException;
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
        Votes vote = votesRepo.findById(codVote).orElse(null);
        return com.cleycer.Votacion.mapper.VoteMapper.toDto(vote);
    }

    @Override
    public Votes searchVote(Long codVote) {
        return votesRepo.findById(codVote).orElse(null);
    }

    @Override
    public Votes createVote(Votes voteData) {
        if (voteData == null) {
            return null;
        }

        Users userVoteRef = voteData.getUserVote();
        Candidate candidateVoteRef = voteData.getCandidateVote();

        if (userVoteRef == null || userVoteRef.getCodUser() == null || candidateVoteRef == null
                || candidateVoteRef.getCodCandidate() == null) {
            return null;
        }

        Users verifyUser = usersRepo.findById(userVoteRef.getCodUser()).orElse(null);
        Candidate verifyCandidate = candidateRepo.findById(candidateVoteRef.getCodCandidate()).orElse(null);

        if (verifyUser == null || verifyCandidate == null) {
            return null;
        }

        Long electionFromCandidate = verifyCandidate.getElectionCandidate().getCodElection();
        if (electionFromCandidate == null || electionFromCandidate == null) {
            return null;
        }

        Election verifyElection = electionRepo.findById(electionFromCandidate).orElse(null);
        if (verifyElection == null) {
            return null;
        }

        if (votesRepo.existsByUserVote_CodUserAndElectionVote_CodElection(verifyUser.getCodUser(),
                verifyElection.getCodElection())) {
            return null;
        }

        String state = verifyElection.getState();
        if (state != null && ("off".equalsIgnoreCase(state) || "ended".equalsIgnoreCase(state))) {
            return null;
        }

        LocalDate now = LocalDate.now();
        if (verifyElection.getStartDate() != null && now.isBefore(verifyElection.getStartDate())) {
            return null;
        }
        if (verifyElection.getEndDate() != null && now.isAfter(verifyElection.getEndDate())) {
            return null;
        }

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

        Users verifyUser = usersRepo.findById(voteRequestDto.getCodUser()).orElseThrow(() -> new BadRequestException("codUser does not exist: " + voteRequestDto.getCodUser()));
        Candidate verifyCandidate = candidateRepo.findById(voteRequestDto.getCodCandidate()).orElseThrow(() -> new BadRequestException("CodCandidate does not exist: " + voteRequestDto.getCodCandidate()));

        Election electionFromCandidate = verifyCandidate.getElectionCandidate();
        if (electionFromCandidate == null || electionFromCandidate.getCodElection() == null) {
            throw new BadRequestException("The candidate is not linked to an election");
        }

        Election verifyElection = electionRepo.findById(electionFromCandidate.getCodElection()).orElseThrow(() -> new BadRequestException("CodElection does not exist: " + electionFromCandidate.getCodElection()));

        if (votesRepo.existsByUserVote_CodUserAndElectionVote_CodElection(verifyUser.getCodUser(),
                verifyElection.getCodElection())) {
            throw new BusinessException("The user has already voted in this election");
        }

        String state = verifyElection.getState();
        if (state != null && ("FINALIZADA".equalsIgnoreCase(state) || "CANCELADA".equalsIgnoreCase(state))) {
            throw new BusinessException("The election is not open (state: " + state + ")");
        }

        LocalDate now = LocalDate.now();
        if (verifyElection.getStartDate() != null && now.isBefore(verifyElection.getStartDate())) {
            throw new BusinessException("The election has not started yet");
        }
        if (verifyElection.getEndDate() != null && now.isAfter(verifyElection.getEndDate())) {
            throw new BusinessException("The election has already ended");
        }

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
        /*
         * Votes voteExisting = searchVote(codVote);
         * if (voteExisting == null) {
         * return null;
         * }
         * Long codUserVote = voteData.getUserVote();
         * Long codCandidateVote = voteData.getCandidateVote();
         * if (codUserVote == null || codCandidateVote == null) {
         * return null;
         * }
         * Users verifyUser = usersRepo.findById(codUserVote).orElse(null);
         * Candidate verifyCandidate =
         * candidateRepo.findById(codCandidateVote).orElse(null);
         * if (verifyUser == null || verifyCandidate == null) {
         * return null;
         * }
         * voteExisting.setUserVote(verifyUser);
         * voteExisting.setCandidateVote(verifyCandidate);
         * return votesRepo.save(voteExisting);
         */
        return null; // Placeholder return statement to avoid compilation error
    }

    @Override
    public boolean deleteVote(Long codVote) {
        Votes voteExisting = searchVote(codVote);
        if (voteExisting == null) {
            return false;
        }
        votesRepo.delete(voteExisting);
        return true;
    }

    public boolean validateDataVote(Votes voteData) {
        if (voteData == null) {
            return false;
        }
        Users userVoteRef = voteData.getUserVote();
        Candidate candidateVoteRef = voteData.getCandidateVote();
        if (userVoteRef == null || userVoteRef.getCodUser() == null || candidateVoteRef == null
                || candidateVoteRef.getCodCandidate() == null) {
            return false;
        }
        Users verifyUser = usersRepo.findById(userVoteRef.getCodUser()).orElse(null);
        Candidate verifyCandidate = candidateRepo.findById(candidateVoteRef.getCodCandidate()).orElse(null);
        if (verifyUser == null || verifyCandidate == null) {
            return false;
        }
        if (verifyCandidate.getElectionCandidate() == null) {
            return false;
        }
        return true;
    }
}
