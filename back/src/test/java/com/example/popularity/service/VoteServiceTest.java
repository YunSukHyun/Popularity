package com.example.popularity.service;

import com.example.popularity.repository.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
public class VoteServiceTest {
    @Mock
    private VoteRepository voteRepository;

    @Mock
    private UsersRepository usersRepository;

    private CandidateRepository candidateRepository;

    @Mock

    private VoteParticipantRepository voteParticipantRepository;

    @Mock

    private ParticipantVoteRepository participantVoteRepository;

    @Mock

    private FirebaseStorageService firebaseStorageService;

    @InjectMocks

    private VoteService voteService;

    @Test

    void testName() {

        // given

        // when

        // then

    }
}
