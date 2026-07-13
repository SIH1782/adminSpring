package com.sih1782final.admin.component;


import com.sih1782final.admin.model.Titles;
import com.sih1782final.admin.model.Titles_sql;
import com.sih1782final.admin.model.Users_Sql;

import org.springframework.batch.item.ItemProcessor;
import org.springframework.stereotype.Component;

@Component
public class PublicationProcessor implements ItemProcessor<Titles, Titles_sql> {

    @Override
    public Titles_sql process(Titles mongo) throws Exception {
        Titles_sql mysql = new Titles_sql();
        
        mysql.setPublicationId(mongo.getId());
        mysql.setTitleCode(mongo.getTitleCode());
        mysql.setTitleName(mongo.getTitleName());
        mysql.setHindiTitle(mongo.getHindiTitle());
        mysql.setRegisterSerialNo(mongo.getRegisterSerialNo());
        mysql.setRegnNo(mongo.getRegnNo());
        mysql.setState(mongo.getState());
        mysql.setPublicationCityDistrict(mongo.getPublicationCityDistrict());
        mysql.setPeriodicity(mongo.getPeriodicity());
        mysql.setArea(mongo.getArea());
        mysql.setPincode(mongo.getPincode());
        mysql.setSubmittedAt(mongo.getSubmittedAt());

        // Map the MongoDB foreign key string to the relational MySQL entity
        if (mongo.getSubmittedBy() != null && !mongo.getSubmittedBy().isEmpty()) {
            Users_Sql proxyUser = new Users_Sql();
            proxyUser.setUserId(mongo.getSubmittedBy()); // Set the key relationship
            mysql.setSubmittedByUser(proxyUser);         // Attach the link to the object
        }

        return mysql;
    }
}
