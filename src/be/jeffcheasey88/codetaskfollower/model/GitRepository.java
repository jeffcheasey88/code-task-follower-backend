package be.jeffcheasey88.codetaskfollower.model;

import dev.peerat.mapping.Key;
import dev.peerat.mapping.Treasure;

@Treasure
public class GitRepository extends Model{

	@Key(auto = true) private int id;
	private String repo_url;
	private String repo_token;
	private boolean is_global;
	
	public GitRepository(int id, String repo_url, String repo_token, boolean is_global){
		this.id = id;
		this.repo_url = repo_url;
		this.repo_token = repo_token;
		this.is_global = is_global;
	}
	
	public int getId(){
		return this.id;
	}
	
	public void setId(int id){
		this.id = id;
	}
	
	public String getRepo_url(){
		return this.repo_url;
	}
	
	public void setRepo_url(String value){
		this.repo_url = check("repo_url", value);
	}
	
	public String getRepo_token(){
		return this.repo_token;
	}
	
	public void setRepo_token(String value){
		this.repo_token = check("repo_token", value);
	}
	
	public boolean getIs_global(){
		return this.is_global;
	}
	
	public boolean isGlobal(){
		return this.is_global;
	}
}
