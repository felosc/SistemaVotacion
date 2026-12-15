package com.cleycer.Votacion.controller;

import com.cleycer.Votacion.dto.VoteRequestDto;
import com.cleycer.Votacion.dto.VoteResponseDto;
import com.cleycer.Votacion.exception.BadRequestException;
import com.cleycer.Votacion.exception.BusinessException;
import com.cleycer.Votacion.model.Votes;
import com.cleycer.Votacion.service.ItfVotesService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/Vote")
public class VoteRestController {

    private final ItfVotesService votesService;

    public VoteRestController(ItfVotesService votesService) {
        this.votesService = votesService;
    }

    @GetMapping
    public List<VoteResponseDto> getVotes() {
        return votesService.getVotes();
    }

    @GetMapping("/{codVote}")
    public ResponseEntity<VoteResponseDto> searchVote(@PathVariable Long codVote) {
        return ResponseEntity.ok(votesService.searchVoteDto(codVote));
    }

    @PostMapping
    public ResponseEntity<VoteResponseDto> createVote(@Valid @RequestBody VoteRequestDto voteRequestDto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(votesService.createVote(voteRequestDto));
    }

    @PostMapping("/entity")
    public ResponseEntity<Votes> createVoteEntity(@RequestBody Votes voteData) {
        Votes newVote = votesService.createVote(voteData);
        if (newVote == null) {
            throw new BadRequestException("Error creating vote, verify the data sent");
        }
        return ResponseEntity.status(HttpStatus.CREATED).body(newVote);
    }

    // Los votos no son editables (409)
    @PutMapping("/{codVote}")
    public ResponseEntity<VoteResponseDto> editVote(@PathVariable Long codVote) {
        throw new BusinessException("Votes cannot be edited");
    }

    @DeleteMapping("/{codVote}")
    public ResponseEntity<String> deleteVote(@PathVariable Long codVote) {
        votesService.deleteVote(codVote);
        return ResponseEntity.ok("Vote deleted successfully");
    }
}
