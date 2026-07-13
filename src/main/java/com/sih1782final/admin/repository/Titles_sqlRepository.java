package com.sih1782final.admin.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import com.sih1782final.admin.model.Titles_sql;

public interface Titles_sqlRepository extends JpaRepository<Titles_sql, String>  {
	
	@Query(value="select admin_publications.* from admin_publications left join admin_results on admin_publications.publication_id=admin_results.publication_id where admin_results.result_id is NULL;",nativeQuery=true)
	List<Titles_sql> findAllWithoutResults();
     void findByTitleName(String titleName);
}
