package be.jeffcheasey88.codetaskfollower.controller;

import static be.jeffcheasey88.codetaskfollower.tmp.TemporalRepository.*;

import static dev.peerat.framework.RequestType.DELETE;
import static dev.peerat.framework.RequestType.POST;
import static dev.peerat.framework.RequestType.PUT;

import java.util.List;

import be.jeffcheasey88.codetaskfollower.configuration.Authenticator.User;
import be.jeffcheasey88.codetaskfollower.configuration.ModelBinder.Argument;
import be.jeffcheasey88.codetaskfollower.dto.ChronometerDto;
import be.jeffcheasey88.codetaskfollower.dto.ChronometerPartDto;
import be.jeffcheasey88.codetaskfollower.dto.ProjectTimeDto;
import be.jeffcheasey88.codetaskfollower.exception.HttpError;
import be.jeffcheasey88.codetaskfollower.mapper.ChronometerMapper;
import be.jeffcheasey88.codetaskfollower.mapper.ChronometerPartMapper;
import be.jeffcheasey88.codetaskfollower.model.Chronometer;
import be.jeffcheasey88.codetaskfollower.model.ChronometerPart;
import be.jeffcheasey88.codetaskfollower.model.Task;
import be.jeffcheasey88.codetaskfollower.repository.ChronometerRepository;
import dev.peerat.framework.dependency.Injection;
import dev.peerat.framework.routes.Route;
import dev.peerat.mapping.TreasureCache;

public class ChronometerController{
	
	//POST chronometer/{taskId}								nouveau chornometer
	//GET chronometer/{taskId}								get un chronometer existant (avec les parts)
	//POST chronometer/{taskId}/part						crée une nouvelle part
	//PUT chronometer/{taskId}/part/{partId)				edit une part
	//DELETE chronometer/{taskId}/part/{partId)				supprime une part
	//POST chronometer/{taskId/part/{partId}/takeTiming 	prend le temps d'une part
	//GET chronometer/project/{projectId}
	
	@Injection private ChronometerRepository chronometerRepository;
	@Injection private ChronometerMapper chronometerMapper;
	@Injection private ChronometerPartMapper chronometerPartMapper;

	@Route(path = "/chronometer/(\\d+)", type = POST, needLogin = true)
	public int createChronometer(User user, @Argument Task task){
		if(!TaskController.canAddElementTask(user, task.getId())) throw new HttpError(403);
		Chronometer chronometer = new Chronometer(0, 0, task.getId(), null);
		updateChronometerTask(chronometer.getId(), task.getId());
		return chronometer.getId();
	}
	
	@Route(path = "/chronometer/project/(\\d+)", needLogin = true)
	public ProjectTimeDto getProjectTimes(User user, @Argument int projectId){
		if(!ProjectController.canReadProject(user, projectId)) throw new HttpError(403);
		return getProjectTime(projectId);
	}
	
	@Route(path = "/chronometer/(\\d+)", needLogin = true)
	public ChronometerDto getChronometer(User user, @Argument Task task){
		if(!TaskController.canAddElementTask(user, task.getId())) throw new HttpError(403);
		
		Chronometer chronometer = getTaskChronometer(task.getId());
		return new ChronometerDto(chronometer.getId(), chronometer.getSeconds(), chronometerPartMapper.toDto(getChronometerParts(chronometer.getId())));
	}
	
	@Route(path = "/chronometer/(\\d+)/part", type = POST, needLogin = true)
	public int createChronometerPart(User user, @Argument Task task){
		if(!TaskController.canAddElementTask(user, task.getId())) throw new HttpError(403);
		Chronometer chronometer = getTaskChronometer(task.getId());
		ChronometerPart chronometerPart = new ChronometerPart(0, 0, null, chronometer.getId());
		updateChronometerPart(chronometerPart.getId(), chronometerPart.getChronometerId());
		return chronometerPart.getId();
	}
	
	@Route(path = "/chronometer/(\\d+)/part/(\\d+)", type = PUT, needLogin = true)
	public void editPart(User user, @Argument Task task, @Argument(2) ChronometerPart chronometerPart, ChronometerPartDto partDto){
		if(!TaskController.canAddElementTask(user, task.getId())) throw new HttpError(403);

		int secondsDifference = partDto.getSeconds() - chronometerPart.getSeconds();
		Chronometer chronometer = getTaskChronometer(task.getId());
		chronometer.setSeconds(chronometer.getSeconds() + secondsDifference);

		chronometerPartMapper.fullCopyDtoToModel(partDto, chronometerPart);
		updateChronometerPart(chronometerPart);
	}
	
	@Route(path = "/chronometer/(\\d+)/part/(\\d+)", type = DELETE, needLogin = true)
	public void deletePart(User user, @Argument Task task, @Argument(2) ChronometerPart chronometerPart){
		if(!TaskController.canAddElementTask(user, task.getId())) throw new HttpError(403);
		
		Chronometer chronometer = getTaskChronometer(task.getId());
		chronometer.setSeconds(chronometer.getSeconds() - chronometerPart.getSeconds());
		TreasureCache.delete(chronometerPart);
	}
	
	@Route(path = "/chronometer/(\\d+)/part/(\\d+)/takeTiming", type = POST, needLogin = true)
	public ChronometerPartDto takeTiming(User user, @Argument Task task, @Argument(2) ChronometerPart chronometerPart){
		if(!TaskController.canAddElementTask(user, task.getId())) throw new HttpError(403);
		return null;
	}
	
	public Chronometer getTaskChronometer(int taskId){
		return chronometerRepository.findByTask(taskId);
	}

	public List<ChronometerPart> getChronometerParts(int chronometerId){
		return TreasureCache.<ChronometerPart>selectAll().filter(chronoPart -> chronoPart.getChronometerId() == chronometerId).toList();
	}
}
