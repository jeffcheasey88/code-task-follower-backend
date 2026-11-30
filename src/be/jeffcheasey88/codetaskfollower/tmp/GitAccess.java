package be.jeffcheasey88.codetaskfollower.tmp;

import static be.jeffcheasey88.codetaskfollower.tmp.TemporalRepository.*;

import java.util.HashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicReference;

import be.jeffcheasey88.codetaskfollower.dto.GitRepositoryDto;
import be.jeffcheasey88.codetaskfollower.model.GitRepository;
import be.jeffcheasey88.codetaskfollower.repository.GitRepositoryRepository;
import dev.peerat.framework.dependency.Injection;

@Injection
public class GitAccess{
	
	public record NamedProject(int id, String name){}
	public record Repository(int id, String url, String token, List<NamedProject> projects){}
	public record LightRepository(int id, String url){}
	public record LightAdminRepository(int id, String url, String token){}
	
	private GitRepositoryRepository simpleRepository;
	
	public GitAccess(@Injection GitRepositoryRepository simpleRepository){
		this.simpleRepository = simpleRepository;
	}
	
	public List<Repository> getRepositories(){
		Map<Integer, Repository> cache = new HashMap<>();
		return listSelect(
				"SELECT gr.*, p.id as projectId, p.name as projectName FROM GitRepository gr LEFT JOIN GitProject gp ON gp.gitId = gr.id LEFT JOIN projects p ON p.id = gp.projectId",
					r -> {
						Repository repository = cache.computeIfAbsent(r.getInt("id"), id -> {
							try {
								return new Repository(
										id,
										r.getString("repo_url"),
										r.getString("repo_token"),
										new LinkedList<>()
								);
							}catch(Exception e){
								throw new RuntimeException("??", e);
							}
						});
						String projectName = r.getString("projectName");
						if(projectName != null) repository.projects().add(new NamedProject(r.getInt("projectId"), projectName));
						return repository;
					}
				);
	}
	
	public List<LightAdminRepository> getRepositories(int projectId){
		return listSelect(
				"SELECT gr.* FROM GitRepository gr JOIN GitProject gp ON gp.gitId = gr.id WHERE gp.projectId = ?",
				r -> new LightAdminRepository(r.getInt("id"), r.getString("repo_url"), r.getString("repo_token")),
				param(projectId)
			);
	}
	
	public LightAdminRepository addRepository(String url, String token){
		int id = insertKey(
					"GitRepository",
					List.of("repo_url", "repo_token"),
					param(url),
					param(token)
				);
		return new LightAdminRepository(id, url, token);
	}
	
	public void addProjectRepository(GitRepository gitRepository, int projectId){
		insert("GitProject", List.of("projectId","gitId"), param(projectId), param(gitRepository.getId()));
	}
	
	public LightAdminRepository editRepository(GitRepository gitRepository, GitRepositoryDto gitRepositoryDto){
		update(
				"GitRepository",
				List.of("repo_url","repo_token"),
				List.of("id"),
				param(gitRepositoryDto.repo_url()),
				param(gitRepositoryDto.repo_token()),
				param(gitRepository.getId())
		);
		return new LightAdminRepository(gitRepository.getId(), gitRepositoryDto.repo_url(), gitRepositoryDto.repo_token());
	}
	
	public String getPlayerGitName(int playerId, int gitRepositoryId){
		return select(
			"SELECT gitName FROM PlayerGitName WHERE playerId = ? AND gitId = ?",
			r -> r.getString("gitName"),
			param(playerId),
			param(gitRepositoryId)
		);
	}
	
	public Integer getPlayerIdFromGitName(int gitRepositoryId, String gitName){
		return select(
			"SELECT playerId FROM PlayerGitName WHERE gitId = ? AND gitName = ?",
			r -> r.getInt("playerId"),
			param(gitRepositoryId),
			param(gitName)
		);
	}
	
	public Integer getTaskWhenCommit(int playerId){
		return select(
				"SELECT t.id as task_id FROM tasks t JOIN TaskAccess ta ON t.id = ta.taskId JOIN PlayerCurrentlyDev pcd ON pcd.stateId = t.stateId WHERE pcd.playerId = ? AND ta.roleType = 'player' AND ta.roleId = pcd.playerId AND ta.accessLevel = 8",
				r -> r.getInt("task_id"),
				param(playerId)
				);
	}
	
	public void commit(String username, String commitId, String repositoryToken){
		GitRepository repository = simpleRepository.findByToken(repositoryToken);
		Integer playerId = getPlayerIdFromGitName(repository.getId(), username);
		if(playerId == null) return;
		Integer taskId = getTaskWhenCommit(playerId);
		if(taskId == null) return;
		insert(
				"PlayerCommit",
				List.of("playerId","taskId","commitId","gitId"),
				param(playerId),
				param(taskId),
				param(commitId),
				param(repository.getId())
		);
	}
}
