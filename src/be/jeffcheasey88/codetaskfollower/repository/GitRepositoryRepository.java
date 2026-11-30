package be.jeffcheasey88.codetaskfollower.repository;

import java.util.List;

import be.jeffcheasey88.codetaskfollower.model.GitRepository;
import dev.peerat.framework.dependency.Injection;
import dev.peerat.mapping.TreasureCache;

@Injection
public class GitRepositoryRepository extends IntKeyRepository<GitRepository>{
	
	@Override
	public List<GitRepository> findAll(){
		return TreasureCache.<GitRepository>selectAll().toList();
	}
	
    @Override
	public GitRepository findById(Integer id){
		return TreasureCache.<GitRepository>selectAll().filter(repository -> repository.getId() == id).get();
	}
    
    public GitRepository findByToken(String token){
    	return TreasureCache.<GitRepository>selectAll().filter(repository -> repository.getRepo_token() == token).get();
    }
    
}
