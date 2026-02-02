package com.charter.payment.creditservices.ui.backend.bl.service.client;

import com.charter.payment.creditservices.ui.backend.bl.service.client.rolesandpermission.OrganizationDivisions;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;

@Slf4j
@Component
public class DivisionUtility {
    public static class DivisionQueryDetails{
        public boolean invert;
        public List<String> divisions;
    }

    private final OrganizationDivisions organizationDivisions;

    public DivisionUtility(OrganizationDivisions organizationDivisions){
        this.organizationDivisions = organizationDivisions;
    }

    @Cacheable("division_query_details")
    public DivisionQueryDetails getDivisionQueryDetailsForOrganization(String organizationName){
        log.info("Retrieving details for organization/division query parameters caching");
       /* Map<String, List<String>> organizationDivisionsList = this.organizationDivisions.getOrganizationDivisions(null);

        AtomicInteger totalNumberOfDivisions = new AtomicInteger();
        organizationDivisionsList.forEach((organization, divisionList) -> totalNumberOfDivisions.addAndGet(divisionList.size()));

        DivisionQueryDetails divisionQueryDetails = new DivisionQueryDetails();
        divisionQueryDetails.invert = totalNumberOfDivisions.intValue() / 2 < organizationDivisionsList.get(organizationName).size();

        if(divisionQueryDetails.invert){
            Set<String> divisions = new HashSet<>();
            organizationDivisionsList.forEach((key, value) -> {
                if(!Objects.equals(key, organizationName)){
                    divisions.addAll(value);
                }
            });
            divisionQueryDetails.divisions = divisions.stream().toList();
        }else{
            divisionQueryDetails.divisions = organizationDivisionsList.get(organizationName);
        }*/
        DivisionQueryDetails divisionQueryDetails = new DivisionQueryDetails();
        List<String> divisions =  new ArrayList<>();
        //  divisions.add("KAC.8347");

        divisionQueryDetails.divisions = divisions;
        divisionQueryDetails.invert = false;
        return divisionQueryDetails;

    }

    public DivisionQueryDetails getDivisionQueryDetailsForDivision(String organizationName, String spectrumCoreDivisionId) {
        Map<String, List<String>> organizationDivisionsList = this.organizationDivisions.getOrganizationDivisions(organizationName);
        DivisionQueryDetails divisionQueryDetails = new DivisionQueryDetails();

        if(!organizationDivisionsList.isEmpty() && organizationDivisionsList.get(organizationName).contains(spectrumCoreDivisionId)) {
            divisionQueryDetails.invert = false;
            divisionQueryDetails.divisions = Arrays.asList(spectrumCoreDivisionId);
            return divisionQueryDetails;
        } else {
            divisionQueryDetails.invert = false;
            divisionQueryDetails.divisions = Arrays.asList("UNKNOWN");
            return divisionQueryDetails;
        }
    }

    @CacheEvict(allEntries = true, cacheNames = { "division_query_details" })
    // 30 minute delay
    @Scheduled(fixedDelay = 1800000)
    public void cacheEvict() {
    }

    public static List<String> crossJoin(List<String> a, List<String> b){
        return a.stream().filter(b::contains).toList();
    }
}
