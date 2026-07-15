package com.example.securetodo.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.securetodo.model.ToDo;
import com.example.securetodo.model.User;

public interface ToDoRepository extends JpaRepository<ToDo, Long>{
    List<ToDo> findByOwner(User owner);
    
}
