package com.project.serviceImpl;

import java.util.List;
import java.util.stream.Collectors;

import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.project.entity.Task;
import com.project.entity.Users;
import com.project.exception.APIException;
import com.project.exception.TaskNotFound;
import com.project.exception.UserNotFound;
import com.project.payload.TaskDto;
import com.project.repository.TaskRepository;
import com.project.repository.UserRepository;
import com.project.service.TaskService;

@Service
public class TaskServiceImpl implements TaskService {

    @Autowired
    private ModelMapper modelMapper;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private TaskRepository taskRepository;

    @Override
    public TaskDto saveTask(long userid, TaskDto taskDto) {

        // find user or throw
        Users user = userRepository.findById(userid)
                .orElseThrow(() -> new UserNotFound(String.format("User Id %d not found", userid)));

        // map DTO -> entity, set relationship, save
        Task task = modelMapper.map(taskDto, Task.class);
        task.setUsers(user);
        Task savedTask = taskRepository.save(task);

        // map saved entity -> DTO and return
        return modelMapper.map(savedTask, TaskDto.class);
    }

    @Override
    public List<TaskDto> getAllTasks(long userid) {
        // ensure user exists
        userRepository.findById(userid)
                .orElseThrow(() -> new UserNotFound(String.format("User Id %d not found", userid)));

        // load tasks for user
        List<Task> tasks = taskRepository.findAllByUsersId(userid);

        // map each Task -> TaskDto (map 'task', not 'tasks')
        return tasks.stream()
                .map(task -> modelMapper.map(task, TaskDto.class))
                .collect(Collectors.toList());
    }

	@Override
	public TaskDto getTask(long userid, long taskid) {
        Users users = userRepository.findById(userid).orElseThrow(
        		() -> new UserNotFound(String.format("User Id %d not found", userid))
        		);
        Task task = taskRepository.findById(taskid).orElseThrow(
        		() -> new TaskNotFound(String.format("Task Id %d not found", taskid))
        		);
        if(users.getId() != task.getUsers().getId()) {
        	throw new APIException(String.format("Task Id %d is not belongs to User Id %d", taskid, userid));
        }
		return modelMapper.map(task, TaskDto.class);
	}

	@Override
	public void deleteTask(long userid, long taskid) {
	    Users users = userRepository.findById(userid).orElseThrow(
	            () -> new UserNotFound(String.format("User Id %d not found", userid))
	    );
	    
	    Task task = taskRepository.findById(taskid).orElseThrow(
	            () -> new TaskNotFound(String.format("Task Id %d not found", taskid))
	    );
	    
	    if(users.getId() != task.getUsers().getId()) {
	        throw new APIException(String.format("Task Id %d is not belongs to User Id %d", taskid, userid));
	    }

	    taskRepository.deleteById(taskid);
	}

}
