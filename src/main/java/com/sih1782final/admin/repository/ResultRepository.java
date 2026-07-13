package com.sih1782final.admin.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.sih1782final.admin.model.Result;

public interface ResultRepository extends JpaRepository<Result,String>{
     void findByResultId(String resultId);
}
