package com.charter.payment.creditservices.ui.backend.bl.service.client.rolesandpermission;

import com.charter.payment.client.ServiceConfigPropertyHelperServices;
import com.charter.payment.creditservices.ui.backend.api.model.constants.FeatureFlagConstants;
import com.charter.payment.creditservices.ui.backend.bl.service.client.rolesandpermission.resource.UserRolesAndPermissions;
import lombok.extern.slf4j.Slf4j;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import java.util.*;

@Service
@Slf4j
public class RolesAndPermissionServiceImpl implements RolesAndPermissionService{

    JdbcTemplate jdbcTemplate;
    ServiceConfigPropertyHelperServices serviceConfigHelper;

    private final String ORGANIZATION_NAME ="ORGANIZATION_NAME";
    private final String ROLES = "ROLES";
    private final String PERMISSIONS= "PERMISSIONS";
    private final Integer QUERY_LIMIT = 1000;
    public RolesAndPermissionServiceImpl(JdbcTemplate jdbcTemplate, ServiceConfigPropertyHelperServices serviceConfigHelper) {
        this.jdbcTemplate = jdbcTemplate;
        this.serviceConfigHelper = serviceConfigHelper;
    }

    private final String QUERY_STRING =
            "SELECT so.NAME ORGANIZATION_NAME, LISTAGG(distinct r.NAME, ',') ROLES, LISTAGG(distinct p.NAME, ',') PERMISSIONS" +
            " FROM SPS_ACCOUNT.SPS_AUTHORIZED_GROUP ag, SPS_ACCOUNT.SPS_AUTHORIZED_GROUP_ROLE gr," +
            " SPS_ACCOUNT.SPS_PERMISSION_ROLE pr,SPS_ACCOUNT.SPS_PERMISSION p, SPS_ACCOUNT.SPS_ROLE r," +
            " SPS_ACCOUNT.SPS_ORGANIZATION so" +
            " WHERE" +
            " ag.ID = gr.SPS_AUTHORIZED_GROUP_ID" +
            " AND gr.SPS_ROLE_ID = pr.SPS_ROLE_ID" +
            " AND pr.SPS_PERMISSION_ID = p.ID" +
            " AND r.ID = gr.SPS_ROLE_ID" +
            " AND ag.ACTIVE_DIRECTORY_DL_ENTRY IN (%s)" +
            " AND so.ID = r.ORGANIZATION_ID" +
            " GROUP BY so.NAME";

    private final String RETRIEVE_ACTIVE_DIRECTORY_DL_LIST = "SELECT ACTIVE_DIRECTORY_DL_ENTRY FROM SPS_ACCOUNT.SPS_AUTHORIZED_GROUP";

    @Override
    public Map<String, UserRolesAndPermissions> getRolesAndPermissions(Optional<List<String>> memberOf) {
        HashMap<String,UserRolesAndPermissions> membershipRolesAndPermissions = new HashMap<>();

        try
        {
            if(memberOf.isEmpty()){
                return null;
            }

            //feature Flag Changes
            boolean featureFlagEnabled = serviceConfigHelper.isFeatureEnable(FeatureFlagConstants.CHASE_ONLINE_FEATURE_CODE);
            //feature Flag Changes

            //This method is needed if there are more than 1000 entries in the
            //member DL list as native SQL has a limit of 1000
            List<List<String>> memberDLSubLists = fetchSubList(memberOf.get());

            for (List<String> memberDLSubList: memberDLSubLists) {
                String inSql = String.join(",", Collections.nCopies(memberDLSubList.size(), "?"));
                List<Map<String, Object>> results = jdbcTemplate.queryForList(String.format(QUERY_STRING, inSql), memberDLSubList.toArray());

                if(!results.isEmpty()){
                    for (Map<String, Object> resultObj : results){
                        Set<String> roles = new HashSet<>();
                        Set<String> permissions = new HashSet<>();

                        if(resultObj.containsKey(ROLES)){
                            roles.addAll(Arrays.stream(resultObj.get(ROLES).toString().split(",")).toList());
                        }

                        if(resultObj.containsKey(PERMISSIONS)){
                            permissions.addAll(Arrays.stream(resultObj.get(PERMISSIONS).toString().split(",")).toList());

                            //feature Flag Changes
                            if(!permissions.isEmpty()){
                                permissions.add(featureFlagEnabled ? FeatureFlagConstants.CHASE_ONLINE_PLATFORM_VIEWER
                                        : FeatureFlagConstants.CREDIT_SERVICES_LEGACY_PORTAL_VIEWER);
                            }
                            //feature Flag Changes
                        }

                        if( resultObj.containsKey(ORGANIZATION_NAME)) {
                            String organizationName = (String) resultObj.get(ORGANIZATION_NAME);
                            if(membershipRolesAndPermissions.containsKey(organizationName)){
                                UserRolesAndPermissions userRolesAndPermissions = membershipRolesAndPermissions.get(organizationName);
                                userRolesAndPermissions.getPermissions().addAll(permissions);
                                userRolesAndPermissions.getRoles().addAll(roles);
                            }else {
                                membershipRolesAndPermissions.put(organizationName, new UserRolesAndPermissions(roles, permissions));
                            }
                        }
                    }
                }
            }

            return membershipRolesAndPermissions;
        }
        catch(Exception e)
        {
            log.error("Error occurred while fetching user roles and permissions", e);
            return null;
        }
    }

    @Override
    public List<String> getActiveDirectoryDlEntryList() {
        try{
            List<String> activeDLList = jdbcTemplate.queryForList(RETRIEVE_ACTIVE_DIRECTORY_DL_LIST,String.class);
            return activeDLList;
        }catch (Exception e){
            log.error("Error occurred while fetching active directory list", e);
            return null;
        }

    }

    public List<List<String>> fetchSubList(List<String> memberList){

        List<List<String>> memberDLSublists = new ArrayList<>();
        List<String> sublist;

        while(memberList.size() > QUERY_LIMIT)
        {
            int subListSize = memberList.size();
            sublist = memberList.subList(0,subListSize > QUERY_LIMIT ? QUERY_LIMIT-1: subListSize-1);
            memberDLSublists.add(sublist);
            memberList.removeAll(sublist);
        }

        memberDLSublists.add(memberList);

        return memberDLSublists;
    }
}
