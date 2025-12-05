package com.KTU.KTUVotingapp.controller;

import com.KTU.KTUVotingapp.dto.VerifyPinRequest;
import com.KTU.KTUVotingapp.dto.VerifyPinResponse;
import com.KTU.KTUVotingapp.model.Voter;
import com.KTU.KTUVotingapp.repository.VoterRepository;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Optional;

@RestController
@RequestMapping("/api/auth")
@CrossOrigin(origins = "*")
public class AuthController {

    private final VoterRepository voterRepository;

    public AuthController(VoterRepository voterRepository) {
        this.voterRepository = voterRepository;
    }

    /**
     * Verify that the given PIN exists and has not yet been used to vote.
     * Returns 200 with status details, or 404 if the PIN is unknown.
     */
    @PostMapping("/verify-pin")
    public ResponseEntity<VerifyPinResponse> verifyPin(@Valid @RequestBody VerifyPinRequest request) {
        Optional<Voter> voterOpt = voterRepository.findByPin(request.getPin());
        if (voterOpt.isEmpty()) {
            return ResponseEntity.status(404).body(new VerifyPinResponse(false, false));
        }

        Voter voter = voterOpt.get();
        return ResponseEntity.ok(new VerifyPinResponse(true, voter.isHasVoted()));
    }
}
