package in.fusion.votezy.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import in.fusion.votezy.entity.Vote;

public interface VoteRepository extends JpaRepository<Vote, Long>{

	
}
