package in.fusion.votezy.service;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import in.fusion.votezy.entity.Candidate;
import in.fusion.votezy.entity.ElectionResult;
import in.fusion.votezy.exception.ResourceNotFoundException;
import in.fusion.votezy.repository.CandidateRepository;
import in.fusion.votezy.repository.ElectionResultRepository;
import in.fusion.votezy.repository.VoteRepository;

@Service
public class ElectionResultService {

	private CandidateRepository candidateRepository;
	private ElectionResultRepository electionResultRepository;
	private VoteRepository voteRepository;

	@Autowired
	public ElectionResultService(CandidateRepository candidateRepository,
			ElectionResultRepository electionResultRepository, VoteRepository voteRepository) {

		this.candidateRepository = candidateRepository;
		this.electionResultRepository = electionResultRepository;
		this.voteRepository = voteRepository;
	}

	public ElectionResult declareElectionResult(String electionName) {
		Optional<ElectionResult> existingResult = this.electionResultRepository.findByElectionName(electionName);
		if (existingResult.isPresent()) {
			return existingResult.get();

		}
		if (voteRepository.count() == 0) {
			throw new IllegalStateException("Cannot decalre the result as no vote have been casted...");
		}
		List<Candidate> allCandidates = candidateRepository.findAllByOrderByVoteCountDesc();
		if (allCandidates.isEmpty()) {
			throw new ResourceNotFoundException("No candidate available...");
		}
		Candidate winner = allCandidates.get(0);
		int totalVotes = 0;
		for (Candidate candidate : allCandidates) {
			totalVotes += candidate.getVoteCount();
		}
		ElectionResult result = new ElectionResult();
		result.setElectionName(electionName);
		result.setWinner(winner);
		result.setTotalVotes(totalVotes);
		return electionResultRepository.save(result);

	}

	public List<ElectionResult> getAllResults() {
		return electionResultRepository.findAll();
	}

}
